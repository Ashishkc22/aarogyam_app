package com.aarogyam7r.test.dialogs;

import android.annotation.TargetApi;
import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.databinding.DlgOneTimeLocationBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.Constants;
import com.aarogyam7r.test.utils.ExtensionsKt;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class LocationSetDialog extends Dialog {

    Activity getActivity;
    String address;
    String distictId = "";
    ArrayAdapter<String> stateListAdapter, districtListAdapter, janpadListAdapter, gramListAdapter, tehsilListAdapter;

    public LocationSetDialog(@NonNull Context context, Activity activity, String location) {
        super(context);
        getActivity = activity;
        address = location;
    }

    private DlgOneTimeLocationBinding binding;
    Boolean isStateSelected = true, isDistrictSelected = false, isJanpadSelected = false, isGramSelected = false, isTehsilSelected = false;
    ArrayList<String> stateNameList = new ArrayList<>(), stateIdList = new ArrayList<>();
    ArrayList<String> districtNameList = new ArrayList<>(), districtIdList = new ArrayList<>();

    ArrayList<String> janPanchayatNameList = new ArrayList<>(), janPanchayatIdList = new ArrayList<>();

    ArrayList<String> gramPanchayatNameList = new ArrayList<>(), gramPanchayatIdList = new ArrayList<>();

    ArrayList<String> tehsilNameList = new ArrayList<>(), tehsilIdList = new ArrayList<>();

    public String state = Constants.STATE_MP, district = "", janpad = "", gram = "", tehsil = "", villOrCity = "", city = "";

    public Boolean isSubmitClicked = false;

    @Override
    public void onBackPressed() {
        isSubmitClicked = false;
        dismiss();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DlgOneTimeLocationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        getWindow().setLayout(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);

        disableAutoFill();
        disableAllEditTxt();

        binding.radio1.setChecked(true);
        villageSelected();

        if (!address.equals("")) {
            if (address.split(", ").length == 6) {
                district = address.split(", ")[2];
                janpad = address.split(", ")[5];
                tehsil = address.split(", ")[1].trim();
                city = address.split(", ")[0];
                villOrCity = address.split(", ")[4];
                gram = "No, No";
                binding.cityEditTxt.setText(city);
            } else {
                district = address.split(", ")[3];
                janpad = address.split(", ")[6];
                tehsil = address.split(", ")[2].trim();
                villOrCity = address.split(", ")[5];
                gram = address.split(", ")[0] + ", " + address.split(", ")[1];
                if (janpad.equals("-1")) {
                    janpad = "";
                }
            }
        }

        binding.submitBtn.setEnabled(false);

        progressVisible();
        districtDataGet(Constants.STATE_MP_ID);
//        stateDataGet();

        binding.closeBtn.setOnClickListener(v -> {
            isSubmitClicked = false;
            dismiss();
        });

//        binding.stateEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
//            @Override
//            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
//                isStateSelected = true;
//                isDistrictSelected = false;
//                isJanpadSelected = false;
//                isGramSelected = false;
//                isTehsilSelected = false;
//                Common.showLoading(getActivity);
//                binding.districtEditTxt.setText("");
//                binding.janpadPanchayatEditTxt.setText("");
//                binding.gramPanchayatEditTxt.setText("");
//                binding.tehsilEditTxt.setText("");
//                binding.janpadPanchayatEditTxtLayout.setEnabled(false);
//                binding.gramPanchayatEditTxtLayout.setEnabled(false);
//                binding.tehsilEditTxtLayout.setEnabled(false);
//                String selection = (String) adapterView.getItemAtPosition(i);
//                districtDataGet(stateIdList.get(stateNameList.indexOf(selection)));
//                shouldEnableBtn();
//                Common.hideKeyboardFrom(getContext(), binding.stateEditTxt);
//            }
//        });

        binding.districtEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isDistrictSelected = true;
                isJanpadSelected = false;
                isGramSelected = false;
                isTehsilSelected = false;
                Common.showLoading(getActivity);
                binding.janpadPanchayatEditTxt.setText("");
                binding.gramPanchayatEditTxt.setText("");
                binding.tehsilEditTxt.setText("");
                binding.gramPanchayatEditTxtLayout.setEnabled(false);
                binding.tehsilEditTxtLayout.setEnabled(false);
                String selection = (String) adapterView.getItemAtPosition(i);
                distictId = districtIdList.get(districtNameList.indexOf(selection));
                janpadPanchayatDataGet(districtIdList.get(districtNameList.indexOf(selection)));
                shouldEnableBtn();
                Common.hideKeyboardFrom(getContext(), binding.districtEditTxt);
            }
        });

        binding.janpadPanchayatEditTxt.setOnItemClickListener((adapterView, view, i, l) -> {
            isJanpadSelected = true;
            isGramSelected = false;
            isTehsilSelected = false;
            Common.showLoading(getActivity);
            binding.gramPanchayatEditTxt.setText("");
            binding.tehsilEditTxt.setText("");
            binding.tehsilEditTxtLayout.setEnabled(false);
            String selection = (String) adapterView.getItemAtPosition(i);
            shouldEnableBtn();
            Common.hideKeyboardFrom(getContext(), binding.janpadPanchayatEditTxt);

            int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);
            if (selectedRadioButton.getText().toString().equals("City")) {
                tehsilDataGet(distictId);
            }
            gramPanchayatDataGet(janPanchayatIdList.get(janPanchayatNameList.indexOf(selection)));
        });

        binding.gramPanchayatEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isGramSelected = true;
                isTehsilSelected = false;
                Common.showLoading(getActivity);
                binding.tehsilEditTxt.setText("");
                tehsilDataGet(distictId);
                shouldEnableBtn();
                Common.hideKeyboardFrom(getContext(), binding.gramPanchayatEditTxt);
            }
        });

        binding.tehsilEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isTehsilSelected = true;
                shouldEnableBtn();
                Common.hideKeyboardFrom(getContext(), binding.tehsilEditTxt);
            }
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

        binding.radioGroup.setOnCheckedChangeListener((radioGroup, i) -> {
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
//                if (gram.equals("")) {
//                    binding.gramPanchayatEditTxt.setText("");
//                    isGramSelected = false;
//                }
                villageSelected();
                binding.tehsilEditTxt.setEnabled(isTehsilSelected);
            }
            shouldEnableBtn();
        });

        binding.submitBtn.setOnClickListener(v -> {
            int selectedRadioButtonId = binding.radioGroup.getCheckedRadioButtonId();
            RadioButton selectedRadioButton = findViewById(selectedRadioButtonId);

//            state = binding.stateEditTxt.getText().toString();
            district = binding.districtEditTxt.getText().toString();
            janpad = binding.janpadPanchayatEditTxt.getText().toString();

            if (selectedRadioButton.getText().toString().equals("City")) {
                city = binding.cityEditTxt.getText().toString();
                gram = "";
            } else {
                gram = binding.gramPanchayatEditTxt.getText().toString();
            }

            tehsil = binding.tehsilEditTxt.getText().toString();

            villOrCity = selectedRadioButton.getText().toString();

            isSubmitClicked = true;
            dismiss();
        });
    }

    private void villageSelected() {
        binding.gramPanchayatEditTxtLayout.setVisibility(View.VISIBLE);
        binding.cityEditTxtLayout.setVisibility(View.GONE);
    }

    private void citySelected() {
        binding.gramPanchayatEditTxtLayout.setVisibility(View.GONE);
        binding.cityEditTxtLayout.setVisibility(View.VISIBLE);
    }

    private void clearSaved() {
        district = "";
        janpad = "";
        gram = "";
        tehsil = "";
        city = "";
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
                                if (isGramSelected) {
                                    binding.submitBtn.setEnabled(true);
                                } else {
                                    binding.submitBtn.setEnabled(false);
                                }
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
//                    postParam.put("token", UserDetails.getUserToken(getContext()));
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
                            dismiss();
                        } else if (jsonObject.getString("status").equals("success")) {
                            tehsilIdList.clear();
                            tehsilNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                tehsilIdList.add(jsonObject1.getString("_id"));
                                tehsilNameList.add(jsonObject1.getString("name"));
                            }
                            getActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.tehsilEditTxtLayout.setEnabled(true);
                                    tehsilListAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, tehsilNameList);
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
                        dismiss();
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
//                    postParam.put("token", UserDetails.getUserToken(getContext()));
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
                            dismiss();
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
                            getActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.gramPanchayatEditTxtLayout.setEnabled(true);
                                    gramListAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, gramPanchayatNameList);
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
                        dismiss();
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
//                    postParam.put("token", UserDetails.getUserToken(getContext()));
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
                            dismiss();
                        } else if (jsonObject.getString("status").equals("success")) {
                            janPanchayatIdList.clear();
                            janPanchayatNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                janPanchayatIdList.add(jsonObject1.getString("_id"));
                                janPanchayatNameList.add(jsonObject1.getString("name"));
                            }
                            getActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.janpadPanchayatEditTxtLayout.setEnabled(true);
                                    janpadListAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, janPanchayatNameList);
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
                        dismiss();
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
//                    postParam.put("token", UserDetails.getUserToken(getContext()));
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
                            dismiss();
                        } else if (jsonObject.getString("status").equals("success")) {
                            stateIdList.clear();
                            stateNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                stateIdList.add(jsonObject1.getString("_id"));
                                stateNameList.add(jsonObject1.getString("name"));
                            }
                            getActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    stateListAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, stateNameList);
                                    String[] stateList = stateNameList.toArray(new String[0]);
//                                    binding.stateEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
//                                    binding.stateEditTxt.setSimpleItems(stateList);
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
                        dismiss();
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
//                    postParam.put("token", UserDetails.getUserToken(getContext()));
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
                            dismiss();
                        } else if (jsonObject.getString("status").equals("success")) {
                            districtIdList.clear();
                            districtNameList.clear();
                            for (int i = 0; i < jsonArray.length(); i++) {
                                JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                                districtIdList.add(jsonObject1.getString("_id"));
                                districtNameList.add(jsonObject1.getString("name"));
                            }
                            getActivity.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.districtEditTxtLayout.setEnabled(true);
                                    districtListAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_list_item_1, districtNameList);
                                    String[] itemsList = districtNameList.toArray(new String[0]);
                                    binding.districtEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.districtEditTxt.setSimpleItems(itemsList);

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
                                }
                            });
                        }
                    } else {
                        dismiss();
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
