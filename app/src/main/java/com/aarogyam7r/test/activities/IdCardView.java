package com.aarogyam7r.test.activities;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Toast;

import com.aarogyam7r.test.R;
import com.aarogyam7r.test.databinding.ActivityIdCardViewBinding;
import com.aarogyam7r.test.helpers.Common;
import com.aarogyam7r.test.helpers.Const;
import com.aarogyam7r.test.helpers.UserDetails;
import com.aarogyam7r.test.network.OkhttpHelper;
import com.aarogyam7r.test.utils.PrintHelper;
import com.bumptech.glide.Glide;
import com.hendrix.pdfmyxml.viewRenderer.AbstractViewRenderer;
import com.itextpdf.layout.Document;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class IdCardView extends BaseActivity {

    private ActivityIdCardViewBinding binding;
    private String idCardFileName = "ID_CARD_1";

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        finish();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIdCardViewBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        applyPaddingForSystemViews();

        binding.backBtn.setOnClickListener(v ->{
            finish();
        });

        loadingVisible();
        userDataCall();

        binding.btnDownloadImage.setOnClickListener(v -> {
            String filePath = commonDocumentDirPath(getString(R.string.app_name), "Images").toString() + "/" + idCardFileName + ".png";

            Bitmap bitmap = viewToImage(binding.cardLayout);
            try {
                FileOutputStream out = new FileOutputStream(filePath);
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out);
                out.flush();
                out.close();
                Intent mediaScanIntent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                Uri contentUri = Uri.fromFile(new File(filePath));
                mediaScanIntent.setData(contentUri);
                sendBroadcast(mediaScanIntent);

                Toast.makeText(this, R.string.image_saved_successfully, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnDownloadPdf.setOnClickListener(v -> {
            String imagePath = commonDocumentDirPath(getString(R.string.app_name), "Images").toString() + "/" + idCardFileName + ".png";

            String outputPath = commonDocumentDirPath(getString(R.string.app_name), "PDFs").toString() + "/" + idCardFileName + ".pdf";

            Bitmap bitmap = viewToImage(binding.cardLayout);
            try {
                FileOutputStream out = new FileOutputStream(imagePath);
                bitmap.compress(Bitmap.CompressFormat.PNG, 90, out);
                out.flush();
                out.close();
                PrintHelper.Companion.printIdCard(this, bitmap, imagePath, outputPath);

                Toast.makeText(this, R.string.pdf_saved_successfully, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, R.string.something_went_wrong, Toast.LENGTH_SHORT).show();
            }
        });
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

    public static File commonDocumentDirPath(String FolderName, String subFolderName) {
        File dir = null;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            dir = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS) + "/" + FolderName, subFolderName);
        } else {
            dir = new File(Environment.getExternalStorageDirectory() + "/" + FolderName, subFolderName);
        }

        if (!dir.exists()) {
            boolean success = dir.mkdirs();
            if (!success) {
                dir = null;
            }
        }
        return dir;
    }

    private void loadingVisible() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.progressBar.setVisibility(View.VISIBLE);
                binding.mainLayout.setVisibility(View.GONE);
                binding.btnDownloadImage.setVisibility(View.GONE);
                binding.btnDownloadPdf.setVisibility(View.GONE);
            }
        });
    }

    private void mainScreenVisible() {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                binding.progressBar.setVisibility(View.GONE);
                binding.mainLayout.setVisibility(View.VISIBLE);
                binding.btnDownloadImage.setVisibility(View.VISIBLE);
                binding.btnDownloadPdf.setVisibility(View.VISIBLE);
            }
        });
    }

    private void userDataCall() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject postParam = new JSONObject();
                try {
                    postParam.put("token", UserDetails.getUserToken(IdCardView.this));
                } catch (JSONException e) {
                    e.printStackTrace();
                }

                MediaType JSON = MediaType.parse("application/json; charset=utf-8");

                RequestBody body = RequestBody.create(postParam.toString(), JSON);

                Request request = new Request.Builder()
                        .url(Const.getUserData + "?token=" + UserDetails.getUserToken(IdCardView.this))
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
                                    Toast.makeText(IdCardView.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                                }
                            });
                        } else if (jsonObject.getString("status").equals("success")) {
                            runOnUiThread(new Runnable() {
                                @Override
                                public void run() {
                                    try {

                                        String role = jsonObject.getJSONObject("data").getString("role");

                                        if (role.equalsIgnoreCase("tl")) {
                                            binding.tvRole.setText("Team Leader");
                                            if (jsonObject.getJSONObject("data").has("tl_id")) {
                                                binding.idNoTxtView.setText(jsonObject.getJSONObject("data").getString("tl_id"));
                                            }
                                        } else {
                                            binding.tvRole.setText("Volunteer");
                                            if (jsonObject.getJSONObject("data").has("uid")) {
                                                binding.idNoTxtView.setText(jsonObject.getJSONObject("data").getString("uid"));
                                            }
                                        }

                                        if (jsonObject.getJSONObject("data").has("image")) {
                                            String image = jsonObject.getJSONObject("data").getString("image");
                                            if (!image.equals("") && !image.equals("null")) {
                                                Glide.with(IdCardView.this).load(image).into(binding.imageView);
                                            }
                                        }
                                        if (jsonObject.getJSONObject("data").has("dob")) {
                                            binding.dobTxtView.setText(jsonObject.getJSONObject("data").getString("dob"));
                                        }
                                        if (jsonObject.getJSONObject("data").has("blood_group")) {
                                            binding.bloodGroupTxtView.setText(jsonObject.getJSONObject("data").getString("blood_group"));
                                        }
                                        if (jsonObject.getJSONObject("data").has("name")) {
                                            binding.fullNameTxtView.setText(jsonObject.getJSONObject("data").getString("name"));
                                        }
                                        if (jsonObject.getJSONObject("data").has("phone")) {
                                            binding.phoneNumberTxtView.setText(jsonObject.getJSONObject("data").getString("phone"));
                                        }
                                        if (jsonObject.getJSONObject("data").has("state")) {
                                            binding.addressTxtView.setText(jsonObject.getJSONObject("data").getString("district") + ", " + jsonObject.getJSONObject("data").getString("state"));
                                        }
                                        if (jsonObject.getJSONObject("data").has("emergency_contact")) {
                                            binding.emergencyNumberTxtView.setText(jsonObject.getJSONObject("data").getString("emergency_contact"));
                                        }
                                        mainScreenVisible();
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
                                Toast.makeText(IdCardView.this, "Something went wrong, try again", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }
                } catch (IOException | JSONException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
}