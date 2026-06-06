package com.aarogyam7r.test.helpers;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;

import io.paperdb.Paper;

public class IncompleteDataGet {

    public static ArrayList<String> getAllDates(Context context) {
        Paper.init(context);
        ArrayList<String> dates = new ArrayList<>();
        try {
            if (Paper.book().contains("savedCards")) {
                JSONArray jsonArray = new JSONArray(Paper.book().read("savedCards").toString());
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    if (!dates.contains(jsonObject.getString("date"))) {
                        dates.add(jsonObject.getString("date"));
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return dates;
    }

    public static JSONArray getCardsDataFromDate(Context context, String date) {
        Paper.init(context);
        JSONArray output = new JSONArray();
        try {
            if (Paper.book().contains("savedCards")) {
                JSONArray jsonArray = new JSONArray(Paper.book().read("savedCards").toString());
                for (int i = 0; i < jsonArray.length(); i++) {
                    JSONObject jsonObject = jsonArray.getJSONObject(i);
                    if (jsonObject.getString("date").equals(date)) {
                        output.put(jsonObject);
                    }
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return output;
    }

}
