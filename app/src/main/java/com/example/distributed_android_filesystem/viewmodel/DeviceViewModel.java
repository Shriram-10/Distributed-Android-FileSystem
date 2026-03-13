package com.example.distributed_android_filesystem.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.distributed_android_filesystem.RepositoryProvider;
import com.example.distributed_android_filesystem.models.Device;
import com.example.distributed_android_filesystem.repository.DeviceRepository;

import java.util.List;

public class DeviceViewModel extends ViewModel {
    private final DeviceRepository repository;

    public DeviceViewModel() {
        repository = RepositoryProvider.getDeviceRepository();
    }

    public LiveData<List<Device>> getDevices() {
        return repository.getDevices();
    }
}
