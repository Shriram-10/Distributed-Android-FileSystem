package com.example.distributed_android_filesystem;

import com.example.distributed_android_filesystem.repository.DeviceRepository;

public class RepositoryProvider {
    private static DeviceRepository deviceRepository;

    public static DeviceRepository getDeviceRepository() {
        if (deviceRepository == null) {
            deviceRepository = new DeviceRepository();
        }

        return deviceRepository;
    }
}
