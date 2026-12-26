package com.simeon.cikuna.tools;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LicenseManager {
    private static final String PREFS = "simunilock_license";
    private static final String KEY_LICENSE = "license_key";
    private static final String KEY_EXPIRY = "expiry_date";
    private static final String MASTER_KEY = "SIMALTAIR487253CIKUNA";

    public static boolean isLicensed(Context ctx) {
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String key = sp.getString(KEY_LICENSE, "");
        String expiry = sp.getString(KEY_EXPIRY, "");
        if (!key.equals(MASTER_KEY)) return false;
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(expiry);
            return d != null && d.after(new Date());
        } catch (Exception e) { return false; }
    }

    public static boolean activate(Context ctx, String key, String expiry) {
        if (!key.equals(MASTER_KEY)) return false;
        SharedPreferences sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        sp.edit().putString(KEY_LICENSE, key).putString(KEY_EXPIRY, expiry).apply();
        return true;
    }

    public static String getExpiry(Context ctx) {
        return ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                  .getString(KEY_EXPIRY, "");
    }
}
