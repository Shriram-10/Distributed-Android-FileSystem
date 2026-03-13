package com.example.distributed_android_filesystem;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.UUID;

public class DeviceIdentity {
    private static final String PREFS = "device_identity";
    private static final String KEY_ID = "device_id";

    public static String getDeviceId(Context context) {
        SharedPreferences prefs =
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String id = prefs.getString(KEY_ID, null);

        if (id == null) {
            id = UUID.randomUUID().toString();
            prefs.edit().putString(KEY_ID, id).apply();
        }

        return id;
    }

    public static String getDeviceName() {
        return android.os.Build.MODEL;
    }
}
