package com.aarogyam7r.test.activities;

import android.accounts.Account;
import android.accounts.AccountManager;
import android.annotation.TargetApi;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.method.LinkMovementMethod;
import android.util.Patterns;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.CompoundButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.databinding.ActivityRegisterBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.GpsTracker;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.ApiUtils;
import com.auth0.android.jwt.JWT;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.regex.Pattern;

import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Register extends BaseActivity {

    private static final int REQUEST_CODE_CHOOSE_ACCOUNT = 1;
    int REQUEST_LOCATION_PERMISSION = 3998434;
    String stringLongitude = "", stringLatitude = "";
    private ActivityRegisterBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        binding.checkBox.setMovementMethod(LinkMovementMethod.getInstance());
        disableAutoFill();
        try {
            if (ContextCompat.checkSelfPermission(getApplicationContext(), android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{android.Manifest.permission.ACCESS_FINE_LOCATION}, REQUEST_LOCATION_PERMISSION);
            } else {
                getLocation();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        InputFilter filter = new InputFilter() {
            public CharSequence filter(CharSequence source, int start, int end,
                                       Spanned dest, int dstart, int dend) {
                for (int i = start; i < end; i++) {
                    if (Character.isWhitespace(source.charAt(i))) {
                        return "";
                    }
                }
                return null;
            }

        };
        binding.passwordEditTxt.setFilters(new InputFilter[]{filter});
        binding.confirmPasswordEditTxt.setFilters(new InputFilter[]{filter});

        binding.whatsappNumberTxtLayout.setEnabled(false);

        binding.whatsappSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    binding.whatsappNumberEditTxt.setText("");
                    binding.whatsappNumberTxtLayout.setEnabled(true);
                    binding.whatsappNumberEditTxt.requestFocus();
                    Common.showKeyboard(Register.this, binding.whatsappNumberEditTxt);
                } else {
                    binding.whatsappNumberEditTxt.setText(binding.numberEditTxt.getText().toString());
                    binding.whatsappNumberTxtLayout.setEnabled(false);
                }
                validateRegisterForm();
            }
        });

        binding.teamLeaderNameLayout.setVisibility(View.GONE);

        binding.backBtn.setOnClickListener(v -> {
            finish();
        });

        binding.fullNameEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String fullName = binding.fullNameEditTxt.getText().toString().trim();
                if (fullName.contains(" ") && fullName.split(" ").length > 1) {
                    binding.fullNameEditTxt.setError(null);
                } else {
                    binding.fullNameEditTxt.setError("Enter full name");
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {
                String userInput = editable.toString();
                String capitalizedText = capitalizeWords(userInput);
                if (!capitalizedText.equals(userInput)) {
                    binding.fullNameEditTxt.removeTextChangedListener(this); // Remove the listener to avoid an infinite loop
                    binding.fullNameEditTxt.setText(capitalizedText);
                    binding.fullNameEditTxt.setSelection(capitalizedText.length()); // Maintain cursor position at the end
                    binding.fullNameEditTxt.addTextChangedListener(this); // Add the listener back
                }
            }
        });

        binding.numberEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.numberEditTxt.getText().length() == 10) {
                    char firstDigit = binding.numberEditTxt.getText().toString().charAt(0);
                    if (firstDigit == '6' || firstDigit == '7' || firstDigit == '8' || firstDigit == '9') {
                        binding.numberEditTxt.setError(null);
                    } else {
                        binding.numberEditTxt.setError("Mobile no. should start with 6,7,8,9");
                    }
                } else {
                    binding.numberEditTxt.setError("Enter 10-Digit mobile number to continue");
                }

                if (!binding.whatsappSwitch.isChecked()) {
                    binding.whatsappNumberEditTxt.setText(binding.numberEditTxt.getText().toString());
                }
                if (binding.numberEditTxt.getText().length() == 10) {
                    if (binding.whatsappNumberEditTxt.getText().length() < 10) {
                        binding.numberEditTxt.clearFocus();
                        binding.whatsappNumberEditTxt.requestFocus();
                    } else if (binding.emailEditTxt.getText().toString().equals("")) {
                        binding.numberEditTxt.clearFocus();
                        Common.hideKeyboardFrom(Register.this, binding.numberEditTxt);
                        binding.emailEditTxt.requestFocus();
                    } else if (binding.passwordEditTxt.getText().toString().equals("")) {
                        binding.numberEditTxt.clearFocus();
                        binding.passwordEditTxt.requestFocus();
                    } else if (binding.confirmPasswordEditTxt.getText().toString().equals("")) {
                        binding.numberEditTxt.clearFocus();
                        binding.confirmPasswordEditTxt.requestFocus();
                    } else if (binding.teamLeaderIdEditTxt.getText().length() < 7) {
                        binding.numberEditTxt.clearFocus();
                        binding.teamLeaderIdEditTxt.requestFocus();
                    }
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.teamLeaderIdEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                binding.teamLeaderIdVerifyBtn.setIcon(null);
                if (binding.teamLeaderIdEditTxt.getText().length() < 7) {
                    binding.teamLeaderNameLayout.setVisibility(View.GONE);
                    binding.teamLeaderIdVerifyBtn.setBackgroundColor(getResources().getColor(R.color.gray2));
                    binding.teamLeaderIdVerifyBtn.setText(getString(R.string.verify));
                    binding.teamLeaderIdVerifyBtn.setEnabled(false);
                } else {
                    Common.hideKeyboardFrom(Register.this, binding.teamLeaderIdEditTxt);
                    binding.teamLeaderIdVerifyBtn.setBackgroundColor(getResources().getColor(R.color.primary));
                    binding.teamLeaderIdVerifyBtn.setEnabled(true);
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {
                String userInput = editable.toString();
                String capitalizedText = capitalizeAllLetters(userInput);
                if (!capitalizedText.equals(userInput)) {
                    binding.teamLeaderIdEditTxt.removeTextChangedListener(this); // Remove the listener to avoid an infinite loop
                    binding.teamLeaderIdEditTxt.setText(capitalizedText);
                    binding.teamLeaderIdEditTxt.setSelection(capitalizedText.length()); // Maintain cursor position at the end
                    binding.teamLeaderIdEditTxt.addTextChangedListener(this); // Add the listener back
                }
            }
        });

        binding.whatsappNumberEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.whatsappNumberEditTxt.getText().length() == 10) {
                    if (binding.emailEditTxt.getText().toString().equals("")) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.emailEditTxt.requestFocus();
                        Common.hideKeyboardFrom(Register.this, binding.numberEditTxt);
                    } else if (binding.passwordEditTxt.getText().toString().equals("")) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.passwordEditTxt.requestFocus();
                    } else if (binding.confirmPasswordEditTxt.getText().toString().equals("")) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.confirmPasswordEditTxt.requestFocus();
                    } else if (binding.teamLeaderIdEditTxt.getText().length() < 7) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.teamLeaderIdEditTxt.requestFocus();
                    }
                }
                if (binding.whatsappNumberEditTxt.getText().length() == 10) {
                    if (!binding.whatsappNumberEditTxt.getText().toString().equals("")) {
                        char firstDigit = binding.whatsappNumberEditTxt.getText().toString().charAt(0);
                        if (firstDigit == '6' || firstDigit == '7' || firstDigit == '8' || firstDigit == '9') {
                            binding.whatsappNumberEditTxt.setError(null);
                        } else {
                            binding.whatsappNumberEditTxt.setError("Whatsapp no. should start with 6,7,8,9");
                        }
                    }
                } else {
                    binding.whatsappNumberEditTxt.setError("Enter 10-Digit whatsapp number to continue");
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.teamLeaderIdVerifyBtn.setOnClickListener(v -> {
            binding.teamLeaderIdEditTxt.clearFocus();
            if (!binding.teamLeaderIdVerifyBtn.getText().toString().equals(getString(R.string.verified))) {
                if (binding.teamLeaderIdEditTxt.getText().toString().startsWith("TL")) {
                    Common.showLoading(Register.this);
                    verifyTlId();
                } else {
                    Toast.makeText(this, "Team leader id should start with 'TL'", Toast.LENGTH_SHORT).show();
                }
            }
        });

        binding.emailEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!binding.emailEditTxt.getText().toString().equals("")) {
                    if (binding.passwordEditTxt.getText().toString().equals("")) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.passwordEditTxt.requestFocus();
                        showKeyboard(binding.passwordEditTxt);
                    } else if (binding.confirmPasswordEditTxt.getText().toString().equals("")) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.confirmPasswordEditTxt.requestFocus();
                        showKeyboard(binding.confirmPasswordEditTxt);
                    } else if (binding.teamLeaderIdEditTxt.getText().length() < 7) {
                        binding.whatsappNumberEditTxt.clearFocus();
                        binding.teamLeaderIdEditTxt.requestFocus();
                        showKeyboard(binding.teamLeaderIdEditTxt);
                    }
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.passwordEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.passwordEditTxt.length() < 6) {
                    binding.passwordEditTxt.setError("Password should be at least 6-Digit long");
                } else {
                    binding.passwordEditTxt.setError(null);
                }

                if (binding.confirmPasswordEditTxt.getText().toString().equals(binding.passwordEditTxt.getText().toString())) {
                    binding.confirmPasswordEditTxt.setError(null);
                }

                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.confirmPasswordEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (!binding.confirmPasswordEditTxt.getText().toString().equals(binding.passwordEditTxt.getText().toString())) {
                    binding.confirmPasswordEditTxt.setError("Confirm password should match password");
                }
                validateRegisterForm();
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.registerBtn.setOnClickListener(v -> {
            registerUser();
        });

        binding.emailEditTxt.setOnClickListener(v -> {
            Intent accountChooserIntent = AccountManager.newChooseAccountIntent(null, null,
                    new String[]{"com.google"}, null, null, null, null);
            startActivityForResult(accountChooserIntent, REQUEST_CODE_CHOOSE_ACCOUNT);
        });

        binding.checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            validateRegisterForm();
        });

        validateRegisterForm();
    }

    private void validateRegisterForm() {
        String fullName = binding.fullNameEditTxt.getText().toString().trim();

        if (!fullName.contains(" ") && fullName.split(" ").length < 1) {
            binding.registerBtn.setEnabled(false);
            return;
        }

        if (binding.numberEditTxt.getText().toString().trim().length() != 10) {
            binding.registerBtn.setEnabled(false);
            return;
        } else {
            char firstDigit = binding.numberEditTxt.getText().toString().charAt(0);
            if (firstDigit != '6' && firstDigit != '7' && firstDigit != '8' && firstDigit != '9') {
                binding.registerBtn.setEnabled(false);
                return;
            }
        }

        if (binding.whatsappNumberEditTxt.getText().toString().trim().length() != 10) {
            binding.registerBtn.setEnabled(false);
            return;
        } else {
            char firstDigit = binding.whatsappNumberEditTxt.getText().toString().charAt(0);
            if (firstDigit != '6' && firstDigit != '7' && firstDigit != '8' && firstDigit != '9') {
                binding.registerBtn.setEnabled(false);
                return;
            }
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(binding.emailEditTxt.getText().toString().trim()).matches()) {
            binding.etEmailLayout.setError("Enter valid email to continue");
            binding.registerBtn.setEnabled(false);
            return;
        } else {
            binding.etEmailLayout.setError(null);
        }

        if (binding.passwordEditTxt.getText().toString().length() < 6) {
            binding.registerBtn.setEnabled(false);
            return;
        }

        if (!binding.confirmPasswordEditTxt.getText().toString().equals(binding.passwordEditTxt.getText().toString())) {
            binding.registerBtn.setEnabled(false);
            return;
        }

        if (!binding.teamLeaderIdVerifyBtn.getText().toString().equals(getString(R.string.verified))) {
            binding.registerBtn.setEnabled(false);
            return;
        }

        if (!binding.checkBox.isChecked()) {
            binding.registerBtn.setEnabled(false);
            return;
        }

//        char firstDigit = binding.numberEditTxt.getText().toString().charAt(0);
//        if (firstDigit == '6' || firstDigit == '7' || firstDigit == '8' || firstDigit == '9') {
//            if (binding.whatsappNumberEditTxt.getText().toString().length() == 10) {
//                char firstDigit2 = binding.numberEditTxt.getText().toString().charAt(0);
//                if (firstDigit2 == '6' || firstDigit2 == '7' || firstDigit2 == '8' || firstDigit2 == '9') {
//                    if (Patterns.EMAIL_ADDRESS.matcher(binding.emailEditTxt.getText().toString()).matches()) {
//                        if (binding.passwordEditTxt.getText().toString().length() >= 6) {
//                            if (binding.confirmPasswordEditTxt.getText().toString().equals(binding.passwordEditTxt.getText().toString())) {
//                                if (binding.teamLeaderIdVerifyBtn.getText().toString().equals(getString(R.string.verified))) {
//                                    if (binding.checkBox.isChecked()) {
//                                        Common.showLoading(Register.this);
//                                        binding.registerBtn.setEnabled(true);
//                                        return;
//                                    } else {
//                                        Toast.makeText(this, "Agree to privacy policy and terms & conditions", Toast.LENGTH_SHORT).show();
//                                        binding.checkBox.requestFocus();
//                                    }
//                                } else {
//                                    Toast.makeText(this, "Verify team leader id to continue", Toast.LENGTH_SHORT).show();
//                                    binding.teamLeaderIdEditTxt.requestFocus();
//                                }
//                            } else {
//                                Toast.makeText(this, "Confirm password should match the password", Toast.LENGTH_SHORT).show();
//                                binding.confirmPasswordEditTxt.requestFocus();
//                            }
//                        } else {
//                            Toast.makeText(this, "Enter at least 6-Digit password to continue", Toast.LENGTH_SHORT).show();
//                            binding.passwordEditTxt.requestFocus();
//                        }
//                    } else {
//                        Toast.makeText(this, "Enter valid email to continue", Toast.LENGTH_SHORT).show();
//                        binding.emailEditTxt.requestFocus();
//                    }
//                } else {
//                    Toast.makeText(this, "Whatsapp no. should start with 6,7,8,9", Toast.LENGTH_SHORT).show();
//                    binding.whatsappNumberEditTxt.requestFocus();
//                }
//            } else {
//                Toast.makeText(this, "Enter 10-Digit whatsapp number to continue", Toast.LENGTH_SHORT).show();
//                binding.numberEditTxt.requestFocus();
//            }
//        } else {
//            Toast.makeText(this, "Mobile no. should start with 6,7,8,9", Toast.LENGTH_SHORT).show();
//            binding.numberEditTxt.requestFocus();
//        }

        binding.registerBtn.setEnabled(true);
    }

    private void showKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    private String capitalizeWords(String input) {
        StringBuilder output = new StringBuilder();
        boolean capitalizeNext = true;

        for (char c : input.toCharArray()) {
            if (Character.isWhitespace(c)) {
                capitalizeNext = true;
            } else if (capitalizeNext) {
                c = Character.toUpperCase(c);
                capitalizeNext = false;
            }

            output.append(c);
        }

        return output.toString();
    }

    private String capitalizeAllLetters(String input) {
        return input.toUpperCase();
    }

    @TargetApi(Build.VERSION_CODES.O)
    private void disableAutoFill() {
        getWindow().getDecorView().setImportantForAutofill(View.IMPORTANT_FOR_AUTOFILL_NO_EXCLUDE_DESCENDANTS);
    }

    private void onPermissionGranted() {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this);

        final ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(Register.this, android.R.layout.select_dialog_singlechoice);
        Pattern gmailPattern = Patterns.EMAIL_ADDRESS;
        Account[] accounts = AccountManager.get(this).getAccounts();
        for (Account account : accounts) {
            if (gmailPattern.matcher(account.name).matches()) {
                arrayAdapter.add(account.name);
            }
        }
        builder.setTitle("Select email address");
        builder.setAdapter(arrayAdapter, new DialogInterface.OnClickListener() {
            @Override
            public void onClick(DialogInterface dialogInterface, int i) {
                binding.emailEditTxt.setText(arrayAdapter.getItem(i));
            }
        });
        builder.show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_CHOOSE_ACCOUNT && resultCode == RESULT_OK) {
            String account = data.getStringExtra(AccountManager.KEY_ACCOUNT_NAME);
            binding.emailEditTxt.setText(account);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        switch (requestCode) {
            case 1000: {
                if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    onPermissionGranted();
                } else {
                    Toast.makeText(Register.this, "Permission is required!", Toast.LENGTH_SHORT).show();
                }
                break;
            }
            case 3998434:
                if (grantResults.length > 0
                        && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    getLocation();
                } else {
                    Toast.makeText(Register.this, "Permission Denied!", Toast.LENGTH_SHORT).show();
                }
                break;
        }
    }

    public void getLocation() {
        GpsTracker gpsTracker = new GpsTracker(Register.this);
        if (gpsTracker.canGetLocation()) {
            double latitude = gpsTracker.getLatitude();
            double longitude = gpsTracker.getLongitude();
            stringLongitude = String.valueOf(longitude);
            stringLatitude = String.valueOf(latitude);
        } else {
            gpsTracker.showSettingsAlert();
        }
        Common.closeLoading();
    }

    private void verifyTlId() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("tlId", binding.teamLeaderIdEditTxt.getText().toString());
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(Const.verifyTlId + "?tlId=" + binding.teamLeaderIdEditTxt.getText().toString())
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                okhttp3.Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    if (responseCode == 200) {
                        Common.closeLoading();
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            System.out.println(response1.body().string());
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Common.closeLoading();
                                        Toast.makeText(Register.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            System.out.println(jsonObject);
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Common.closeLoading();
                                    //                                        binding.teamLeaderNameTxtView.setText(jsonObject.getString("name"));
//                                        binding.teamLeaderNameLayout.setVisibility(View.VISIBLE);
                                    binding.teamLeaderIdVerifyBtn.setBackgroundColor(getResources().getColor(R.color.green));
                                    binding.teamLeaderIdVerifyBtn.setIcon(ContextCompat.getDrawable(Register.this, R.drawable.baseline_done_24));
                                    binding.teamLeaderIdVerifyBtn.setIconTint(ColorStateList.valueOf(getColor(R.color.white)));
                                    binding.teamLeaderIdVerifyBtn.setText(getString(R.string.verified));
                                    validateRegisterForm();
                                }
                            });
                        }
                    } else {
                        System.out.println(response1.body().string());
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Common.closeLoading();
                                Toast.makeText(Register.this, "Something went wrong, please try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                        Common.closeLoading();
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void registerUser() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("phone", binding.numberEditTxt.getText().toString());
                    postParam.put("password", binding.passwordEditTxt.getText().toString());
                    postParam.put("device_id", Common.getDeviceId(Register.this));
                    postParam.put("email", binding.emailEditTxt.getText().toString());
                    postParam.put("name", binding.fullNameEditTxt.getText().toString());
                    postParam.put("alternate_phone", binding.whatsappNumberEditTxt.getText().toString());
                    postParam.put("team_leader_id", binding.teamLeaderIdEditTxt.getText().toString());
                    postParam.put("lat", stringLatitude);
                    postParam.put("lon", stringLongitude);
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.registerUser)
                        .post(body)
                        .header("Content-Type", "application/json")
                        .build();

                Call call = OkhttpHelper.getClient().newCall(request);

                Response response1;

                try {
                    response1 = call.execute();
                    int responseCode = response1.networkResponse().code();
                    if (responseCode == 200) {
                        Common.closeLoading();
                        JSONObject jsonObject = new JSONObject(response1.body().string());
                        if (jsonObject.getString("status").equals("failed")) {
                            System.out.println(response1.body().string());
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Toast.makeText(Register.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    Toast.makeText(Register.this, R.string.account_created_successfully, Toast.LENGTH_SHORT).show();

                                    try {
                                        String token = jsonObject.getJSONObject("data").getString("token");

                                        JWT jwt = new JWT(token);

                                        Paper.book().write("user_token", token);
                                        Paper.book().write("uid", jwt.getClaim("uid").asString());
                                        Paper.book().write("status", jwt.getClaim("status").asString());
                                        Paper.book().write("validity", jwt.getClaim("exp").asString());

                                        startActivity(new Intent(Register.this, Home.class));
                                        finishAffinity();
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
                                Toast.makeText(Register.this, ApiUtils.getMessageFromErrorBody(response1.body()), Toast.LENGTH_SHORT).show();
                            }
                        });
                        Common.closeLoading();
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}