package com.aarogyam7r.test.SavedData;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.lifecycle.LifecycleObserver;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class CardFabClickData implements LifecycleObserver {
    private static final String PREFS_NAME = "CardFabClickPref";
    private static final String LAST_CLICKED_DATE_KEY = "lastClickedDate";

    Context context;

    public CardFabClickData(Context context) {
        this.context = context;
    }

    public boolean isFirstTimeClickToday() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String lastClickedDate = prefs.getString(LAST_CLICKED_DATE_KEY, "");

        // Get the current date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        // Compare the last clicked date with the current date
        return !lastClickedDate.equals(currentDate);
    }

    public void saveLastClickedDate() {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Save the current date as the last clicked date
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        editor.putString(LAST_CLICKED_DATE_KEY, currentDate);
        editor.apply();
    }

}
