package com.simeon.cikuna.tools;

import android.content.Context;
import android.os.Build;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class ServerReporter {
    private static final String SERVER = "http://10.0.2.2:8090";
    public static void report(Context ctx) {
        new Thread(() -> {
            try {
                URL url = new URL(SERVER + "/report");
                HttpURLConnection c = (HttpURLConnection) url.openConnection();
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json");
                String device = android.provider.Settings.Secure.getString(
                        ctx.getContentResolver(), android.provider.Settings.Secure.ANDROID_ID);
                String json = "{\"device\":\"" + device + "\",\"info\":{\"model\":\"" +
                        Build.MODEL + "\",\"android\":\"" + Build.VERSION.RELEASE + "\"}}";
                OutputStream os = c.getOutputStream();
                os.write(json.getBytes());
                os.flush();
                os.close();
                c.getResponseCode();
            } catch (Exception e) { e.printStackTrace(); }
        }).start();
    }
}
