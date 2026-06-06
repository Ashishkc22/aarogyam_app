package com.aarogyam7r.test.helpers;

import com.aarogyam7r.test.utils.Constants;

public class Const {

    public static String baseUrl = Constants.BASE_URL;

    private static final String getAddressByType = baseUrl + "/address/get-address-by-type";

    public static String loginUser = baseUrl + "/auth/login";

    public static String registerUser = baseUrl + "/auth/register";

    public static String getUserData = baseUrl + "/user/get-my-details";

    public static String updateAddress = baseUrl + "/address/update-address";

    public static String updateUser = baseUrl + "/user/update-profile";

    public static String getSettingsData = baseUrl + "/settings/get-settings";

    public static String verifyTlId = baseUrl + "/auth/user-exists";

    public static String uploadFile = "https://asia-south1-arogyam-super.cloudfunctions.net" + "/files";

    public static String getStateData = getAddressByType + "?type=state";

    public static String getDistrictData = getAddressByType + "?type=district";

    public static String getJanPanchayatData = getAddressByType + "?type=janPanchayat";

    public static String getGramPanchayatData = getAddressByType + "?type=gramPanchayat";

    public static String getTehsilData = getAddressByType + "?type=tehsil";

    public static String getHospitalData = baseUrl + "/hospitals/get-hospitals";
}
