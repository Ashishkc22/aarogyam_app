package com.aarogyam7r.test.activities;

import static com.aarogyam7r.test.utils.ExtensionsKt.showToast;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.Toast;

import com.aarogyam7r.test.databinding.ActivityLoginBinding;
import com.aarogyam7r.test.dialogs.DlgResetPassword;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.ApiUtils;
import com.aarogyam7r.test.utils.ExceptionHandler;
import com.auth0.android.jwt.JWT;
import com.shashank.sony.fancytoastlib.FancyToast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import io.paperdb.Paper;
import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class Login extends BaseActivity {

    private ActivityLoginBinding binding;
    String contactUs = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

//        Common.showLoading(this);
//        settingsDataGet();

        binding.openRegisterScreenBtn.setOnClickListener(v -> {
            startActivity(new Intent(Login.this, Register.class));
        });

        binding.loginBtn.setOnClickListener(v -> {
            if (!binding.numberEditTxt.getText().toString().equals("")) {
                if (!binding.passwordEditTxt.getText().toString().equals("")) {
                    Common.showLoading(Login.this);
                    loginUser(binding.numberEditTxt.getText().toString(), binding.passwordEditTxt.getText().toString());
                } else {
                    Toast.makeText(this, "Enter password to continue", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Enter phone number to continue", Toast.LENGTH_SHORT).show();
            }
        });

        binding.numberEditTxt.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {

            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                if (binding.numberEditTxt.getText().toString().length() == 10) {
                    binding.numberEditTxt.clearFocus();
                    binding.passwordEditTxt.requestFocus();
                }
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });

        binding.forgotPasswordBtn.setOnClickListener(v -> {
//            if (contactUs != null && !contactUs.equals("")) {
//                Intent intentWhatsapp = new Intent(Intent.ACTION_VIEW);
//                String url = "https://wa.me/+91"+contactUs+"?text=Hii%20I%20Forgot%20Password";
//                intentWhatsapp.setData(Uri.parse(url));
//                intentWhatsapp.setPackage("com.whatsapp");
//                startActivity(intentWhatsapp);
//            } else {
//                Toast.makeText(this, "Whatsapp support not available", Toast.LENGTH_SHORT).show();
//            }
            DlgResetPassword.newInstance().show(getSupportFragmentManager(), DlgResetPassword.TAG);
        });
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
                        if (dataObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        contactUs = dataObject.getJSONObject("data").getString("contact_us");
                                    } catch (JSONException e) {
                                        throw new RuntimeException(e);
                                    }
                                }
                            });
                        }
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    private void loginUser(String number, String password) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("phone", number);
                    postParam.put("password", password);
//                    postParam.put("device_id", Common.getDeviceId(Login.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                okhttp3.Request request = new okhttp3.Request.Builder()
                        .url(Const.loginUser)
                        .post(body)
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
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        Toast.makeText(Login.this, jsonObject.getString("message"), Toast.LENGTH_SHORT).show();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {
                                        showToast(Login.this, "Login successful", FancyToast.SUCCESS);

                                        String token = jsonObject.getJSONObject("data").getString("token");

                                        JWT jwt = new JWT(token);

                                        Paper.book().write("user_token", token);
                                        Paper.book().write("uid", jwt.getClaim("uid").asString());
                                        Paper.book().write("status", jwt.getClaim("status").asString());
                                        Paper.book().write("validity", jwt.getClaim("exp").asString());

                                        startActivity(new Intent(Login.this, Home.class));
                                        finish();
                                    } catch (JSONException e) {
                                        e.printStackTrace();
                                    }
                                }
                            });
                        }
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(Login.this, ApiUtils.getMessageFromErrorBody(response1.body()), Toast.LENGTH_SHORT).show();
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