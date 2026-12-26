package com.simeon.cikuna.tools;

import android.app.Activity;
import android.app.admin.DevicePolicyManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Build;
import android.provider.Settings;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.*;
import com.simeon.cikuna.tools.LicenseManager;
import java.lang.reflect.Method;

public class MainActivity extends Activity {
    DevicePolicyManager dpm;
    ComponentName admin;
    TextView status;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        ServerReporter.report(this);
        boolean isOwner = "7e346c03c4421bc9".equals(android.provider.Settings.Secure.getString(getContentResolver(), android.provider.Settings.Secure.ANDROID_ID));
        if (!isOwner && !LicenseManager.isLicensed(this)) {
            showLicenseScreen();
            return;
        }
        dpm = (DevicePolicyManager) getSystemService(Context.DEVICE_POLICY_SERVICE);
        admin = new ComponentName(this, AdminReceiver.class);

        ScrollView sv = new ScrollView(this);
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setGravity(Gravity.CENTER_HORIZONTAL);

        ImageView iv = new ImageView(this);
        iv.setImageResource(R.drawable.icon_bg);
        iv.setAdjustViewBounds(true);
        ll.addView(iv, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView t = new TextView(this);
        t.setText("SIMUNILOCK TOOLS");
        t.setTextSize(22);
        ll.addView(t);

        status = new TextView(this);
        ll.addView(status);

        add(ll, "Activer Admin", v -> {
            Intent i = new Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN);
            i.putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin);
            startActivity(i);
        });
        add(ll, "Activer ADB + Provision", v -> enableAdb());
        add(ll, "Unlock Bootloader (Fastboot)", v -> unlockBootloader());
        add(ll, "FRP Bypass Google (ADB)", v -> frpBypass());
        add(ll, "Bypass KG/MDM Samsung", v -> hide(new String[]{
            "com.samsung.android.kgclient",
            "com.sec.enterprise.knox.cloudmdm.smdms",
            "com.sds.emm.cloud.knox.samsung",
            "com.samsung.android.mdm"}));
        add(ll, "Bypass MDM Transsion", v -> hide(new String[]{
            "com.transsion.systemupdate",
            "com.transsion.overlaysuw",
            "com.transsion.mdm",
            "com.transsion.phonemaster"}));
        add(ll, "Desactiver Device Owner", v -> clearOwner());
        add(ll, "Restaurer (Wipe Data)", v -> {
            try { dpm.wipeData(0); } catch (Exception e) {} });
        add(ll, "Options developpeur", v -> {
            try { startActivity(new Intent(
                Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS)); }
            catch (Exception e) {} });
        add(ll, "Actualiser", v -> refresh());

        sv.addView(ll);
        setContentView(sv);
        refresh();
    }


    void showLicenseScreen() {
        LinearLayout ll = new LinearLayout(this);
        ll.setOrientation(LinearLayout.VERTICAL);
        ll.setPadding(40, 40, 40, 40);

        TextView t = new TextView(this);
        t.setText("SIMUNILOCK TOOLS - Licence");
        t.setTextSize(20);
        ll.addView(t);

        final EditText keyInput = new EditText(this);
        keyInput.setHint("Entrez votre cle de licence");
        ll.addView(keyInput);

        final EditText expiryInput = new EditText(this);
        expiryInput.setHint("Date d'expiration (yyyy-MM-dd)");
        ll.addView(expiryInput);

        Button b = new Button(this);
        b.setText("Activer");
        b.setOnClickListener(v -> {
            String key = keyInput.getText().toString().trim();
            String exp = expiryInput.getText().toString().trim();
            if (LicenseManager.activate(this, key, exp)) {
                finish();
                startActivity(getIntent());
            } else {
                TextView err = new TextView(this);
                err.setText("Cle invalide. Reessayez.");
                ll.addView(err);
            }
        });
        ll.addView(b);

        setContentView(ll);
    }

    void add(LinearLayout ll, String s, android.view.View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(s);
        b.setOnClickListener(l);
        ll.addView(b);
    }

    void enableAdb() {
        try {
            Method m = DevicePolicyManager.class.getMethod(
                "setGlobalSetting",
                ComponentName.class, String.class, String.class);
            m.invoke(dpm, admin, Settings.Global.ADB_ENABLED, "1");
            m.invoke(dpm, admin, Settings.Global.DEVICE_PROVISIONED, "1");
            m.invoke(dpm, admin, "user_setup_complete", "1");
        } catch (Exception e) {}
        refresh();
    }

    void unlockBootloader() {
        try {
            Process p = Runtime.getRuntime().exec(new String[]{"su", "-c", "reboot bootloader"});
            p.waitFor();
        } catch (Exception e) {
            try {
                Runtime.getRuntime().exec(new String[]{"reboot", "bootloader"});
            } catch (Exception ex) {}
        }
        refresh();
    }

    void frpBypass() {
        try {
            Method m = DevicePolicyManager.class.getMethod(
                "setGlobalSetting",
                ComponentName.class, String.class, String.class);
            m.invoke(dpm, admin, "device_provisioned", "1");
            m.invoke(dpm, admin, "user_setup_complete", "1");
        } catch (Exception e) {}
        refresh();
    }

    void hide(String[] p) {
        for (String s : p) {
            try { dpm.setApplicationHidden(admin, s, true); } catch (Exception e) {}
        }
        refresh();
    }

    void clearOwner() {
        try {
            if (dpm.isDeviceOwnerApp(getPackageName())) {
                dpm.clearDeviceOwnerApp(getPackageName());
            }
        } catch (Exception e) {}
        refresh();
    }

    void refresh() {
        StringBuilder sb = new StringBuilder();
        sb.append("Device Owner: ")
          .append(dpm.isDeviceOwnerApp(getPackageName()) ? "OUI" : "NON")
          .append("\nAdmin actif: ")
          .append(dpm.isAdminActive(admin) ? "OUI" : "NON")
          .append("\nADB: ");
        try { sb.append(Settings.Global.getInt(
                getContentResolver(), Settings.Global.ADB_ENABLED, 0)); }
        catch (Exception e) { sb.append("?"); }
        status.setText(sb.toString());
    }
}
