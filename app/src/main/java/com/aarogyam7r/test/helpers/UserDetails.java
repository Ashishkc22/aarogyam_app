package com.aarogyam7r.test.helpers;

import android.content.Context;

import io.paperdb.Paper;

public class UserDetails {

    public static String status;

    public static void logoutUser(Context context) {
        Paper.init(context);
        Paper.book().delete("uid");
        Paper.book().delete("user_token");
        Paper.book().delete("status");
        Paper.book().delete("validity");
        Paper.book().delete("isUserTL");
    }

    public static void setIsUserTL(Boolean value) {
        Paper.book().write("isUserTL", value);
    }

    public static Boolean isUserTL() {
        return Paper.book().read("isUserTL", false);
    }

    public static String getPhoneNumber() {
        return Paper.book().read("phone_number", "");
    }

    public static String getName() {
        return Paper.book().read("name", "");
    }

    public static String getTlId() {
        return Paper.book().read("tl_id", "");
    }

    public static String getUid() {
        return Paper.book().read("uid");
    }

    public static String getState(Context context) {
        Paper.init(context);
        return Paper.book().read("state");
    }

    public static String getDistrict(Context context) {
        Paper.init(context);
        return Paper.book().read("district");
    }

    public static String getJanpad(Context context) {
        Paper.init(context);
        return Paper.book().read("janpad");
    }

    public static String getGram(Context context) {
        Paper.init(context);
        return Paper.book().read("gram");
    }

    public static String getTehsil(Context context) {
        Paper.init(context);
        return Paper.book().read("tehsil");
    }

    public static String getPincode(Context context) {
        Paper.init(context);
        return Paper.book().read("pincode");
    }

    public static String getMapLink(Context context) {
        Paper.init(context);
        return Paper.book().read("mapLink");
    }

    public static String getVillOrCity(Context context) {
        Paper.init(context);
        return Paper.book().read("villOrCity");
    }

    public static String getCity(Context context) {
        Paper.init(context);
        return Paper.book().read("city");
    }

    public static String getUserToken() {
        return Paper.book().read("user_token", "");
    }

    public static String getUserToken(Context context) {
        return Paper.book().read("user_token");
    }

    public static String getStatus(Context context) {
        Paper.init(context);
        return Paper.book().read("status");
    }

    public static String getValidity(Context context) {
        Paper.init(context);
        return Paper.book().read("validity");
    }

}
