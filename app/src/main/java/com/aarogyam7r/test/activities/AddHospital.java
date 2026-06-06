package com.aarogyam7r.test.activities;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.TextView;
import android.widget.Toast;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.adapters.DoctorsListAdapter;
import com.aarogyam7r.test.adapters.ImagesListAdapter;
import com.aarogyam7r.test.databinding.ActivityAddHospitalBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.GpsTracker;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.interfaces.ApiInterface;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.android.material.timepicker.MaterialTimePicker;
import com.google.android.material.timepicker.TimeFormat;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.hbisoft.pickit.PickiT;
import com.hbisoft.pickit.PickiTCallbacks;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Time;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;
import retrofit2.Callback;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AddHospital extends BaseActivity implements PickiTCallbacks {

    private ActivityAddHospitalBinding binding;
    int IMAGE_PICK_CODE = 3909;
    int currentUploadingImage = 0;
    PickiT pickiT;
    ArrayAdapter<String> stateListAdapter, districtListAdapter, categoryListAdapter, specializationListAdapter;
    ArrayList<String> stateNameList = new ArrayList<>(), stateIdList = new ArrayList<>();
    ArrayList<String> districtNameList = new ArrayList<>(), districtIdList = new ArrayList<>();
    ArrayList<Integer> langList = new ArrayList<>();
    ArrayList<String> basicFacList = new ArrayList<>(), advanceFacList = new ArrayList<>(), hospitalRateItemsList = new ArrayList<>();
    boolean[] selectedSpecialization;
    ArrayList<String> categoryNameList = new ArrayList<>(), specializationNameList = new ArrayList<>();
    String[] specializationList;
    boolean wasUriListEmpty = true;
    ImagesListAdapter imagesListAdapter;
    DoctorsListAdapter doctorsListAdapter;
    Boolean isStateSelected = false, isDistrictSelected = false;
    String state = "", district = "";
    int REQUEST_LOCATION_PERMISSION = 3998434;
    JSONArray basicSelectedJsonArray = new JSONArray();

    JSONArray advanceSelectedJsonArray = new JSONArray();

    JSONArray hospitalRateSelectedJsonArray = new JSONArray();
    ArrayList<String> imageUriList = new ArrayList<>();

    ArrayList<String> drNameList = new ArrayList<>(), drSpecializationList = new ArrayList<>(), drExperienceList = new ArrayList<>(), drStayOrVisitingList = new ArrayList<>();
    JSONObject jsonObject = new JSONObject();
    String whichScreen = "";
    String uploadedSignImageLink = "";
    ArrayList<String> uploadedImageLinkList = new ArrayList<>();

    @Override
    public void onBackPressed() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
        builder.setTitle("Are you sure?")
                .setMessage("Are you sure you want to go back? this form will be saved. You can come back and edit it.");

        View customButtonView = LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null);
        Button noBtn = customButtonView.findViewById(R.id.noBtn);
        Button yesBtn = customButtonView.findViewById(R.id.yesBtn);
        builder.setView(customButtonView);
        androidx.appcompat.app.AlertDialog dialog = builder.show();

        yesBtn.setOnClickListener(v ->{
            dialog.dismiss();
            finish();
        });

        noBtn.setOnClickListener(v ->{
            dialog.dismiss();
        });
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddHospitalBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        pickiT = new PickiT(this, this, this);
        Paper.init(this);

        whichScreen = getIntent().getStringExtra("which");
        if (whichScreen.equals("Continue")) {
            if (Paper.book().contains("HospitalAdd")) {
                try {
                    jsonObject = Paper.book().read("HospitalAdd");
                    if (jsonObject.has("state")) {
                        state = jsonObject.getString("state");
                    }
                    if (jsonObject.has("district")) {
                        district = jsonObject.getString("district");
                    }
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        }

        try {
            if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
            } else {
                getLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        loadingVisible();
        binding.districtEditTxtLayout.setEnabled(false);
        stateDataGet();
        binding.authorityLayout.setVisibility(View.VISIBLE);
        binding.authoritySignOpenTxtView.setText("- Authority Sign");
        binding.photosLayout.setVisibility(View.GONE);
        binding.dateOfAgreementEditTxt.setText(Common.getTodayDate());
        if (whichScreen.equals("Continue")) {
            if (Paper.book().contains("HospitalAdd")) {
                loadLastForm();
            }
        }

        binding.clearPadBtn.setOnClickListener(v -> {
            binding.drawLayout.clearCanvas();
        });

        binding.backBtn.setOnClickListener(v ->{
            MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);
            builder.setTitle("Are you sure?")
                    .setMessage("Are you sure you want to go back? this form will be saved. You can come back and edit it.");

            View customButtonView = LayoutInflater.from(this).inflate(R.layout.back_dialog_btn_design, null);
            Button noBtn = customButtonView.findViewById(R.id.noBtn);
            Button yesBtn = customButtonView.findViewById(R.id.yesBtn);
            builder.setView(customButtonView);
            androidx.appcompat.app.AlertDialog dialog = builder.show();

            yesBtn.setOnClickListener(v2 ->{
                dialog.dismiss();
                finish();
            });

            noBtn.setOnClickListener(v2 ->{
                dialog.dismiss();
            });
        });

        binding.uploadPickOpenTxtView.setOnClickListener(v -> {
            if (binding.photosLayout.getVisibility() == View.VISIBLE) {
                binding.photosLayout.setVisibility(View.GONE);
                binding.uploadPickOpenTxtView.setText("+ Upload Pics");
            } else {
                binding.photosLayout.setVisibility(View.VISIBLE);
                binding.uploadPickOpenTxtView.setText("- Upload Pics");
            }
        });

        binding.authoritySignOpenTxtView.setOnClickListener(v -> {
            if (binding.authorityLayout.getVisibility() == View.VISIBLE) {
                binding.authorityLayout.setVisibility(View.GONE);
                binding.authoritySignOpenTxtView.setText("+ Authority Sign");
            } else {
                binding.authorityLayout.setVisibility(View.VISIBLE);
                binding.authoritySignOpenTxtView.setText("- Authority Sign");
            }
        });

//        binding.generalWardCheckBox.addOnCheckedStateChangedListener(new MaterialCheckBox.OnCheckedStateChangedListener() {
//            @Override
//            public void onCheckedStateChangedListener(@NonNull MaterialCheckBox checkBox, int state) {
//                if (binding.generalWardCheckBox.isChecked()) {
//                    binding.generalWardPriceEditTxtLayout.setVisibility(View.VISIBLE);
//                } else {
//                    binding.generalWardPriceEditTxtLayout.setVisibility(View.GONE);
//                }
//            }
//        });
//
//        binding.privateWardCheckBox.addOnCheckedStateChangedListener(new MaterialCheckBox.OnCheckedStateChangedListener() {
//            @Override
//            public void onCheckedStateChangedListener(@NonNull MaterialCheckBox checkBox, int state) {
//                if (binding.privateWardCheckBox.isChecked()) {
//                    binding.privateWardPriceEditTxtLayout.setVisibility(View.VISIBLE);
//                } else {
//                    binding.privateWardPriceEditTxtLayout.setVisibility(View.GONE);
//                }
//            }
//        });

        binding.stateEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isStateSelected = true;
                isDistrictSelected = false;
                Common.showLoading(AddHospital.this);
                binding.districtEditTxt.setText("");
                String selection = (String) adapterView.getItemAtPosition(i);
                try {
                    if (jsonObject.has("state")) {
                        jsonObject.remove("state");
                    }
                    jsonObject.put("state", selection);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
                districtDataGet(stateIdList.get(stateNameList.indexOf(selection)));
            }
        });

        binding.districtEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                isDistrictSelected = true;
                String selection = (String) adapterView.getItemAtPosition(i);
                try {
                    if (jsonObject.has("district")) {
                        jsonObject.remove("district");
                    }
                    jsonObject.put("district", selection);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        binding.selectCategoryEditTxt.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String selection = (String) adapterView.getItemAtPosition(i);
                try {
                    if (jsonObject.has("category")) {
                        jsonObject.remove("category");
                    }
                    jsonObject.put("category", selection);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        binding.entityNameEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("entity_name")) {
                        jsonObject.remove("entity_name");
                    }
                    jsonObject.put("entity_name", binding.entityNameEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.regEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("reg_no")) {
                        jsonObject.remove("reg_no");
                    }
                    jsonObject.put("reg_no", binding.regEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.establisedYearEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("established_in")) {
                        jsonObject.remove("established_in");
                    }
                    jsonObject.put("established_in", binding.establisedYearEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.drSpecializationEditTxt.setOnClickListener(v -> {
            createSpecializationDialog();
        });

        binding.drSpecializationEditTxtLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                createSpecializationDialog();
            }
        });

        binding.photosAddBtn.setOnClickListener(v -> {
//            com.github.dhaval2404.imagepicker.ImagePicker.with(this)
//                    .crop()
//                    .compress(1024)
//                    .start(IMAGE_PICK_CODE);

//            ImagePicker.Companion.with(this)
//                    .crop()
//                    .maxResultSize(512,512,true)
//                    .provider(ImageProvider.BOTH)
//                    .setMultipleAllowed(true)
//                    .createIntentFromDialog((Function1)(new Function1(){
//                        public Object invoke(Object var1){
//                            this.invoke((Intent)var1);
//                            return Unit.INSTANCE;
//                        }
//
//                        public final void invoke(@NotNull Intent it){
//                            Intrinsics.checkNotNullParameter(it,"it");
//                            imagePickerLauncher.launch(it);
//                        }
//                    }));
        });

        binding.addDrBtn.setOnClickListener(v -> {
            if (!binding.drNameEditTxt.getText().toString().trim().equals("")) {
                if (!binding.drSpecializationEditTxt.getText().toString().trim().equals("")) {
                    if (!binding.drExperienceEditTxt.getText().toString().trim().equals("")) {
                        if (!binding.radioBtnDrStay.isChecked() && !binding.radioBtnDrVisiting.isChecked()) {
                            Toast.makeText(this, "Select stay or visiting option", Toast.LENGTH_SHORT).show();
                        } else {
                            addDrInList();
                        }
                    } else {
                        Toast.makeText(this, "Enter experience", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(this, "Select specialization option", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Enter Dr. name", Toast.LENGTH_SHORT).show();
            }
        });

        binding.startTimeTxtView.setOnClickListener(v -> {
            String hour = binding.startTimeTxtView.getText().toString().split(":")[0];
            String minute = binding.startTimeTxtView.getText().toString().split(":")[1].split(" ")[0];
            timePickerOpen(binding.startTimeTxtView, hour, minute, "start_time");
        });

        binding.endTimeTxtView.setOnClickListener(v -> {
            String hour = binding.endTimeTxtView.getText().toString().split(":")[0];
            String minute = binding.endTimeTxtView.getText().toString().split(":")[1].split(" ")[0];
            timePickerOpen(binding.endTimeTxtView, hour, minute, "close_time");
        });

        binding.mondayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.tuesdayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.wednesdayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.thursdayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.fridayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.saturdayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.sundayCheckBox.setOnCheckedChangeListener((compoundButton, b) -> {
            timingsLocalSave();
        });

        binding.addressEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("address")) {
                        jsonObject.remove("address");
                    }
                    jsonObject.put("address", binding.addressEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.pincodeEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("pincode")) {
                        jsonObject.remove("pincode");
                    }
                    jsonObject.put("pincode", binding.pincodeEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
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
                try {
                    if (jsonObject.has("city")) {
                        jsonObject.remove("city");
                    }
                    jsonObject.put("city", binding.cityEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.numberEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("mobile_no")) {
                        jsonObject.remove("mobile_no");
                    }
                    jsonObject.put("mobile_no", binding.numberEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.telNoEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("tel_no")) {
                        jsonObject.remove("tel_no");
                    }
                    jsonObject.put("tel_no", binding.telNoEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.emailEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("email")) {
                        jsonObject.remove("email");
                    }
                    jsonObject.put("email", binding.emailEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.websiteEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("website")) {
                        jsonObject.remove("website");
                    }
                    jsonObject.put("website", binding.websiteEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.discountIpdEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("discount_ipd")) {
                        jsonObject.remove("discount_ipd");
                    }
                    jsonObject.put("discount_ipd", binding.discountIpdEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.discountOpdEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("discount_opd")) {
                        jsonObject.remove("discount_opd");
                    }
                    jsonObject.put("discount_opd", binding.discountOpdEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.discountMedicineEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("discount_medicine")) {
                        jsonObject.remove("discount_medicine");
                    }
                    jsonObject.put("discount_medicine", binding.discountMedicineEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.discountDiagnosticEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("discount_diagnostic")) {
                        jsonObject.remove("discount_diagnostic");
                    }
                    jsonObject.put("discount_diagnostic", binding.discountDiagnosticEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.authorityEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                try {
                    if (jsonObject.has("acknowledge")) {
                        jsonObject.remove("acknowledge");
                    }
                    jsonObject.put("acknowledge", binding.authorityEditTxt.getText().toString().trim());
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.mapLinkEditTxtLayout.setEndIconDrawable(getResources().getDrawable(R.drawable.baseline_location_on_24_full_size));

        binding.mapLinkEditTxtLayout.setEndIconVisible(true);

        binding.mapLinkEditTxtLayout.setEndIconOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Common.showLoading(AddHospital.this);
                getLocation();
            }
        });

        binding.saveBtn.setOnClickListener(v ->{
            validateSave();
        });
    }

    private void createSpecializationDialog() {
        // Initialize alert dialog
        AlertDialog.Builder builder = new AlertDialog.Builder(AddHospital.this);

        // set title
        builder.setTitle("Select Language");

        // set dialog non cancelable
        builder.setCancelable(false);

        builder.setMultiChoiceItems(specializationList, selectedSpecialization, new DialogInterface.OnMultiChoiceClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i, boolean b) {
                // check condition
                if (b) {
                    // when checkbox selected
                    // Add position  in lang list
                    langList.add(i);
                    // Sort array list
                    Collections.sort(langList);
                } else {
                    // when checkbox unselected
                    // Remove position from langList
                    langList.remove(Integer.valueOf(i));
                }
            }
        });

        builder.setPositiveButton("OK", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                // Initialize string builder
                StringBuilder stringBuilder = new StringBuilder();
                // use for loop
                for (int j = 0; j < langList.size(); j++) {
                    // concat array value
                    stringBuilder.append(specializationList[langList.get(j)]);
                    // check condition
                    if (j != langList.size() - 1) {
                        // When j value  not equal
                        // to lang list size - 1
                        // add comma
                        stringBuilder.append(", ");
                    }
                }
                // set text on textView
                binding.drSpecializationEditTxt.setText(stringBuilder.toString());
            }
        });

        builder.setNegativeButton("Cancel", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                // dismiss dialog
                dialogInterface.dismiss();
            }
        });
        builder.setNeutralButton("Clear All", new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                // use for loop
                for (int j = 0; j < selectedSpecialization.length; j++) {
                    // remove all selection
                    selectedSpecialization[j] = false;
                    // clear language list
                    langList.clear();
                    // clear text view value
                    binding.drSpecializationEditTxt.setText("");
                }
            }
        });
        // show dialog
        builder.show();
    }

    public void getLocation() {
        GpsTracker gpsTracker = new GpsTracker(AddHospital.this);
        if (gpsTracker.canGetLocation()) {
            double latitude = gpsTracker.getLatitude();
            double longitude = gpsTracker.getLongitude();
            Log.d("TAG_Location", "Lat: " + latitude + " Long: " + longitude);
            binding.mapLinkEditTxt.setText("http://maps.google.com/maps?q=loc:" + latitude + "," + longitude);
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
                Toast.makeText(AddHospital.this, "Permission Denied!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void validateSave() {
        if (!binding.stateEditTxt.getText().toString().equals("")) {
            if (!binding.districtEditTxt.getText().toString().equals("")) {
                if (!binding.selectCategoryEditTxt.getText().toString().equals("")) {
                    if (!binding.entityNameEditTxt.getText().toString().trim().equals("")) {
                        if (!binding.regEditTxt.getText().toString().trim().equals("")) {
                            if (!binding.addressEditTxt.getText().toString().trim().equals("")) {
                                if (!binding.pincodeEditTxt.getText().toString().trim().equals("")) {
                                    if (!binding.cityEditTxt.getText().toString().trim().equals("")) {
                                        if (!binding.numberEditTxt.getText().toString().trim().equals("") || !binding.telNoEditTxt.getText().toString().trim().equals("")) {
                                            if (!binding.authorityEditTxt.getText().toString().trim().equals("")) {
                                                if (binding.drawLayout.isCanvasDrawn()) {
                                                    String one = binding.discountIpdEditTxt.getText().toString().trim();
                                                    String two = binding.discountOpdEditTxt.getText().toString().trim();
                                                    String three = binding.discountMedicineEditTxt.getText().toString().trim();
                                                    String four = binding.discountDiagnosticEditTxt.getText().toString().trim();
                                                    if (one.equals("") && two.equals("") && three.equals("") && four.equals("")) {
                                                        Toast.makeText(this, "Enter discount in at least one field", Toast.LENGTH_SHORT).show();
                                                    } else {
                                                        if (!one.equals("") && (Integer.parseInt(one) < 10 || Integer.parseInt(one) > 30)) {
                                                            Toast.makeText(this, "Discount should be between 10 and 30", Toast.LENGTH_SHORT).show();
                                                        } else if (!two.equals("") && (Integer.parseInt(two) < 10 || Integer.parseInt(two) > 30)) {
                                                            Toast.makeText(this, "Discount should be between 10 and 30", Toast.LENGTH_SHORT).show();
                                                        } else if (!three.equals("") && (Integer.parseInt(three) < 10 || Integer.parseInt(three) > 30)) {
                                                            Toast.makeText(this, "Discount should be between 10 and 30", Toast.LENGTH_SHORT).show();
                                                        } else if (!four.equals("") && (Integer.parseInt(four) < 10 || Integer.parseInt(four) > 30)) {
                                                            Toast.makeText(this, "Discount should be between 10 and 30", Toast.LENGTH_SHORT).show();
                                                        } else {
                                                            int year = Integer.parseInt(binding.establisedYearEditTxt.getText().toString());
                                                            Calendar calendar = Calendar.getInstance();
                                                            int currentYear = calendar.get(Calendar.YEAR);
                                                            if (year < currentYear) {
                                                                Common.showLoading(this);
                                                                startSaveProcess();
                                                            } else {
                                                                Toast.makeText(this, "Enter valid established in year", Toast.LENGTH_SHORT).show();
                                                            }
                                                        }
                                                    }
                                                } else {
                                                    Toast.makeText(this, "Add authority sign", Toast.LENGTH_SHORT).show();
                                                }
                                            } else {
                                                Toast.makeText(this, "Enter authority details", Toast.LENGTH_SHORT).show();
                                                binding.authorityEditTxt.requestFocus();
                                            }
                                        } else {
                                            Toast.makeText(this, "Enter mobile number or tel no.", Toast.LENGTH_SHORT).show();
                                            binding.numberEditTxt.requestFocus();
                                        }
                                    } else {
                                        Toast.makeText(this, "Enter city", Toast.LENGTH_SHORT).show();
                                        binding.cityEditTxt.requestFocus();
                                    }
                                } else {
                                    Toast.makeText(this, "Enter pincode", Toast.LENGTH_SHORT).show();
                                    binding.pincodeEditTxt.requestFocus();
                                }
                            } else {
                                Toast.makeText(this, "Enter address", Toast.LENGTH_SHORT).show();
                                binding.addressEditTxt.requestFocus();
                            }
                        } else {
                            Toast.makeText(this, "Enter reg#", Toast.LENGTH_SHORT).show();
                            binding.regEditTxt.requestFocus();
                        }
                    } else {
                        Toast.makeText(this, "Enter entity name", Toast.LENGTH_SHORT).show();
                        binding.entityNameEditTxt.requestFocus();
                    }
                } else {
                    Toast.makeText(this, "Select category", Toast.LENGTH_SHORT).show();
                    binding.selectCategoryEditTxt.requestFocus();
                }
            } else {
                Toast.makeText(this, "Select district", Toast.LENGTH_SHORT).show();
                binding.districtEditTxt.requestFocus();
            }
        } else {
            Toast.makeText(this, "Select state", Toast.LENGTH_SHORT).show();
            binding.stateEditTxt.requestFocus();
        }
    }

    private void startSaveProcess() {
        String templateName = String.valueOf(System.currentTimeMillis());
        String filePath = commonDocumentDirPath(getString(R.string.app_name), "My Images").toString() + "/" + templateName + ".png";
        ExecutorService executorService = Executors.newSingleThreadExecutor();
        executorService.execute(new Runnable() {
            @Override
            public void run() {
                Bitmap bitmap = viewToImage(binding.drawLayout);
                try {
                    FileOutputStream out = new FileOutputStream(filePath);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 90, out);
                    out.flush();
                    out.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        uploadSignatureImage(filePath);
                    }
                });
            }
        });
    }

    private void uploadSignatureImage(String image) {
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
                            Log.e("path", JS.getString("path"));
                            uploadedSignImageLink = JS.getString("path");
                            if (!imageUriList.isEmpty()) {
                                uploadedImageLinkList.clear();
                                uploadImages(imageUriList.get(currentUploadingImage));
                            } else {
                                saveHospitalDetails();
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

    private void saveHospitalDetails() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    int discountIpd = 0;
                    int discountOpd = 0;
                    int discountMedicine = 0;
                    int discountDiagnosis = 0;
                    String number = binding.numberEditTxt.getText().toString();
                    String telNo = binding.telNoEditTxt.getText().toString();
                    if (!binding.discountIpdEditTxt.getText().toString().equals("")) {
                        discountIpd = Integer.parseInt(binding.discountIpdEditTxt.getText().toString());
                    }
                    if (!binding.discountOpdEditTxt.getText().toString().equals("")) {
                        discountOpd = Integer.parseInt(binding.discountOpdEditTxt.getText().toString());
                    }
                    if (!binding.discountMedicineEditTxt.getText().toString().equals("")) {
                        discountMedicine = Integer.parseInt(binding.discountMedicineEditTxt.getText().toString());
                    }
                    if (!binding.discountDiagnosticEditTxt.getText().toString().equals("")) {
                        discountDiagnosis = Integer.parseInt(binding.discountDiagnosticEditTxt.getText().toString());
                    }

                    String email = binding.emailEditTxt.getText().toString();
                    String website = binding.websiteEditTxt.getText().toString();

                    postParam.put("state", binding.stateEditTxt.getText().toString());
                    postParam.put("district", binding.districtEditTxt.getText().toString());
                    postParam.put("category", binding.selectCategoryEditTxt.getText().toString());
                    postParam.put("entity_name", binding.entityNameEditTxt.getText().toString());
                    postParam.put("reg_no", binding.regEditTxt.getText().toString());
                    postParam.put("established_in", binding.establisedYearEditTxt.getText().toString());

                    JSONArray jsonArray = new JSONArray();
                    for (int i = 0; i < drNameList.size(); i++) {
                        JSONObject jsonObject1 = new JSONObject();
                        jsonObject1.put("name", drNameList.get(i));
                        jsonObject1.put("specialization", drSpecializationList.get(i));
                        jsonObject1.put("experience", drExperienceList.get(i));
                        jsonObject1.put("type", drStayOrVisitingList.get(i));
                        jsonArray.put(jsonObject1);
                    }
                    postParam.put("doctors", jsonArray);
                    postParam.put("basic_facilities", basicSelectedJsonArray);
                    postParam.put("advance_facilities", advanceSelectedJsonArray);

                    JSONArray jsonArray1 = new JSONArray();
                    if (binding.sundayCheckBox.isChecked()) {
                        jsonArray1.put("Sunday");
                    }
                    if (binding.mondayCheckBox.isChecked()) {
                        jsonArray1.put("Monday");
                    }
                    if (binding.tuesdayCheckBox.isChecked()) {
                        jsonArray1.put("Tuesday");
                    }
                    if (binding.wednesdayCheckBox.isChecked()) {
                        jsonArray1.put("Wednesday");
                    }
                    if (binding.thursdayCheckBox.isChecked()) {
                        jsonArray1.put("Thursday");
                    }
                    if (binding.fridayCheckBox.isChecked()) {
                        jsonArray1.put("Friday");
                    }
                    if (binding.saturdayCheckBox.isChecked()) {
                        jsonArray1.put("Saturday");
                    }
                    postParam.put("timings", jsonArray1);

                    postParam.put("address", binding.addressEditTxt.getText().toString());
                    postParam.put("pincode", binding.pincodeEditTxt.getText().toString());
                    postParam.put("city", binding.cityEditTxt.getText().toString());
                    postParam.put("tel_no", telNo);
                    postParam.put("mobile_no", number);
                    postParam.put("email", email);
                    postParam.put("website", website);
                    postParam.put("hospital_rates", hospitalRateSelectedJsonArray);
                    postParam.put("discount_ipd", discountIpd);
                    postParam.put("discount_opd", discountOpd);
                    postParam.put("discount_medicine", discountMedicine);
                    postParam.put("discount_diagnostic", discountDiagnosis);
                    postParam.put("acknowledge", binding.authorityEditTxt.getText().toString());
                    postParam.put("auth_sign", uploadedSignImageLink);
                    postParam.put("date_of_agreement", binding.dateOfAgreementEditTxt.getText().toString());

                    JSONArray jsonArray2 = new JSONArray();
                    for (int i =0; i < uploadedImageLinkList.size(); i++) {
                        jsonArray2.put(uploadedImageLinkList.get(i));
                    }

                    postParam.put("images", jsonArray2);
                    postParam.put("start_time", binding.startTimeTxtView.getText().toString());
                    postParam.put("close_time", binding.endTimeTxtView.getText().toString());
                    postParam.put("map_link", binding.mapLinkEditTxt.getText().toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getHospitalData + "?token=" + UserDetails.getUserToken())
                        .post(body)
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
                                    try {
                                        Toast.makeText(AddHospital.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Common.closeLoading();
                                        Toast.makeText(AddHospital.this, "Hospital added successfully", Toast.LENGTH_SHORT).show();
                                        Paper.book().delete("HospitalAdd");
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
                                Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void uploadImages(String image) {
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
                            uploadedImageLinkList.add(JS.getString("path"));
                            currentUploadingImage++;
                            if (currentUploadingImage < imageUriList.size()) {
                                uploadImages(imageUriList.get(currentUploadingImage));
                            } else {
                                saveHospitalDetails();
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

    public static File commonDocumentDirPath(String FolderName, String subFolderName) {
        File dir = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + "/" + FolderName, subFolderName);
        } else {
            dir = new File(Environment.getExternalStorageDirectory() + "/" + FolderName, subFolderName);
        }

        // Make sure the path directory exists.
        if (!dir.exists()) {
            // Make it, if it doesn't exit
            boolean success = dir.mkdirs();
            if (!success) {
                dir = null;
            }
        }
        return dir;
    }

    private Bitmap viewToImage(View view) {
        Bitmap returnedBitmap = Bitmap.createBitmap(view.getWidth(), view.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(returnedBitmap);
        Drawable bgDrawable = view.getBackground();
        if (bgDrawable != null)
            bgDrawable.draw(canvas);
        else
            canvas.drawColor(Color.WHITE);
        view.draw(canvas);

        return returnedBitmap;
    }

    private void loadLastForm() {
        try {
            if (jsonObject.has("category")) {
                binding.selectCategoryEditTxt.setText(jsonObject.getString("category"));
            }
            if (jsonObject.has("entity_name")) {
                binding.entityNameEditTxt.setText(jsonObject.getString("entity_name"));
            }
            if (jsonObject.has("reg_no")) {
                binding.regEditTxt.setText(jsonObject.getString("reg_no"));
            }
            if (jsonObject.has("established_in")) {
                binding.establisedYearEditTxt.setText(jsonObject.getString("established_in"));
            }
            if (jsonObject.has("doctors")) {
                JSONArray jsonArray = jsonObject.getJSONArray("doctors");
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject1 = jsonArray.getJSONObject(i);
                    drNameList.add(jsonObject1.getString("name"));
                    drSpecializationList.add(jsonObject1.getString("specialization"));
                    drExperienceList.add(jsonObject1.getString("experience"));
                    drStayOrVisitingList.add(jsonObject1.getString("type"));

                    LinearLayoutManager layoutManager = new LinearLayoutManager(AddHospital.this, LinearLayoutManager.VERTICAL, false);
                    doctorsListAdapter = new DoctorsListAdapter(AddHospital.this, drNameList, drSpecializationList, drExperienceList, drStayOrVisitingList, new DoctorsListAdapter.ItemClickListener() {
                        @Override
                        public void onItemClick(int position, View v) {
                            drNameList.remove(position);
                            drSpecializationList.remove(position);
                            drExperienceList.remove(position);
                            drStayOrVisitingList.remove(position);
                            if (!drNameList.isEmpty()) {
                                JSONArray jsonArray = new JSONArray();
                                for (int i = 0; i < drNameList.size(); i++) {
                                    try {
                                        JSONObject jsonObject1 = new JSONObject();
                                        jsonObject1.put("name", drNameList.get(i));
                                        jsonObject1.put("specialization", drSpecializationList.get(i));
                                        jsonObject1.put("experience", drExperienceList.get(i));
                                        jsonObject1.put("type", drStayOrVisitingList.get(i));
                                        jsonArray.put(jsonObject1);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                                try {
                                    if (jsonObject.has("doctors")) {
                                        jsonObject.remove("doctors");
                                    }
                                    jsonObject.put("doctors", jsonArray);
                                    Paper.book().write("HospitalAdd", jsonObject);
                                } catch (JSONException e) {
                                    e.printStackTrace();
                                }
                            } else {
                                if (jsonObject.has("doctors")) {
                                    jsonObject.remove("doctors");
                                }
                                Paper.book().write("HospitalAdd", jsonObject);
                            }
                            doctorsListAdapter.notifyDataSetChanged();
                        }
                    });
                    binding.doctorRecyclerView.setLayoutManager(layoutManager);
                    binding.doctorRecyclerView.setAdapter(doctorsListAdapter);
                }
            }

            if (jsonObject.has("timings")) {
                JSONArray array = jsonObject.getJSONArray("timings");
                for (int i = 0; i < array.length(); i++) {
                    switch (array.getString(i)) {
                        case "Monday":
                            binding.mondayCheckBox.setChecked(true);
                            break;
                        case "Tuesday":
                            binding.tuesdayCheckBox.setChecked(true);
                            break;
                        case "Wednesday":
                            binding.wednesdayCheckBox.setChecked(true);
                            break;
                        case "Thursday":
                            binding.thursdayCheckBox.setChecked(true);
                            break;
                        case "Friday":
                            binding.fridayCheckBox.setChecked(true);
                            break;
                        case "Saturday":
                            binding.saturdayCheckBox.setChecked(true);
                            break;
                        case "Sunday":
                            binding.sundayCheckBox.setChecked(true);
                            break;
                    }
                }
            }

            if (jsonObject.has("start_time")) {
                binding.startTimeTxtView.setText(jsonObject.getString("start_time"));
            }
            if (jsonObject.has("close_time")) {
                binding.endTimeTxtView.setText(jsonObject.getString("close_time"));
            }
            if (jsonObject.has("address")) {
                binding.addressEditTxt.setText(jsonObject.getString("address"));
            }
            if (jsonObject.has("pincode")) {
                binding.pincodeEditTxt.setText(jsonObject.getString("pincode"));
            }
            if (jsonObject.has("city")) {
                binding.cityEditTxt.setText(jsonObject.getString("city"));
            }
            if (jsonObject.has("tel_no")) {
                binding.telNoEditTxt.setText(jsonObject.getString("tel_no"));
            }
            if (jsonObject.has("mobile_no")) {
                binding.numberEditTxt.setText(jsonObject.getString("mobile_no"));
            }
            if (jsonObject.has("email")) {
                binding.emailEditTxt.setText(jsonObject.getString("email"));
            }
            if (jsonObject.has("website")) {
                binding.websiteEditTxt.setText(jsonObject.getString("website"));
            }
            if (jsonObject.has("discount_ipd")) {
                binding.discountIpdEditTxt.setText(jsonObject.getString("discount_ipd"));
            }
            if (jsonObject.has("discount_opd")) {
                binding.discountOpdEditTxt.setText(jsonObject.getString("discount_opd"));
            }
            if (jsonObject.has("discount_medicine")) {
                binding.discountMedicineEditTxt.setText(jsonObject.getString("discount_medicine"));
            }
            if (jsonObject.has("discount_diagnostic")) {
                binding.discountDiagnosticEditTxt.setText(jsonObject.getString("discount_diagnostic"));
            }
            if (jsonObject.has("acknowledge")) {
                binding.authorityEditTxt.setText(jsonObject.getString("acknowledge"));
            }
            if (jsonObject.has("images")) {
                JSONArray jsonArray = jsonObject.getJSONArray("images");
                for (int i = 0; i < jsonArray.length(); i++) {
                    imageUriList.add(jsonArray.getString(i));
                }
                if (!imageUriList.isEmpty()) {
                    LinearLayoutManager linearLayoutManager = new LinearLayoutManager(AddHospital.this, LinearLayoutManager.HORIZONTAL, false);
                    imagesListAdapter = new ImagesListAdapter(AddHospital.this, imageUriList, new ImagesListAdapter.ItemClickListener() {
                        @Override
                        public void onItemClick(int position, View v) {
                            switch (v.getId()) {
                                case R.id.removeImageBtn:
                                    imageUriList.remove(position);
                                    if (!imageUriList.isEmpty()) {
                                        JSONArray jsonArray = new JSONArray();
                                        for (int i = 0; i < imageUriList.size(); i++) {
                                            jsonArray.put(imageUriList.get(i));
                                        }
                                        try {
                                            if (jsonObject.has("images")) {
                                                jsonObject.remove("images");
                                            }
                                            jsonObject.put("images", jsonArray);
                                            Paper.book().write("HospitalAdd", jsonObject);
                                        } catch (JSONException e) {
                                            e.printStackTrace();
                                        }
                                    } else {
                                        if (jsonObject.has("images")) {
                                            jsonObject.remove("images");
                                        }
                                        Paper.book().write("HospitalAdd", jsonObject);
                                    }
                                    imagesListAdapter.notifyItemChanged(position);
                                    break;
                            }
                        }
                    });

                    binding.imagesListView.setLayoutManager(linearLayoutManager);
                    binding.imagesListView.setAdapter(imagesListAdapter);
                    binding.imagesListView.setItemAnimator(null);
                    binding.photosLayout.setVisibility(View.VISIBLE);
                    binding.uploadPickOpenTxtView.setText("- Upload Pics");
                    wasUriListEmpty = false;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void timingsLocalSave() {
        JSONArray jsonArray = new JSONArray();
        if (binding.mondayCheckBox.isChecked()) {
            jsonArray.put("Monday");
        }
        if (binding.tuesdayCheckBox.isChecked()) {
            jsonArray.put("Tuesday");
        }
        if (binding.wednesdayCheckBox.isChecked()) {
            jsonArray.put("Wednesday");
        }
        if (binding.thursdayCheckBox.isChecked()) {
            jsonArray.put("Thursday");
        }
        if (binding.fridayCheckBox.isChecked()) {
            jsonArray.put("Friday");
        }
        if (binding.saturdayCheckBox.isChecked()) {
            jsonArray.put("Saturday");
        }
        if (binding.sundayCheckBox.isChecked()) {
            jsonArray.put("Sunday");
        }

        if (jsonArray.length() == 0) {
            if (jsonObject.has("timings")) {
                jsonObject.remove("timings");
            }
            Paper.book().write("HospitalAdd", jsonObject);
        } else {
            try {
                if (jsonObject.has("timings")) {
                    jsonObject.remove("timings");
                }
                jsonObject.put("timings", jsonArray);
                Paper.book().write("HospitalAdd", jsonObject);
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IMAGE_PICK_CODE && resultCode == RESULT_OK) {
            if (imageUriList.isEmpty()) {
                wasUriListEmpty = true;
                pickiT.getPath(data.getData(), Build.VERSION.SDK_INT);
            } else {
                wasUriListEmpty = false;
                pickiT.getPath(data.getData(), Build.VERSION.SDK_INT);
            }
        }
    }

    private void addDrInList() {
        if (drNameList.isEmpty()) {
            drNameList.add(binding.drNameEditTxt.getText().toString().trim());
            drSpecializationList.add(binding.drSpecializationEditTxt.getText().toString().trim());
            drExperienceList.add(binding.drExperienceEditTxt.getText().toString().trim());
            drStayOrVisitingList.add(binding.radioBtnDrStay.isChecked() ? binding.radioBtnDrStay.getText().toString() : binding.radioBtnDrVisiting.getText().toString());

            LinearLayoutManager layoutManager = new LinearLayoutManager(AddHospital.this, LinearLayoutManager.VERTICAL, false);
            doctorsListAdapter = new DoctorsListAdapter(AddHospital.this, drNameList, drSpecializationList, drExperienceList, drStayOrVisitingList, new DoctorsListAdapter.ItemClickListener() {
                @Override
                public void onItemClick(int position, View v) {
                    drNameList.remove(position);
                    drSpecializationList.remove(position);
                    drExperienceList.remove(position);
                    drStayOrVisitingList.remove(position);
                    if (!drNameList.isEmpty()) {
                        JSONArray jsonArray = new JSONArray();
                        for (int i = 0; i < drNameList.size(); i++) {
                            try {
                                JSONObject jsonObject1 = new JSONObject();
                                jsonObject1.put("name", drNameList.get(i));
                                jsonObject1.put("specialization", drSpecializationList.get(i));
                                jsonObject1.put("experience", drExperienceList.get(i));
                                jsonObject1.put("type", drStayOrVisitingList.get(i));
                                jsonArray.put(jsonObject1);
                            } catch (JSONException e) {
                                e.printStackTrace();
                            }
                        }
                        try {
                            if (jsonObject.has("doctors")) {
                                jsonObject.remove("doctors");
                            }
                            jsonObject.put("doctors", jsonArray);
                            Paper.book().write("HospitalAdd", jsonObject);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    } else {
                        if (jsonObject.has("doctors")) {
                            jsonObject.remove("doctors");
                        }
                        Paper.book().write("HospitalAdd", jsonObject);
                    }
                    doctorsListAdapter.notifyDataSetChanged();
                }
            });
            binding.doctorRecyclerView.setLayoutManager(layoutManager);
            binding.doctorRecyclerView.setAdapter(doctorsListAdapter);
        } else {
            drNameList.add(binding.drNameEditTxt.getText().toString().trim());
            drSpecializationList.add(binding.drSpecializationEditTxt.getText().toString().trim());
            drExperienceList.add(binding.drExperienceEditTxt.getText().toString().trim());
            drStayOrVisitingList.add(binding.radioBtnDrStay.isChecked() ? binding.radioBtnDrStay.getText().toString() : binding.radioBtnDrVisiting.getText().toString());

            Collections.reverse(drNameList);
            Collections.reverse(drSpecializationList);
            Collections.reverse(drExperienceList);
            Collections.reverse(drStayOrVisitingList);

            if (doctorsListAdapter != null) {
                doctorsListAdapter.notifyDataSetChanged();
            }
        }
        for (int j = 0; j < selectedSpecialization.length; j++) {
            // remove all selection
            selectedSpecialization[j] = false;
            // clear language list
            langList.clear();
        }
        binding.drNameEditTxt.setText("");
        binding.drSpecializationEditTxt.setText("");
        binding.drExperienceEditTxt.setText("");

        if (!drNameList.isEmpty()) {
            JSONArray jsonArray = new JSONArray();
            for (int i = 0; i < drNameList.size(); i++) {
                try {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put("name", drNameList.get(i));
                    jsonObject1.put("specialization", drSpecializationList.get(i));
                    jsonObject1.put("experience", drExperienceList.get(i));
                    jsonObject1.put("type", drStayOrVisitingList.get(i));
                    jsonArray.put(jsonObject1);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
            try {
                if (jsonObject.has("doctors")) {
                    jsonObject.remove("doctors");
                }
                jsonObject.put("doctors", jsonArray);
                Paper.book().write("HospitalAdd", jsonObject);
            } catch (JSONException e) {
                e.printStackTrace();
            }
        } else {
            if (jsonObject.has("doctors")) {
                jsonObject.remove("doctors");
            }
            Paper.book().write("HospitalAdd", jsonObject);
        }
    }

    private void timePickerOpen(TextView textView, String hour, String minutes, String which) {
        MaterialTimePicker picker = new MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_12H)
                .setHour(Integer.parseInt(hour))
                .setMinute(Integer.parseInt(minutes))
                .setTitleText("Select Timing")
                .build();

        picker.addOnPositiveButtonClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Time time = new Time(picker.getHour(), picker.getMinute(), 0);
                SimpleDateFormat simpleDateFormat = new SimpleDateFormat("hh:mm aa");
                textView.setText(simpleDateFormat.format(time));
                if (which.equals("start_time")) {
                    try {
                        if (jsonObject.has("start_time")) {
                            jsonObject.remove("start_time");
                        }
                        jsonObject.put("start_time", textView.getText().toString());
                        Paper.book().write("HospitalAdd", jsonObject);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                    try {
                        if (jsonObject.has("close_time")) {
                            jsonObject.remove("close_time");
                        }
                        jsonObject.put("close_time", textView.getText().toString());
                        Paper.book().write("HospitalAdd", jsonObject);
                    } catch (JSONException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        });

        picker.show(getSupportFragmentManager(), "tag");
    }

    private void settingsDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(AddHospital.this));
//                } catch (JSONException e) {
//                    e.printStackTrace();
//                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getSettingsData)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    Common.closeLoading();
                    if (responseCode == 200) {
                        JSONObject dataObject = new JSONObject(response1.body().string());
                        JSONArray categoryArray = dataObject.getJSONObject("data").getJSONArray("hospital_category");
                        JSONArray specializationArray = dataObject.getJSONObject("data").getJSONArray("doctor_specialization");
                        JSONArray basicArray = dataObject.getJSONObject("data").getJSONArray("basic_facilities");
                        JSONArray advanceArray = dataObject.getJSONObject("data").getJSONArray("advance_facilities");
                        JSONArray hospitalRateArray = dataObject.getJSONObject("data").getJSONArray("hospital_rates");
                        if (dataObject.getString("status").equals("failed")) {
                            AddHospital.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (dataObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    for (int i = 0; i < categoryArray.length(); i++) {
                                        try {
                                            categoryNameList.add(categoryArray.getString(i));
                                        } catch (JSONException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }

                                    categoryListAdapter = new ArrayAdapter<>(AddHospital.this, android.R.layout.simple_list_item_1, categoryNameList);
                                    String[] itemsList = categoryNameList.toArray(new String[0]);
                                    binding.selectCategoryEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.selectCategoryEditTxt.setSimpleItems(itemsList);
//
                                    for (int i = 0; i < specializationArray.length(); i++) {
                                        try {
                                            specializationNameList.add(specializationArray.getString(i));
                                        } catch (JSONException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }

                                    specializationList = specializationNameList.toArray(new String[0]);

                                    selectedSpecialization = new boolean[specializationList.length];

//                                    specializationListAdapter = new ArrayAdapter<>(AddHospital.this, android.R.layout.simple_list_item_1, specializationNameList);
//                                    binding.drSpecializationEditTxt.setAdapter(specializationListAdapter);

                                    for (int i = 0; i < basicArray.length(); i++) {
                                        try {
                                            basicFacList.add(basicArray.getString(i));
                                            if (jsonObject.has("basic_facilities")) {
                                                JSONArray array = jsonObject.getJSONArray("basic_facilities");
                                                basicSelectedJsonArray = array;
                                                if (array.toString().contains(basicArray.getString(i))) {
                                                    binding.basicFecilityLayout.addView(getBasicCheckBoxView(basicArray.getString(i), i, true));
                                                } else {
                                                    binding.basicFecilityLayout.addView(getBasicCheckBoxView(basicArray.getString(i), i, false));
                                                }
                                            } else {
                                                binding.basicFecilityLayout.addView(getBasicCheckBoxView(basicArray.getString(i), i, false));
                                            }
                                        } catch (JSONException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }

                                    for (int i = 0; i < advanceArray.length(); i++) {
                                        try {
                                            advanceFacList.add(advanceArray.getString(i));
                                            if (jsonObject.has("advance_facilities")) {
                                                JSONArray array = jsonObject.getJSONArray("advance_facilities");
                                                advanceSelectedJsonArray = array;
                                                if (array.toString().contains(advanceArray.getString(i))) {
                                                    binding.advanceFecilityLayout.addView(getAdvanceCheckBoxView(advanceArray.getString(i), i, true));
                                                } else {
                                                    binding.advanceFecilityLayout.addView(getAdvanceCheckBoxView(advanceArray.getString(i), i, false));
                                                }
                                            } else {
                                                binding.advanceFecilityLayout.addView(getAdvanceCheckBoxView(advanceArray.getString(i), i, false));
                                            }
                                        } catch (JSONException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }

                                    for (int i = 0; i < hospitalRateArray.length(); i++) {
                                        boolean isChecked = false;
                                        String price = "";
                                        try {
                                            hospitalRateItemsList.add(hospitalRateArray.getString(i));
                                            if (jsonObject.has("hospital_rates")) {
                                                JSONArray array = jsonObject.getJSONArray("hospital_rates");
                                                hospitalRateSelectedJsonArray = array;
                                                for (int pos = 0; pos < array.length(); pos++) {
                                                    JSONObject object = array.getJSONObject(pos);
                                                    if (object.names().getString(0).equals(hospitalRateArray.getString(i))) {
                                                        isChecked = true;
                                                        price = object.getString(hospitalRateArray.getString(i));
                                                        break;
                                                    }
                                                }

                                                binding.hospitalRateLayout.addView(getHospitalRateCheckBoxView(hospitalRateArray.getString(i), price, i, isChecked));
                                            } else {
                                                binding.hospitalRateLayout.addView(getHospitalRateCheckBoxView(hospitalRateArray.getString(i), "", i, false));
                                            }
                                        } catch (JSONException e) {
                                            throw new RuntimeException(e);
                                        }
                                    }

                                    mainLayoutVisible();
                                }
                            });
                        }
                    } else {
                        AddHospital.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private View getBasicCheckBoxView(String name, int position, Boolean isChecked) {
        View view = LayoutInflater.from(AddHospital.this).inflate(R.layout.list_check_box_item, null);
        MaterialCheckBox checkBox = view.findViewById(R.id.checkBox);
        checkBox.setText(name);
        checkBox.setChecked(isChecked);

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    for (int i = 0; i < basicSelectedJsonArray.length(); i++) {
                        try {
                            if (basicSelectedJsonArray.getString(i).equals(checkBox.getText().toString())) {
                                basicSelectedJsonArray.remove(i);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    basicSelectedJsonArray.put(checkBox.getText().toString());
                } else {
                    for (int i = 0; i < basicSelectedJsonArray.length(); i++) {
                        try {
                            if (basicSelectedJsonArray.getString(i).equals(checkBox.getText().toString())) {
                                basicSelectedJsonArray.remove(i);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                try {
                    if (jsonObject.has("basic_facilities")) {
                        jsonObject.remove("basic_facilities");
                    }
                    jsonObject.put("basic_facilities", basicSelectedJsonArray);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        return view;
    }

    private View getAdvanceCheckBoxView(String name, int position, Boolean isChecked) {
        View view = LayoutInflater.from(AddHospital.this).inflate(R.layout.list_check_box_item, null);
        MaterialCheckBox checkBox = view.findViewById(R.id.checkBox);
        checkBox.setText(name);
        checkBox.setChecked(isChecked);

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    for (int i = 0; i < advanceSelectedJsonArray.length(); i++) {
                        try {
                            if (advanceSelectedJsonArray.getString(i).equals(checkBox.getText().toString())) {
                                advanceSelectedJsonArray.remove(i);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                    advanceSelectedJsonArray.put(checkBox.getText().toString());
                } else {
                    for (int i = 0; i < advanceSelectedJsonArray.length(); i++) {
                        try {
                            if (advanceSelectedJsonArray.getString(i).equals(checkBox.getText().toString())) {
                                advanceSelectedJsonArray.remove(i);
                            }
                        } catch (JSONException e) {
                            throw new RuntimeException(e);
                        }
                    }
                }
                try {
                    if (jsonObject.has("advance_facilities")) {
                        jsonObject.remove("advance_facilities");
                    }
                    jsonObject.put("advance_facilities", advanceSelectedJsonArray);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }
        });

        return view;
    }

    private View getHospitalRateCheckBoxView(String name, String price, int position, Boolean isChecked) {
        View view = LayoutInflater.from(AddHospital.this).inflate(R.layout.list_check_box_edit_text_item, null);
        MaterialCheckBox checkBox = view.findViewById(R.id.checkBox);
        TextInputEditText editTxt = view.findViewById(R.id.editTxt);
        TextInputLayout editTxtLayout = view.findViewById(R.id.editTxtLayout);

        checkBox.setText(name);
        checkBox.setChecked(isChecked);
        if (isChecked) {
            editTxtLayout.setVisibility(View.VISIBLE);
        } else {
            editTxtLayout.setVisibility(View.GONE);
        }
        editTxt.setText(price);

        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    editTxtLayout.setVisibility(View.VISIBLE);
                } else {
                    editTxtLayout.setVisibility(View.GONE);
                    editTxt.setText("");
                    if (hospitalRateSelectedJsonArray.toString().contains(hospitalRateItemsList.get(position))) {
                        hospitalRateSelectedJsonArray.remove(hospitalRateItemsList.indexOf(hospitalRateItemsList.get(position)));
                        try {
                            if (jsonObject.has("hospital_rates")) {
                                jsonObject.remove("hospital_rates");
                            }
                            jsonObject.put("hospital_rates", hospitalRateSelectedJsonArray);
                            Paper.book().write("HospitalAdd", jsonObject);
                        } catch (JSONException e) {
                            e.printStackTrace();
                        }
                    }
                }
            }
        });


        editTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (hospitalRateSelectedJsonArray.toString().contains(hospitalRateItemsList.get(position))) {
                    hospitalRateSelectedJsonArray.remove(hospitalRateItemsList.indexOf(hospitalRateItemsList.get(position)));
                }
                try {
                    JSONObject jsonObject1 = new JSONObject();
                    jsonObject1.put(hospitalRateItemsList.get(position), editTxt.getText().toString());
                    hospitalRateSelectedJsonArray.put(jsonObject1);
                } catch (JSONException e) {
                    throw new RuntimeException(e);
                }
                try {
                    if (jsonObject.has("hospital_rates")) {
                        jsonObject.remove("hospital_rates");
                    }
                    jsonObject.put("hospital_rates", hospitalRateSelectedJsonArray);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        return view;
    }

    private void stateDataGet() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
//                try {
//                    postParam.put("status", "INCOMPLETE");
//                    postParam.put("token", UserDetails.getUserToken(AddHospital.this));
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
                            AddHospital.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
                            AddHospital.this.runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    stateListAdapter = new ArrayAdapter<>(AddHospital.this, android.R.layout.simple_list_item_1, stateNameList);
                                    String[] stateList = stateNameList.toArray(new String[0]);
                                    binding.stateEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.stateEditTxt.setSimpleItems(stateList);

                                    if (!state.equals("")) {
                                        isStateSelected = true;
                                        binding.stateEditTxt.setText(state, false);
                                        districtDataGet(stateIdList.get(stateNameList.indexOf(state)));
                                    }
                                    settingsDataGet();
                                }
                            });
                        }
                    } else {
                        AddHospital.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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
//                    postParam.put("token", UserDetails.getUserToken(AddHospital.this));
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
                    Common.closeLoading();
                    int responseCode = response1.networkResponse().code();
                    if (responseCode == 200) {
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        JSONArray jsonArray = jsonObject.getJSONArray("data");
                        if (jsonObject.getString("status").equals("failed")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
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

                            Collections.sort(districtNameList, new Comparator<String>() {
                                @Override
                                public int compare(String s1, String s2) {
                                    return s1.compareToIgnoreCase(s2);
                                }
                            });

                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    binding.districtEditTxtLayout.setEnabled(true);
                                    districtListAdapter = new ArrayAdapter<>(AddHospital.this, android.R.layout.simple_list_item_1, districtNameList);
                                    String[] itemsList = districtNameList.toArray(new String[0]);
                                    binding.districtEditTxt.setDropDownBackgroundResource(R.color.dropDownNormalColor);
                                    binding.districtEditTxt.setSimpleItems(itemsList);

                                    if (districtIdList.isEmpty()) {
                                        binding.districtEditTxt.setText("No Data Found");
                                        binding.districtEditTxtLayout.setEnabled(false);
                                    }
                                    if (districtIdList.isEmpty()) {
                                        binding.districtEditTxt.setText("No Data Found");
                                        binding.districtEditTxtLayout.setEnabled(false);
                                    }
                                    if (!district.equals("")) {
                                        isDistrictSelected = true;
                                        binding.districtEditTxtLayout.setEnabled(true);
                                        binding.districtEditTxt.setText(district, false);
                                    }
                                    district = "";
                                    state = "";
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(AddHospital.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void loadingVisible() {
        binding.mainLayout.setVisibility(View.GONE);
        binding.progressBar.setVisibility(View.VISIBLE);
    }

    private void mainLayoutVisible() {
        binding.mainLayout.setVisibility(View.VISIBLE);
        binding.progressBar.setVisibility(View.GONE);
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
            if (wasUriListEmpty) {
                imageUriList.add(path);

                LinearLayoutManager linearLayoutManager = new LinearLayoutManager(AddHospital.this, LinearLayoutManager.HORIZONTAL, false);
                imagesListAdapter = new ImagesListAdapter(AddHospital.this, imageUriList, new ImagesListAdapter.ItemClickListener() {
                    @Override
                    public void onItemClick(int position, View v) {
                        switch (v.getId()) {
                            case R.id.removeImageBtn:
                                imageUriList.remove(position);
                                if (!imageUriList.isEmpty()) {
                                    JSONArray jsonArray = new JSONArray();
                                    for (int i = 0; i < imageUriList.size(); i++) {
                                        jsonArray.put(imageUriList.get(i));
                                    }
                                    try {
                                        if (jsonObject.has("images")) {
                                            jsonObject.remove("images");
                                        }
                                        jsonObject.put("images", jsonArray);
                                        Paper.book().write("HospitalAdd", jsonObject);
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                } else {
                                    if (jsonObject.has("images")) {
                                        jsonObject.remove("images");
                                    }
                                    Paper.book().write("HospitalAdd", jsonObject);
                                }
                                imagesListAdapter.notifyItemChanged(position);
                                break;
                        }
                    }
                });

                binding.imagesListView.setLayoutManager(linearLayoutManager);
                binding.imagesListView.setAdapter(imagesListAdapter);
                binding.imagesListView.setItemAnimator(null);
            } else {
                imageUriList.add(path);
                Collections.reverse(imageUriList);
                if (imagesListAdapter != null) {
                    imagesListAdapter.notifyDataSetChanged();
                }
            }
            if (!imageUriList.isEmpty()) {
                JSONArray jsonArray = new JSONArray();
                for (int i = 0; i < imageUriList.size(); i++) {
                    jsonArray.put(imageUriList.get(i));
                }
                try {
                    if (jsonObject.has("images")) {
                        jsonObject.remove("images");
                    }
                    jsonObject.put("images", jsonArray);
                    Paper.book().write("HospitalAdd", jsonObject);
                } catch (JSONException e) {
                    e.printStackTrace();
                }
            } else {
                if (jsonObject.has("images")) {
                    jsonObject.remove("images");
                }
                Paper.book().write("HospitalAdd", jsonObject);
            }
        } else {
            Toast.makeText(this, "Error, try again", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void PickiTonMultipleCompleteListener(ArrayList<String> paths, boolean wasSuccessful, String Reason) {

    }
}