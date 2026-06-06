package com.aarogyam7r.test.helpers;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Matrix;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.aarogyam7r.test.BuildConfig;
import com.aarogyam7r.test.activities.EditCard;
import com.aarogyam7r.test.R;
import com.aarogyam7r.test.activities.ScannedBarcodeActivity;
import com.aarogyam7r.test.activities.SearchCard;
import com.aarogyam7r.test.utils.Constants;

import org.json.JSONObject;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Common {

    public static Dialog loadingDialog;

    public static void showLoading(Context context) {
        loadingDialog = new Dialog(context);
        loadingDialog.setContentView(R.layout.dlg_loading);
        loadingDialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        loadingDialog.setCancelable(false);
        loadingDialog.show();
    }

    public static File getImageUri(Context inContext, Bitmap inImage) {
        File imageFolder = new File(inContext.getCacheDir(), "images");
        Uri uri = null;
        try {
            imageFolder.mkdirs();
            File file = new File(imageFolder, String.valueOf(System.currentTimeMillis()));
            FileOutputStream stream = new FileOutputStream(file);
            inImage.compress(Bitmap.CompressFormat.JPEG, 100, stream);
            stream.flush();
            stream.close();
            return file;
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
//        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
//        inImage.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
//        String path = MediaStore.Images.Media.insertImage(inContext.getContentResolver(), inImage, "Title", null);
    }

    public static Bitmap makeBitmapPortrait(Bitmap bitmap) {
        // Check if the image is in portrait mode
        if (bitmap.getWidth() > bitmap.getHeight()) {
            // If it's landscape, rotate it 90 degrees to make it portrait
            Matrix matrix = new Matrix();
            matrix.postRotate(-90);
            return Bitmap.createBitmap(bitmap, 0, 0, bitmap.getWidth(), bitmap.getHeight(), matrix, true);
        }
        return bitmap; // Return the bitmap as is if it's already in portrait
    }

    public static String getTodayDate() {
        Date currentDate = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy", Locale.ENGLISH);

        // Format the date as per the desired format
        return  dateFormat.format(currentDate);
    }


    public static int calculateAge(int yearOfBirth) {
        Calendar calendar = Calendar.getInstance();
        int currentYear = calendar.get(Calendar.YEAR);

        int age = currentYear - yearOfBirth;

        calendar.set(Calendar.YEAR, yearOfBirth);
        Date birthDate = calendar.getTime();
        if (birthDate.after(new Date())) {
            age--;
        }

        return age;
    }

    public static void openCardEditScreen(Context context, JSONObject jsonObject) {
        context.startActivity(new Intent(context, EditCard.class).putExtra("jsonObject", jsonObject.toString()));
    }

    public static void searchCards(Context context, String query) {
        context.startActivity(ScannedBarcodeActivity.Companion.getIntent(context, ScannedBarcodeActivity.ScannerType.SEARCH));
    }

    public static boolean containOnlyLetters(String text) {
        if (text.equals("")) {
            return true;
        }

        Pattern letterPattern = Pattern.compile("[a-zA-Z ]+");
        return letterPattern.matcher(text).matches();
    }

    public static boolean isValidName(String fullName) {
        String lower = fullName.toLowerCase();

        lower = lower + " ";

        if (containOnlyLetters(lower)) {
            return !lower.contains("govt") &&
                    !lower.contains("shing") &&
                    !lower.contains("sing ") &&
                    !lower.contains("of") &&
                    !lower.contains("india") &&
                    !lower.contains("govt of india");
        }
        return false;
    }

    public static String getCurrentDate() {
        Date currentDate = new Date();

        // Define the desired date format
        SimpleDateFormat dateFormat = new SimpleDateFormat("E d MMM yyyy", Locale.ENGLISH);

        // Format the date as per the desired format
        return  dateFormat.format(currentDate);
    }

    public static boolean containsOnlyNumbers(String inputText) {
        Pattern numberPattern = Pattern.compile("\\d+");
        Matcher numberMatcher = numberPattern.matcher(inputText);
        return numberMatcher.matches();
    }

    public static void copyText(Context context, String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("label", text);
        clipboard.setPrimaryClip(clip);
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            Toast.makeText(context, "Copied", Toast.LENGTH_SHORT).show();
        }
    }

    public static void copyMobileNumber(Context context, String text) {
        ClipboardManager clipboard = (ClipboardManager) context.getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("label", text);
        clipboard.setPrimaryClip(clip);
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2) {
            Toast.makeText(context, "Mobile no. copied", Toast.LENGTH_SHORT).show();
        }
    }

    public static String capitalizeWords(String input) {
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

    public static void closeLoading() {
        if (loadingDialog != null && loadingDialog.isShowing()) loadingDialog.dismiss();
    }

    public static String getDeviceId(Context context) {

        String id = Settings.Secure.getString(context.getContentResolver(),
                Settings.Secure.ANDROID_ID);
        return id;
    }

    public static void hideKeyboardFrom(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Activity.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    public static void showKeyboard(Context context, View view) {
        InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.showSoftInput(view, InputMethodManager.SHOW_IMPLICIT);
    }

    public static void openWebsite(Context context, String url) {
        if (!url.startsWith("http://") && !url.startsWith("https://"))
            url = "http://" + url;
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        context.startActivity(browserIntent);
    }

    public static String get24hTimeFromMillis(long timeMillis) {
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(timeMillis);
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        return sdf.format(calendar.getTime());
    }

    public static void callNumber(Context context, String phone) {
        try {
            Intent intent = new Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null));
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, Constants.ERROR_MSG, Toast.LENGTH_SHORT).show();
        }
    }

}
