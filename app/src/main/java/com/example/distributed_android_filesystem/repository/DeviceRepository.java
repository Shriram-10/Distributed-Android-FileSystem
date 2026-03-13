package com.example.distributed_android_filesystem.repository;

import static android.content.ContentValues.TAG;

import android.util.Log;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.distributed_android_filesystem.models.Device;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public class DeviceRepository {
    private final MutableLiveData<List<Device>> devicesLiveData = new MutableLiveData<>();
    private final Map<String, Device> deviceMap = new HashMap<>();

    public LiveData<List<Device>> getDevices() {
        return devicesLiveData;
    }

    public synchronized void addOrUpdateDevice(Device device) {
        device.lastSeen = System.currentTimeMillis();
        deviceMap.put(device.deviceId, device);
        devicesLiveData.postValue(new ArrayList<>(deviceMap.values()));
    }

    public synchronized void removeExpiredDevices() {
        long now = System.currentTimeMillis();
        Iterator<Device> iterator = deviceMap.values().iterator();

        while (iterator.hasNext()) {
            Device d = iterator.next();

            if (now - d.lastSeen > 15000) { // TODO: change this constant to some resource file
                Log.d(TAG, "Device expired: " + d.deviceName);
                iterator.remove();
            }
        }

        devicesLiveData.postValue(new ArrayList<>(deviceMap.values()));
    }
}