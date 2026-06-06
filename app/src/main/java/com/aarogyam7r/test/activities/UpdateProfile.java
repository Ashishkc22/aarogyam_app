package com.aarogyam7r.test.activities;

import android.annotation.TargetApi;
import android.content.Context;
import android.content.Intent;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.res.ResourcesCompat;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.databinding.ActivityUpdateProfileBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.ImageCompressor;
import com.aarogyam7r.test.helpers.IndianStateAbbreviationUtil;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.interfaces.ApiInterface;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.bumptech.glide.Glide;
import com.google.android.material.datepicker.CalendarConstraints;
import com.google.android.material.datepicker.DateValidatorPointBackward;
import com.google.android.material.datepicker.MaterialDatePicker;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hbisoft.pickit.PickiT;
import com.hbisoft.pickit.PickiTCallbacks;
import com.yalantis.ucrop.UCrop;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class UpdateProfile extends BaseActivity implements PickiTCallbacks {

    private ActivityUpdateProfileBinding binding;
    String frontOutputUri = "", frontPickImageUri = "", frontCroppedImage = "";
    String backOutputUri = "", backPickImageUri = "", backCroppedImage = "";
    String passportOutputUri = "", passportPickImageUri = "", passportCroppedImage = "";
    int IMAGE_PICK_CODE = 19394, IMAGE_WHAT_PICK_CODE = 4857574;
    PickiT pickiT;
    String flag = "", status = "", uploadFlag = "";
    boolean isNewPhoto = true;
    String frontImageUploadedUrl = "", backImageUploadedUrl = "", passportImageUploadedUrl = "";
    Boolean isStateSelected = false, isDistrictSelected = false, isTehsilSelected = false;
    ArrayList<String> tehsilNameList = new ArrayList<>(), tehsilIdList = new ArrayList<>();
    ArrayList<String> stateNameList = new ArrayList<>(), stateIdList = new ArrayList<>();
    ArrayList<String> districtNameList = new ArrayList<>(), districtIdList = new ArrayList<>();
    ArrayAdapter<String> stateListAdapter, districtListAdapter, tehsilListAdapter;
    Integer selectedAgeInYears;

    @Override
    public void onBackPressed() {
        backPressed();
    }

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityUpdateProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        pickiT = new PickiT(this, this, this);

        disableAutoFill();
        disableAllEditTxt();
        status = getIntent().getStringExtra("which");

        if (status.equals("pending")) {
            pendingScreenVisible();
        } else {
            stateDataGet();
            progressVisible();
        }

        binding.backBtn.setOnClickListener(v -> {
            backPressed();
        });

        CustomSpinnerAdapter adapter = new CustomSpinnerAdapter(this, android.R.layout.simple_spinner_item, List.of(getResources().getStringArray(R.array.userVerificationIdOptionList)));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        binding.verificationIdSpinner.setAdapter(adapter);
        binding.verificationIdSpinner.setSelection(0);

        binding.pincodeEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.pincodeEditTxt.getText().length() == 6) {
                    Common.showLoading(UpdateProfile.this);
                    getDataFromPinCode(binding.pincodeEditTxt.getText().toString());
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.stateEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isStateSelected = true;
                isDistrictSelected = false;
                isTehsilSelected = false;
                Common.showLoading(UpdateProfile.this);
                binding.districtEditTxt.setText("");
                binding.tehsilEditTxt.setText("");
                binding.tehsilEditTxtLayout.setEnabled(false);
                String selection = (String) adapterView.getItemAtPosition(i);
                districtDataGet(stateIdList.get(stateNameList.indexOf(selection)), "");
            }
        });

        binding.districtEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isDistrictSelected = true;
                isTehsilSelected = false;
                Common.showLoading(UpdateProfile.this);
                binding.tehsilEditTxt.setText("");
                String selection = (String) adapterView.getItemAtPosition(i);
                tehsilDataGet(districtIdList.get(districtNameList.indexOf(selection)));
            }
        });

        binding.tehsilEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isTehsilSelected = true;
            }
        });

        binding.dateOfBirthEditTxt.setOnClickListener(v -> {
            datePickerDialog();
        });

        binding.frontPickImageCenterBtn.setOnClickListener(v -> {
            flag = "0";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.frontPickImageTxtBtn.setOnClickListener(v -> {
            flag = "0";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.frontCropBtn.setOnClickListener(v -> {
            flag = "0";
            frontOutputUri = getExternalFilesDir(null) + "/" + System.currentTimeMillis() + ".png";
            File file2 = new File(frontOutputUri);
            File file = new File(frontPickImageUri);
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                    .withAspectRatio(3, 2)
                    .start(this);
        });


        binding.backPickImageCenterBtn.setOnClickListener(v -> {
            flag = "1";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.backPickImageTxtBtn.setOnClickListener(v -> {
            flag = "1";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.backCropBtn.setOnClickListener(v -> {
            flag = "1";
            backOutputUri = getExternalFilesDir(null) + "/" + System.currentTimeMillis() + ".png";
            File file2 = new File(backOutputUri);
            File file = new File(backPickImageUri);
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                    .withAspectRatio(3, 2)
                    .start(this);
        });


        ///////////////

        binding.passportPickImageCenterBtn.setOnClickListener(v -> {
            flag = "2";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false").putExtra("type", "passport")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.passportPickImageTxtBtn.setOnClickListener(v -> {
            flag = "2";
            Intent intent = new Intent(UpdateProfile.this, PhotoSelect.class).putExtra("isFirstPick", "false").putExtra("type", "passport")
                    .putExtra("hideAadhaarStructure", true);
            startActivityForResult(intent, IMAGE_WHAT_PICK_CODE);
        });

        binding.passportCropBtn.setOnClickListener(v -> {
            flag = "2";
            passportOutputUri = getExternalFilesDir(null) + "/" + System.currentTimeMillis() + ".png";
            File file2 = new File(passportOutputUri);
            File file = new File(passportPickImageUri);
            UCrop.of(Uri.fromFile(file), Uri.fromFile(file2))
                    .withAspectRatio(1.8f, 2f)
                    .start(this);
        });

        binding.emergencyNoEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.emergencyNoEditTxt.getText().toString().equals("")) {
                    binding.emergencyNoEditTxtLayout.setEndIconVisible(false);
                } else {
                    char firstDigit = binding.emergencyNoEditTxt.getText().toString().charAt(0);
                    if (firstDigit == '6' || firstDigit == '7' || firstDigit == '8' || firstDigit == '9') {
                        binding.emergencyNoEditTxt.setError(null);
                    } else {
                        binding.emergencyNoEditTxt.setError("Emergency Mobile no. should start with 6,7,8,9");
                    }
                    binding.emergencyNoEditTxtLayout.setEndIconVisible(true);
                }
                if (binding.emergencyNoEditTxt.getText().length() == 10) {
                    Common.hideKeyboardFrom(UpdateProfile.this, binding.emergencyNoEditTxt);
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.saveBtn.setOnClickListener(v -> {
            shouldSave();
        });
    }

    private void stateDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(UpdateProfile.this));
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
                                    Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
                                    stateListAdapter = new ArrayAdapter<>(UpdateProfile.this, android.R.layout.simple_list_item_1, stateNameList);
                                    String[] itemsList = stateNameList.toArray(new String[0]);
                                    binding.stateEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.stateEditTxt.setSimpleItems(itemsList);

                                    mainLayoutVisible();
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
        binding.pendingScreen.setVisibility(View.GONE);
    }

    private void mainLayoutVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.VISIBLE);
        binding.pendingScreen.setVisibility(View.GONE);
    }

    private void pendingScreenVisible() {
        binding.progressBar.setVisibility(View.GONE);
        binding.mainLayout.setVisibility(View.GONE);
        binding.pendingScreen.setVisibility(View.VISIBLE);
    }

    private void disableAllEditTxt() {
        binding.districtEditTxtLayout.setEnabled(false);
        binding.tehsilEditTxtLayout.setEnabled(false);
    }

    @TargetApi(Build.VERSION_CODES.O)
    private void disableAutoFill() {
        getWindow().getDecorView().setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
    }

    private void tehsilDataGet(String distId) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(UpdateProfile.this));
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
                                    Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
                                    tehsilListAdapter = new ArrayAdapter<>(UpdateProfile.this, android.R.layout.simple_list_item_1, tehsilNameList);
                                    String[] itemsList = tehsilNameList.toArray(new String[0]);
                                    binding.tehsilEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.tehsilEditTxt.setSimpleItems(itemsList);

                                    if (tehsilIdList.isEmpty()) {
                                        binding.tehsilEditTxtLayout.setEnabled(false);
                                        binding.tehsilEditTxt.setText("No Data Found");
                                    }
                                    mainLayoutVisible();
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void districtDataGet(String stateId, String district) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(UpdateProfile.this));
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
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.districtEditTxtLayout.setEnabled(true);
                                    districtListAdapter = new ArrayAdapter<>(UpdateProfile.this, android.R.layout.simple_list_item_1, districtNameList);
                                    String[] itemsList = districtNameList.toArray(new String[0]);
                                    binding.districtEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.districtEditTxt.setSimpleItems(itemsList);

                                    if (districtIdList.isEmpty()) {
                                        binding.districtEditTxt.setText("No Data Found");
                                        binding.districtEditTxtLayout.setEnabled(false);
                                    }
                                    if (!district.equals("")) {
                                        for (int i = 0; i < districtNameList.size(); i++) {
                                            if (districtNameList.get(i).equalsIgnoreCase(district)) {
                                                binding.districtEditTxt.setText(district, false);
                                                isDistrictSelected = true;
                                                Common.showLoading(UpdateProfile.this);
                                                tehsilDataGet(districtIdList.get(getIndexIgnoreCase(districtNameList, district)));
                                                break;
                                            }
                                        }
                                    }
                                    mainLayoutVisible();
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        if (event.getAction() == MotionEvent.ACTION_DOWN) {
            View v = getCurrentFocus();
            if ( v instanceof EditText) {
                Rect outRect = new Rect();
                v.getGlobalVisibleRect(outRect);
                if (!outRect.contains((int)event.getRawX(), (int)event.getRawY())) {
                    v.clearFocus();
                    InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
                    imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                }
            }
        }
        return super.dispatchTouchEvent( event );
    }

    private void backPressed() {
        if (status.equals("pending")) {
            finish();
        } else {
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
            builder.setTitle("Are you sure?")
                    .setMessage("Are you sure you want to go back?");

            View customButtonView = LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null);
            Button noBtn = customButtonView.findViewById(R.id.noBtn);
            Button yesBtn = customButtonView.findViewById(R.id.yesBtn);
            builder.setView(customButtonView);
            AlertDialog dialog = builder.show();

            yesBtn.setOnClickListener(v -> {
                dialog.dismiss();
                finish();
            });

            noBtn.setOnClickListener(v -> {
                dialog.dismiss();
            });
        }
    }

    public static int getIndexIgnoreCase(List<String> list, String target) {
        if (list == null || target == null) {
            return -1; // Return -1 if the list or target is null
        }

        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).equalsIgnoreCase(target)) {
                return i; // Return the index if match found (ignoring case)
            }
        }
        return -1; // Return -1 if no match found
    }

    public class CustomSpinnerAdapter extends ArrayAdapter<String> {
        private Context mContext;
        private List<String> mData;
        private Typeface mFont;

        public CustomSpinnerAdapter(Context context, int resource, List<String> data) {
            super(context, resource, data);
            mContext = context;
            mData = data;
            mFont = ResourcesCompat.getFont(context, R.font.outfit_regular);
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            TextView view = (TextView) super.getView(position, convertView, parent);
            view.setTypeface(mFont);
            return view;
        }

        @Override
        public View getDropDownView(int position, View convertView, ViewGroup parent) {
            TextView view = (TextView) super.getDropDownView(position, convertView, parent);
            view.setTypeface(mFont);
            return view;
        }
    }

    private void datePickerDialog() {
        Calendar calendar1 = Calendar.getInstance();
        if (!binding.dateOfBirthEditTxt.getText().toString().equals("")) {
            calendar1.set(Integer.valueOf(binding.dateOfBirthEditTxt.getText().toString().split("/")[2]), Integer.valueOf(Integer.valueOf(binding.dateOfBirthEditTxt.getText().toString().split("/")[1]) - 1), Integer.valueOf(binding.dateOfBirthEditTxt.getText().toString().split("/")[0]));
        }

        CalendarConstraints.Builder calendarConstraints = new CalendarConstraints.Builder()
                .setValidator(DateValidatorPointBackward.now());

        MaterialDatePicker<Long> materialDatePicker = MaterialDatePicker.Builder.datePicker()
                .setTitleText("Select Date Of Birth")
                .setSelection(binding.dateOfBirthEditTxt.getText().toString().equals("") ? null : calendar1.getTimeInMillis())
                .setTheme(R.style.DatePickerStyle)
                .setTextInputFormat(new SimpleDateFormat("dd/MM/yyyy"))
                .setInputMode(MaterialDatePicker.INPUT_MODE_TEXT)
                .setCalendarConstraints(calendarConstraints.build())
                .build();

        materialDatePicker.addOnPositiveButtonClickListener(selection -> {
            Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
            calendar.setTimeInMillis(selection);
            SimpleDateFormat formatter = new SimpleDateFormat("dd/MM/yyyy");
            String dateString = formatter.format(new Date(calendar.getTimeInMillis()));

            Calendar today = Calendar.getInstance();
            int age = today.get(Calendar.YEAR) - calendar.get(Calendar.YEAR);
            if (today.get(Calendar.DAY_OF_YEAR) < calendar.get(Calendar.DAY_OF_YEAR)) {
                age--;
            }
            selectedAgeInYears = age;

            binding.dateOfBirthEditTxt.setText(dateString);
        });

        materialDatePicker.show(getSupportFragmentManager(), "tag");
    }

    private void getDataFromPinCode(String pincode) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                MediaType JSON = MediaType.parse("application/json; charset=utf-8");


                Request request = new Request.Builder()
                        .url("https://api.postalpincode.in/pincode/" + pincode)
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    Common.closeLoading();
                    JSONArray jsonArray = new JSONArray(response1.body().string());
                    JSONObject jsonObject = jsonArray.getJSONObject(0);
                    if (jsonObject.getString("Status").equals("Error")) {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(UpdateProfile.this, "Pin code is not valid", Toast.LENGTH_SHORT).show();
                            }
                        });
                    } else if (jsonObject.getString("Status").equals("Success")) {
                        JSONArray postOfficeArray = jsonObject.getJSONArray("PostOffice");
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    JSONObject obj = postOfficeArray.getJSONObject(0);

                                    String district = obj.getString("District");
                                    String stateFull = obj.getString("State");
                                    String stateShort = IndianStateAbbreviationUtil.getAbbreviation(obj.getString("State"));

                                    for (int i = 0; i < stateNameList.size(); i++) {
                                        if (stateNameList.get(i).length() == 2) {
                                            if (stateNameList.get(i).equalsIgnoreCase(stateShort)) {
                                                setStateFromPincode(stateShort, district);
                                                break;
                                            }
                                        } else {
                                            if (stateNameList.get(i).equalsIgnoreCase(stateFull)) {
                                                setStateFromPincode(stateFull, district);
                                                break;
                                            }
                                        }
                                    }
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void setStateFromPincode(String state, String district) {
        binding.stateEditTxt.setText(state, false);
        isStateSelected = true;
        Common.showLoading(UpdateProfile.this);
        districtDataGet(stateIdList.get(getIndexIgnoreCase(stateNameList, state)), district);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
            Uri uri;
            switch (flag) {
                case "0":
                    binding.frontPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.frontCropBtn.setVisibility(View.VISIBLE);
                    binding.frontPickImageCenterBtn.setVisibility(View.GONE);
                    uri = data.getData();
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
                case "1":
                    binding.backPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.backCropBtn.setVisibility(View.VISIBLE);
                    binding.backPickImageCenterBtn.setVisibility(View.GONE);
                    uri = data.getData();
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
                case "2":
                    binding.passportPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.passportCropBtn.setVisibility(View.VISIBLE);
                    binding.passportPickImageCenterBtn.setVisibility(View.GONE);
                    uri = data.getData();
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
            }
        } else if (requestCode == IMAGE_WHAT_PICK_CODE && resultCode == 400) {
            Uri uri;
            switch (flag) {
                case "0":
                    binding.frontPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.frontCropBtn.setVisibility(View.VISIBLE);
                    binding.frontPickImageCenterBtn.setVisibility(View.GONE);
                    uri = Uri.parse(data.getStringExtra("path"));
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
                case "1":
                    binding.backPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.backCropBtn.setVisibility(View.VISIBLE);
                    binding.backPickImageCenterBtn.setVisibility(View.GONE);
                    uri = Uri.parse(data.getStringExtra("path"));
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
                case "2":
                    binding.passportPickImageTxtBtn.setVisibility(View.VISIBLE);
                    isNewPhoto = true;
                    binding.passportCropBtn.setVisibility(View.VISIBLE);
                    binding.passportPickImageCenterBtn.setVisibility(View.GONE);
                    uri = Uri.parse(data.getStringExtra("path"));
                    pickiT.getPath(uri, Build.VERSION.SDK_INT);
                    break;
            }
        } else if (requestCode == UCrop.REQUEST_CROP && resultCode == RESULT_OK) {
            Uri resultUri;
            switch (flag) {
                case "0":
                    isNewPhoto = false;
                    resultUri = UCrop.getOutput(data);
                    binding.frontCropBtn.setVisibility(View.VISIBLE);
                    binding.frontPickImageCenterBtn.setVisibility(View.GONE);
                    pickiT.getPath(resultUri, Build.VERSION.SDK_INT);
                    break;
                case "1":
                    isNewPhoto = false;
                    resultUri = UCrop.getOutput(data);
                    binding.backCropBtn.setVisibility(View.VISIBLE);
                    binding.backPickImageCenterBtn.setVisibility(View.GONE);
                    pickiT.getPath(resultUri, Build.VERSION.SDK_INT);
                    break;
                case "2":
                    isNewPhoto = false;
                    resultUri = UCrop.getOutput(data);
                    binding.passportCropBtn.setVisibility(View.VISIBLE);
                    binding.passportPickImageCenterBtn.setVisibility(View.GONE);
                    pickiT.getPath(resultUri, Build.VERSION.SDK_INT);
                    break;
            }
        }
    }

    private void shouldSave() {
        if (!binding.addressEditTxt.getText().toString().equals("")) {
            if (!binding.stateEditTxt.getText().toString().equals("")) {
                if (!binding.districtEditTxt.getText().toString().equals("")) {
                    if (!binding.tehsilEditTxt.getText().toString().equals("")) {
                        if (!binding.bloodGroupEditTxt.getText().toString().equals("")) {
                            if (!binding.dateOfBirthEditTxt.getText().toString().equals("")) {
                                if (!frontPickImageUri.equals("") || !frontCroppedImage.equals("")) {
                                    if (!backPickImageUri.equals("") || !backCroppedImage.equals("")) {
                                        if (!passportPickImageUri.equals("") || !passportCroppedImage.equals("")) {
                                            if (binding.emergencyNoEditTxt.getText().length() == 10) {
                                                char firstDigit2 = binding.emergencyNoEditTxt.getText().toString().charAt(0);
                                                if (firstDigit2 == '6' || firstDigit2 == '7' || firstDigit2 == '8' || firstDigit2 == '9') {
                                                    Common.showLoading(UpdateProfile.this);
                                                    userDataCall();
                                                } else {
                                                    Toast.makeText(this, "Emergency Mobile no. should start with 6,7,8,9", Toast.LENGTH_SHORT).show();
                                                }
                                            } else {
                                                Toast.makeText(this, "Enter 10-Digit Emergency number", Toast.LENGTH_SHORT).show();
                                            }
                                        } else {
                                            Toast.makeText(this, "Select your passport image", Toast.LENGTH_SHORT).show();
                                        }
                                    } else {
                                        Toast.makeText(this, "Select id proof back image", Toast.LENGTH_SHORT).show();
                                    }
                                } else {
                                    Toast.makeText(this, "Select id proof front image", Toast.LENGTH_SHORT).show();
                                }
                            } else {
                                Toast.makeText(this, "Select date of birth", Toast.LENGTH_SHORT).show();
                            }
                        } else {
                            Toast.makeText(this, "Select blood group", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Select tehsil", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Select district", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Select state", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(this, "Enter address", Toast.LENGTH_SHORT).show();
        }
    }

    private void userDataCall() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("token", UserDetails.getUserToken(UpdateProfile.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getUserData + "?token=" + UserDetails.getUserToken(UpdateProfile.this))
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
                            Common.closeLoading();
                            Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        String phone = jsonObject.getJSONObject("data").getString("phone");
                                        if (phone.equals(binding.emergencyNoEditTxt.getText().toString())) {
                                            Toast.makeText(UpdateProfile.this, "Mobile no. and emergency no. cannot be same", Toast.LENGTH_LONG).show();
                                        } else {
                                            Common.showLoading(UpdateProfile.this);
                                            uploadFlag = "0";
                                            compressImage();
                                        }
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
                                Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void compressImage() {
        File file = null;
        switch (uploadFlag) {
            case "0":
                file = new File(frontOutputUri);
                break;
            case "1":
                file = new File(backOutputUri);
                break;
            case "2":
                file = new File(passportOutputUri);
                break;
        }

        ImageCompressor.compressImage(file, System.currentTimeMillis() + ".png", new ImageCompressor.OnCompressionListener() {
            @Override
            public void onCompressionComplete(File file) {
                switch (uploadFlag) {
                    case "0":
                        uploadImages(file.getPath(), "0");
                        break;
                    case "1":
                        uploadImages(file.getPath(), "1");
                        break;
                    case "2":
                        uploadImages(file.getPath(), "2");
                        break;
                }
            }

            @Override
            public void onCompressionFailed(String error) {
                switch (uploadFlag) {
                    case "0":
                        uploadImages(frontOutputUri, "0");
                        break;
                    case "1":
                        uploadImages(backOutputUri, "1");
                        break;
                    case "2":
                        uploadImages(passportOutputUri, "2");
                        break;
                }
            }
        });
    }

    private void uploadImages(String image, String flag) {
        //creating request body for file
        File ff = new File(image);

        MultipartBody.Part filePart = MultipartBody.Part.createFormData("files", ff.getName(),
                RequestBody.create(MediaType.parse("image/*"), ff));

        //The gson builder
        Gson gson = new GsonBuilder()
                .setLenient()
                .create();

        //creating retrofit object
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(Const.uploadFile + "/")
                .addConverterFactory(GsonConverterFactory.create(gson))
                .build();

        //creating our api
        ApiInterface api = retrofit.create(ApiInterface.class);

        //creating a call and calling the upload image method
        retrofit2.Call<ResponseBody> call = api.uploadFiles(filePart);

        //finally performing the call
        call.enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(retrofit2.Call<ResponseBody> call, retrofit2.Response<ResponseBody> response) {
                Log.e("TAGfile", "response-------->" + response.toString());
                if (response.body() != null) {
                    try {
                        JSONObject JS = new JSONObject(response.body().string());
                        if (JS.getString("status").equals("success")) {
                            if (flag.equals("0")) {
                                frontImageUploadedUrl = JS.getString("path");
                                uploadFlag = "1";
                                compressImage();
                            } else if (flag.equals("1")) {
                                backImageUploadedUrl = JS.getString("path");
                                uploadFlag = "2";
                                compressImage();
                            } else {
                                passportImageUploadedUrl = JS.getString("path");
                                saveProfileDetails();
                            }
                        } else {
                            Common.closeLoading();
                            Toast.makeText(getApplicationContext(), JS.getString("message"), Toast.LENGTH_SHORT).show();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }

            @Override
            public void onFailure(retrofit2.Call<ResponseBody> call, Throwable t) {
                Common.closeLoading();
                Toast.makeText(getApplicationContext(), t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveProfileDetails() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                JSONObject idProof = new JSONObject();
                try {
                    idProof.put("type", binding.verificationIdSpinner.getSelectedItem().toString());
                    idProof.put("front", frontImageUploadedUrl);
                    idProof.put("back", backImageUploadedUrl);

                    postParam.put("passportImage", passportImageUploadedUrl);
                    postParam.put("address", binding.addressEditTxt.getText().toString());
                    postParam.put("state", binding.stateEditTxt.getText().toString());
                    postParam.put("district", binding.districtEditTxt.getText().toString());
                    postParam.put("id_proof", idProof);
                    postParam.put("emergency_contact", binding.emergencyNoEditTxt.getText().toString());
                    postParam.put("blood_group", binding.bloodGroupEditTxt.getText().toString());
                    postParam.put("dob", binding.dateOfBirthEditTxt.getText().toString());
                    postParam.put("address", binding.addressEditTxt.getText().toString());
//                    postParam.put("status", "Verification Pending");
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.updateUser)
                        .patch(body)
                        .addHeader("Authorization", UserDetails.getUserToken())
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject jsonObject2 = new JSONObject(response1.body().string());
                        if (jsonObject2.getString("status").equals("failed")) {
                            System.out.println(jsonObject2);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    try {
                                        Toast.makeText(UpdateProfile.this, jsonObject2.getString("message"), Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        } else if (jsonObject2.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Toast.makeText(UpdateProfile.this, "Details sent for verification", Toast.LENGTH_SHORT).show();
                                        Intent intent = new Intent();
                                        setResult(200, intent);
                                        finish();
                                    } catch (Exception e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        System.out.println(response1.body().string());
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(UpdateProfile.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    @Override
    public void PickiTonUriReturned() {

    }

    @Override
    public void PickiTonStartListener() {

    }

    @Override
    public void PickiTonProgressUpdate(int progress) {

    }

    @Override
    public void PickiTonCompleteListener(String path, boolean wasDriveFile, boolean wasUnknownProvider, boolean wasSuccessful, String Reason) {
        if (wasSuccessful) {
            switch (flag) {
                case "0":
                    if (isNewPhoto) {
                        frontOutputUri = path;
                        frontPickImageUri = path;
                    } else {
                        frontCroppedImage = path;
                    }
                    Glide.with(this).load(path).into(binding.frontImageView);
                    break;
                case "1":
                    if (isNewPhoto) {
                        backOutputUri = path;
                        backPickImageUri = path;
                    } else {
                        backCroppedImage = path;
                    }
                    Glide.with(this).load(path).into(binding.backImageView);
                    break;
                case "2":
                    if (isNewPhoto) {
                        passportOutputUri = path;
                        passportPickImageUri = path;
                    } else {
                        passportCroppedImage = path;
                    }
                    Glide.with(this).load(path).into(binding.passportImageView);
                    break;
            }
        } else {
            Toast.makeText(this, "Something went wrong!", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void PickiTonMultipleCompleteListener(ArrayList<String> paths, boolean wasSuccessful, String Reason) {

    }
}
