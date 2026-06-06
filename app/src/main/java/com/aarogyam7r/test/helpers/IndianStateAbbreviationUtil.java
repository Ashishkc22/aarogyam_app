package com.aarogyam7r.test.helpers;

import java.util.HashMap;

public class IndianStateAbbreviationUtil {
    private static final HashMap<String, String> stateAbbreviations = new HashMap<>();

    static {
        stateAbbreviations.put("Andhra Pradesh", "AP");
        stateAbbreviations.put("Arunachal Pradesh", "AR");
        stateAbbreviations.put("Assam", "AS");
        stateAbbreviations.put("Bihar", "BR");
        stateAbbreviations.put("Chhattisgarh", "CG");
        stateAbbreviations.put("Goa", "GA");
        stateAbbreviations.put("Gujarat", "GJ");
        stateAbbreviations.put("Haryana", "HR");
        stateAbbreviations.put("Himachal Pradesh", "HP");
        stateAbbreviations.put("Jharkhand", "JH");
        stateAbbreviations.put("Karnataka", "KA");
        stateAbbreviations.put("Kerala", "KL");
        stateAbbreviations.put("Madhya Pradesh", "MP");
        stateAbbreviations.put("Maharashtra", "MH");
        stateAbbreviations.put("Manipur", "MN");
        stateAbbreviations.put("Meghalaya", "ML");
        stateAbbreviations.put("Mizoram", "MZ");
        stateAbbreviations.put("Nagaland", "NL");
        stateAbbreviations.put("Odisha", "OD");
        stateAbbreviations.put("Punjab", "PB");
        stateAbbreviations.put("Rajasthan", "RJ");
        stateAbbreviations.put("Sikkim", "SK");
        stateAbbreviations.put("Tamil Nadu", "TN");
        stateAbbreviations.put("Telangana", "TG");
        stateAbbreviations.put("Tripura", "TR");
        stateAbbreviations.put("Uttar Pradesh", "UP");
        stateAbbreviations.put("Uttarakhand", "UK");
        stateAbbreviations.put("West Bengal", "WB");
        stateAbbreviations.put("Andaman and Nicobar Islands", "AN");
        stateAbbreviations.put("Chandigarh", "CH");
        stateAbbreviations.put("Dadra and Nagar Haveli and Daman and Diu", "DN");
        stateAbbreviations.put("Lakshadweep", "LD");
        stateAbbreviations.put("Delhi", "DL");
        stateAbbreviations.put("Puducherry", "PY");
    }

    public static String getAbbreviation(String stateName) {
        return stateAbbreviations.get(stateName);
    }
}
