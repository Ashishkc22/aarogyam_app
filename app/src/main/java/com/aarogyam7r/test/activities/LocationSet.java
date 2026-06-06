package com.aarogyam7r.test.activities;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.annotation.TargetApi;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.databinding.ActivityLocationSetBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.GpsTracker;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.Constants;
import com.aarogyam7r.test.utils.ExtensionsKt;
import com.aarogyam7r.test.utils.Logger;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import dagger.hilt.android.AndroidEntryPoint;
import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

@AndroidEntryPoint
public class LocationSet extends BaseActivity {

    private ActivityLocationSetBinding binding;
    public String state = Constants.STATE_MP, district = "", janpad = "", gram = "", tehsil = "", villOrCity = "", pincode = "", mapLink = "", city = "";
    Boolean isStateSelected = true, isDistrictSelected = false, isJanpadSelected = false, isGramSelected = false, isTehsilSelected = false;
    ArrayList<String> stateNameList = new ArrayList<>(), stateIdList = new ArrayList<>();
    ArrayList<String> districtNameList = new ArrayList<>(), districtIdList = new ArrayList<>();
    String distictId = "";
    int REQUEST_LOCATION_PERMISSION = 3998434;

    ArrayList<String> janPanchayatNameList = new ArrayList<>(), janPanchayatIdList = new ArrayList<>();

    ArrayList<String> gramPanchayatNameList = new ArrayList<>(), gramPanchayatIdList = new ArrayList<>();

    ArrayList<String> tehsilNameList = new ArrayList<>(), tehsilIdList = new ArrayList<>();
    ArrayAdapter<String> stateListAdapter, districtListAdapter, janpadListAdapter, gramListAdapter, tehsilListAdapter;
    public Boolean isSubmitClicked = false;
    String longitude = "", latitude = "";

    @Override
    public void onBackPressed() {
        isSubmitClicked = false;
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLocationSetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        disableAutoFill();
        disableAllEditTxt();
        binding.submitBtn.setEnabled(false);

        binding.backBtn.setOnClickListener(v -> {
            isSubmitClicked = false;
            finish();
        });

        binding.radioVillage.setChecked(true);
        progressVisible();
        userDataCall();

        binding.villAvailableSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    try {
                        if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(LocationSet.this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
                        } else {
                            getLocation();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        });

//        binding.stateEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
//            isStateSelected = true;
//            isDistrictSelected = false;
//            isJanpadSelected = false;
//            isGramSelected = false;
//            isTehsilSelected = false;
//            Common.showLoading(LocationSet.this);
//            binding.districtEditTxt.setText("");
//            binding.janpadPanchayatEditTxt.setText("");
//            binding.gramPanchayatEditTxt.setText("");
//            binding.tehsilEditTxt.setText("");
//            binding.janpadPanchayatEditTxtLayout.setEnabled(false);
//            binding.gramPanchayatEditTxtLayout.setEnabled(false);
//            binding.tehsilEditTxtLayout.setEnabled(false);
//            String selection = (String) adapterView.getItemAtPosition(i);
//            districtDataGet(stateIdList.get(stateNameList.indexOf(selection)));
//            shouldEnableBtn();
//        });

        binding.districtEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
            isDistrictSelected = true;
            isJanpadSelected = false;
            isGramSelected = false;
            isTehsilSelected = false;
            Common.showLoading(LocationSet.this);
            binding.janpadPanchayatEditTxt.setText("");
            binding.gramPanchayatEditTxt.setText("");
            binding.tehsilEditTxt.setText("");
            binding.gramPanchayatEditTxtLayout.setEnabled(false);
            binding.tehsilEditTxtLayout.setEnabled(false);
            String selection = (String) adapterView.getItemAtPosition(i);
            distictId = districtIdList.get(districtNameList.indexOf(selection));
            janpadPanchayatDataGet(districtIdList.get(districtNameList.indexOf(selection)));
            shouldEnableBtn();
        });

        binding.janpadPanchayatEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
            isJanpadSelected = true;
            isGramSelected = false;
            isTehsilSelected = false;
            Common.showLoading(LocationSet.this);
            binding.gramPanchayatEditTxt.setText("");
            binding.tehsilEditTxt.setText("");
            binding.tehsilEditTxtLayout.setEnabled(false);
            String selection = (String) adapterView.getItemAtPosition(i);
            int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
            if (selectedRadioButton.getText().toString().equals("City")) {
                tehsilDataGet(distictId);
            }
            gramPanchayatDataGet(janPanchayatIdList.get(janPanchayatNameList.indexOf(selection)));
            shouldEnableBtn();
        });

        binding.gramPanchayatEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
            isGramSelected = true;
            isTehsilSelected = false;
            Common.showLoading(LocationSet.this);
            binding.tehsilEditTxt.setText("");
            tehsilDataGet(distictId);
            shouldEnableBtn();
        });

        binding.tehsilEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
            isTehsilSelected = true;
            Common.hideKeyboardFrom(this, binding.tehsilEditTxt);
            shouldEnableBtn();
        });

        ///////

//        binding.stateEditTxt.addTextChangedListener(new TextWatcher() {
//            @Override
//            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//
//            }
//
//            @Override
//            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
//                if (state.equals("")) {
//                    isStateSelected = false;
//                    isDistrictSelected = false;
//                    isJanpadSelected = false;
//                    isGramSelected = false;
//                    isTehsilSelected = false;
//                    binding.districtEditTxtLayout.setEnabled(false);
//                    binding.janpadPanchayatEditTxtLayout.setEnabled(false);
//                    binding.gramPanchayatEditTxtLayout.setEnabled(false);
//                    binding.tehsilEditTxt.setEnabled(false);
//                    shouldEnableBtn();
//                }
//            }
//
//            @Override
//            public void afterTextChanged(Editable editable) {
//
//            }
//        });

        binding.districtEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (district.equals("")) {
                    isDistrictSelected = false;
                    isJanpadSelected = false;
                    isGramSelected = false;
                    isTehsilSelected = false;
                    binding.janpadPanchayatEditTxtLayout.setEnabled(false);
                    binding.gramPanchayatEditTxtLayout.setEnabled(false);
                    binding.tehsilEditTxt.setEnabled(false);
                    shouldEnableBtn();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.janpadPanchayatEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (janpad.equals("")) {
                    isJanpadSelected = false;
                    isGramSelected = false;
                    isTehsilSelected = false;
                    binding.gramPanchayatEditTxtLayout.setEnabled(false);
                    binding.tehsilEditTxt.setEnabled(false);
                    shouldEnableBtn();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.gramPanchayatEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (gram.equals("")) {
                    isGramSelected = false;
                    isTehsilSelected = false;
                    binding.tehsilEditTxt.setEnabled(false);
                    shouldEnableBtn();
                }

                if (charSequence.toString().isEmpty()) {
                    binding.gramPanchayatEditTxtLayout.setEndIconMode(TextInputLayout.END_ICON_DROPDOWN_MENU);
                } else {
                    binding.gramPanchayatEditTxtLayout.setEndIconMode(TextInputLayout.END_ICON_CLEAR_TEXT);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.tehsilEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (tehsil.equals("")) {
                    isTehsilSelected = false;
                    shouldEnableBtn();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.cityEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                shouldEnableBtn();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.radioGroup.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup radioGroup, int i) {
                int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
                RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
                if (selectedRadioButton.getText().toString().equals("City")) {
                    if (city.equals("")) {
                        binding.cityEditTxt.setText("");
                    }
                    citySelected();
                    binding.tehsilEditTxt.setText("");
                    binding.tehsilEditTxt.setEnabled(true);
                } else {
                    villageSelected();
                    if (isTehsilSelected) {
                        binding.tehsilEditTxt.setEnabled(true);
                    } else {
                        binding.tehsilEditTxt.setEnabled(false);
                    }
                }
                shouldEnableBtn();
            }
        });

        binding.submitBtn.setOnClickListener(v -> {
            Common.showLoading(this);
            locationDataSave();
            isSubmitClicked = true;
        });
    }

    public void getLocation() {
        Common.showLoading(this);
        GpsTracker gpsTracker = new GpsTracker(LocationSet.this);
        if (gpsTracker.canGetLocation()) {
            double latitude = gpsTracker.getLatitude();
            double longitude = gpsTracker.getLongitude();
            this.longitude = String.valueOf(longitude);
            this.latitude = String.valueOf(latitude);
        } else {
            gpsTracker.showSettingsAlert();
        }
        Common.closeLoading();
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String permissions[],
            @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_LOCATION_PERMISSION) {
            if (grantResults.length > 0
                    && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getLocation();
            } else {
                Toast.makeText(LocationSet.this, "Permission Denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void villageSelected() {
        binding.gramPanchayatEditTxtLayout.setVisibility(View.VISIBLE);
        binding.cityEditTxtLayout.setVisibility(View.GONE);
    }

    private void citySelected() {
        binding.gramPanchayatEditTxtLayout.setVisibility(View.GONE);
        binding.cityEditTxtLayout.setVisibility(View.VISIBLE);
    }

    private void locationDataSave() {
        new Thread(() -> {
            JSONObject postParam = new JSONObject();
            try {
                int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
                RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
                postParam.put("current_district", binding.districtEditTxt.getText().toString());
                postParam.put("id", UserDetails.getUid());
                postParam.put("current_city", binding.cityEditTxt.getText().toString());
                postParam.put("current_gram_panchayat", binding.gramPanchayatEditTxt.getText().toString());
                postParam.put("current_janpad", binding.janpadPanchayatEditTxt.getText().toString());
                postParam.put("current_location_type", selectedRadioButton.getText().toString());
                if (binding.villAvailableSwitch.isChecked()) {
                    postParam.put("current_maplink", latitude + ", " + longitude);
                } else {
                    postParam.put("current_maplink", "");
                }
                postParam.put("current_pincode", binding.pincodeEditTxt.getText().toString());
//                postParam.put("current_state", binding.stateEditTxt.getText().toString());
                postParam.put("current_tehsil", binding.tehsilEditTxt.getText().toString());
            } catch (JSONException e) {
                e.printStackTrace();
            }

            MediaType JSON = MediaType.parse("application/json; charset=utf-8");

            RequestBody body = RequestBody.create(postParam.toString(), JSON);

            Request request = new Request.Builder()
                    .url(Const.updateUser)
                    .patch(body)
                    .build();

            Call call = OkhttpHelper.getClient().newCall(request);

            Response response1;

            try {
                response1 = call.execute();
                int responseCode = response1.networkResponse().code();
                Common.closeLoading();
                if (responseCode == 200) {
                    JSONObject jsonObject = new JSONObject(response1.body().string());
                    if (jsonObject.getString("status").equals("failed")) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else if (jsonObject.getString("status").equals("success")) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    String state = "", district = "", janpad = "", gram = "", tehsil = "", pincode = "", mapLink = "", villOrCity = "", city = "";

                                    if (jsonObject.getJSONObject("data").has("current_state")) {
                                        state = jsonObject.getJSONObject("data").getString("current_state");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_district")) {
                                        district = jsonObject.getJSONObject("data").getString("current_district");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_janpad")) {
                                        janpad = jsonObject.getJSONObject("data").getString("current_janpad");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_gram_panchayat")) {
                                        gram = jsonObject.getJSONObject("data").getString("current_gram_panchayat");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_tehsil")) {
                                        tehsil = jsonObject.getJSONObject("data").getString("current_tehsil");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_pincode")) {
                                        pincode = jsonObject.getJSONObject("data").getString("current_pincode");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_maplink")) {
                                        mapLink = jsonObject.getJSONObject("data").getString("current_maplink");
                                    }
                                    if (jsonObject.getJSONObject("data").has("current_location_type")) {
                                        villOrCity = jsonObject.getJSONObject("data").getString("current_location_type");
                                    }

                                    city = binding.cityEditTxt.getText().toString();

                                    Paper.book().write("villOrCity", villOrCity);
                                    Paper.book().write("mapLink", mapLink);
                                    Paper.book().write("pincode", pincode);
                                    Paper.book().write("tehsil", tehsil);
                                    Paper.book().write("gram", gram);
                                    Paper.book().write("janpad", janpad);
                                    Paper.book().write("district", district);
                                    Paper.book().write("state", state);
                                    Paper.book().write("city", city);

                                    Toast.makeText(LocationSet.this, "Location saved successfully", Toast.LENGTH_SHORT).show();
                                    if (getIntent().hasExtra(Constants.INTENT_KEY_LAUNCH_PHOTO_PICKER)) {
                                        startActivity(new Intent(LocationSet.this, PhotoSelect.class));
                                    }
                                    finish();
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }
                } else {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            Common.closeLoading();
                            Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            } catch (IOException | JSONException e) {
                e.printStackTrace();
            }
        }).start();
    }

    private void userDataCall() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getUserData + "?token=" + UserDetails.getUserToken(LocationSet.this))
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            System.out.println(jsonObject);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        if (jsonObject.getJSONObject("data").has("current_state")) {
                                            state = jsonObject.getJSONObject("data").getString("current_state");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_district")) {
                                            district = jsonObject.getJSONObject("data").getString("current_district");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_janpad")) {
                                            janpad = jsonObject.getJSONObject("data").getString("current_janpad");
                                        }

                                        if (jsonObject.getJSONObject("data").has("current_tehsil")) {
                                            tehsil = jsonObject.getJSONObject("data").getString("current_tehsil");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_location_type")) {
                                            villOrCity = jsonObject.getJSONObject("data").getString("current_location_type");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_pincode")) {
                                            pincode = jsonObject.getJSONObject("data").getString("current_pincode");
                                        }
                                        if (jsonObject.getJSONObject("data").has("current_maplink")) {
                                            mapLink = jsonObject.getJSONObject("data").getString("current_maplink");
                                        }

                                        if (villOrCity.equals("City")) {
                                            if (jsonObject.getJSONObject("data").has("current_city")) {
                                                city = jsonObject.getJSONObject("data").getString("current_city");
                                            }
                                            binding.cityEditTxt.setText(city);
                                            gram = "No, No";
                                        } else if (villOrCity.equals("Village")) {
                                            if (jsonObject.getJSONObject("data").has("current_gram_panchayat")) {
                                                gram = jsonObject.getJSONObject("data").getString("current_gram_panchayat");
                                            }
                                        }

                                        binding.pincodeEditTxt.setText(pincode);
                                        districtDataGet(Constants.STATE_MP_ID);
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        System.out.println(response1);
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void clearSaved() {
        state = "";
        district = "";
        janpad = "";
        gram = "";
        tehsil = "";
    }

    private void shouldEnableBtn() {
        if (isStateSelected) {
            if (isDistrictSelected) {
                if (isJanpadSelected) {
                    if (isTehsilSelected) {
                        if (binding.radioGroup.getCheckedRadioButtonId() != -1) {
                            int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
                            RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
                            if (selectedRadioButton.getText().toString().equals("City")) {
                                binding.submitBtn.setEnabled(true);
                            } else {
                                binding.submitBtn.setEnabled(isGramSelected);
                            }
                        } else {
                            binding.submitBtn.setEnabled(false);
                        }
                    } else {
                        binding.submitBtn.setEnabled(false);
                    }
                } else {
                    binding.submitBtn.setEnabled(false);
                }
            } else {
                binding.submitBtn.setEnabled(false);
            }
        } else {
            binding.submitBtn.setEnabled(false);
        }
    }

    private void tehsilDataGet(String distId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getTehsilData + "&refId=" + distId)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            tehsilIdList.clear();
                            tehsilNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                tehsilIdList.add(jsonObject1.getString("_id"));
                                tehsilNameList.add(jsonObject1.getString("name"));
                            }
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.tehsilEditTxtLayout.setEnabled(true);
                                    tehsilListAdapter = new ArrayAdapter<>(LocationSet.this, android.R.layout.simple_list_item_1, tehsilNameList);
                                    String[] itemsList = tehsilNameList.toArray(new String[0]);
                                    binding.tehsilEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.tehsilEditTxt.setSimpleItems(itemsList);

                                    if (tehsilIdList.isEmpty()) {
                                        binding.tehsilEditTxtLayout.setEnabled(false);
                                        binding.tehsilEditTxt.setText("No Data Found");
                                    }
                                    if (!tehsil.equals("")) {
                                        for (int i = 0; i < binding.radioGroup.getChildCount(); i++) {
                                            RadioButton radioButton = (RadioButton) binding.radioGroup.getChildAt(i);

                                            if (radioButton.getText().toString().equals(villOrCity)) {
                                                radioButton.setChecked(true);
                                                break;
                                            }
                                        }

                                        isTehsilSelected = true;
                                        binding.tehsilEditTxtLayout.setEnabled(true);
                                        binding.tehsilEditTxt.setText(tehsil, false);
                                        mainLayoutVisible();
                                        clearSaved();
                                        shouldEnableBtn();
                                    } else {
                                        mainLayoutVisible();
                                    }
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void gramPanchayatDataGet(String janId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getGramPanchayatData + "&refId=" + janId)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            gramPanchayatIdList.clear();
                            gramPanchayatNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                if (jsonObject1.has("grams")) {
                                    JSONArray gramArray = jsonObject1.getJSONArray("grams");
                                    for (int gram = 0; gram < gramArray.length(); gram++) {
                                        JSONObject gramObject = gramArray.getJSONObject(gram);
                                        gramPanchayatIdList.add(jsonObject1.getString("_id"));
                                        gramPanchayatNameList.add(gramObject.getString("name") + " , " + jsonObject1.getString("name"));
                                    }
                                } else {
                                    gramPanchayatIdList.add(jsonObject1.getString("_id"));
                                    gramPanchayatNameList.add(jsonObject1.getString("name"));
                                }
                            }
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.gramPanchayatEditTxtLayout.setEnabled(true);
                                    gramListAdapter = new ArrayAdapter<>(LocationSet.this, android.R.layout.simple_list_item_1, gramPanchayatNameList);
                                    String[] itemsList = gramPanchayatNameList.toArray(new String[0]);
                                    binding.gramPanchayatEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.gramPanchayatEditTxt.setSimpleItems(itemsList);

                                    if (gramPanchayatIdList.isEmpty()) {
                                        binding.gramPanchayatEditTxtLayout.setEnabled(false);
                                        binding.gramPanchayatEditTxt.setText("No Data Found");
                                    }
                                    if (!gram.equals("")) {
                                        if (!gram.equals("No, No")) {
                                            isGramSelected = true;
                                            binding.gramPanchayatEditTxtLayout.setEnabled(true);
                                            binding.gramPanchayatEditTxt.setText(gram, false);
                                        }
                                        isGramSelected = true;
                                        tehsilDataGet(distictId);
                                    } else {
                                        mainLayoutVisible();
                                    }
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void janpadPanchayatDataGet(String districtId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(Const.getJanPanchayatData + "&refId=" + districtId)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                okhttp3.Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            janPanchayatIdList.clear();
                            janPanchayatNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                janPanchayatIdList.add(jsonObject1.getString("_id"));
                                janPanchayatNameList.add(jsonObject1.getString("name"));
                            }
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.janpadPanchayatEditTxtLayout.setEnabled(true);
                                    janpadListAdapter = new ArrayAdapter<>(LocationSet.this, android.R.layout.simple_list_item_1, janPanchayatNameList);
                                    String[] itemsList = janPanchayatNameList.toArray(new String[0]);
                                    binding.janpadPanchayatEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.janpadPanchayatEditTxt.setSimpleItems(itemsList);

                                    if (janPanchayatIdList.isEmpty()) {
                                        binding.janpadPanchayatEditTxtLayout.setEnabled(false);
                                        binding.janpadPanchayatEditTxt.setText("No Data Found");
                                    }
                                    if (!janpad.equals("")) {
                                        isJanpadSelected = true;
                                        binding.janpadPanchayatEditTxtLayout.setEnabled(true);
                                        binding.janpadPanchayatEditTxt.setText(Common.capitalizeWords(janpad), false);
                                        distictId = districtId;
                                        gramPanchayatDataGet(janPanchayatIdList.get(ExtensionsKt.getIndexIgnoreCase(janPanchayatNameList, janpad)));
                                    } else {
                                        mainLayoutVisible();
                                    }
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void disableAllEditTxt() {
        binding.districtEditTxtLayout.setEnabled(false);
        binding.janpadPanchayatEditTxtLayout.setEnabled(false);
        binding.gramPanchayatEditTxtLayout.setEnabled(false);
        binding.tehsilEditTxtLayout.setEnabled(false);
    }

    @TargetApi(Build.VERSION_CODES.O)
    private void disableAutoFill() {
        getWindow().getDecorView().setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
    }

    private void stateDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getStateData)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            stateIdList.clear();
                            stateNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                stateIdList.add(jsonObject1.getString("_id"));
                                stateNameList.add(jsonObject1.getString("name"));
                            }
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    stateListAdapter = new ArrayAdapter<>(LocationSet.this, android.R.layout.simple_list_item_1, stateNameList);
                                    String[] itemsList = stateNameList.toArray(new String[0]);
//                                    binding.stateEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
//                                    binding.stateEditTxt.setSimpleItems(itemsList);
//
//                                    if (!state.equals("")) {
//                                        isStateSelected = true;
//                                        binding.stateEditTxt.setText(state, false);
//                                        districtDataGet(stateIdList.get(stateNameList.indexOf(state)));
//                                    } else {
//                                        mainLayoutVisible();
//                                    }
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void districtDataGet(String stateId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(LocationSet.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(Const.getDistrictData + "&refId=" + stateId)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                okhttp3.Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        Logger.d(jsonObject.toString());
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            districtIdList.clear();
                            districtNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                districtIdList.add(jsonObject1.getString("_id"));
                                districtNameList.add(jsonObject1.getString("name"));
                            }
                            runOnUiThread(() -> {
                                binding.districtEditTxtLayout.setEnabled(true);
                                districtListAdapter = new ArrayAdapter<>(LocationSet.this, android.R.layout.simple_list_item_1, districtNameList);
                                String[] itemsList = districtNameList.toArray(new String[0]);
                                binding.districtEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                binding.districtEditTxt.setSimpleItems(itemsList);

                                Logger.d("Districts: " + districtNameList);
                                if (districtIdList.isEmpty()) {
                                    binding.districtEditTxt.setText("No Data Found");
                                    binding.districtEditTxtLayout.setEnabled(false);
                                }
                                if (!district.equals("")) {
                                    isDistrictSelected = true;
                                    binding.districtEditTxtLayout.setEnabled(true);
                                    binding.districtEditTxt.setText(district, false);
                                    janpadPanchayatDataGet(districtIdList.get(ExtensionsKt.getIndexIgnoreCase(districtNameList, district)));
                                } else {
                                    mainLayoutVisible();
                                }
                            });
                        }
                    } else {
                        Logger.d(response1.body().string());
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(LocationSet.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void progressVisible() {
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.mainLayout.setVisibility(View.GONE);
    }

    private void mainLayoutVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.VISIBLE);
    }
}