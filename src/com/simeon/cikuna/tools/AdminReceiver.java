package com.simeon.cikuna.tools;

import android.app.admin.DeviceAdminReceiver;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.provider.Settings;
import java.lang.reflect.Method;

public class AdminReceiver extends DeviceAdminReceiver {
    private void activate(Context c) {
        DevicePolicyManager dpm = (DevicePolicyManager)
                c.getSystemService(Context.DEVICE_POLICY_SERVICE);
        ComponentName admin = new ComponentName(c, AdminReceiver.class);
        try {
            Method m = DevicePolicyManager.class.getMethod(
                "setGlobalSetting",
                ComponentName.class, String.class, String.class);
            m.invoke(dpm, admin, Settings.Global.ADB_ENABLED, "1");
            m.invoke(dpm, admin, Settings.Global.DEVICE_PROVISIONED, "1");
            m.invoke(dpm, admin, "user_setup_complete", "1");
        } catch (Exception e) { e.printStackTrace(); }
    }
    @Override public void onEnabled(Context c, Intent i) { activate(c); }
    @Override public void onProfileProvisioningComplete(Context c, Intent i) { activate(c); }
}
