package com.example.distributed_android_filesystem.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.distributed_android_filesystem.R;
import com.example.distributed_android_filesystem.RepositoryProvider;
import com.example.distributed_android_filesystem.models.Device;
import com.example.distributed_android_filesystem.repository.DeviceRepository;
import com.example.distributed_android_filesystem.service.DiscoveryService;
import com.example.distributed_android_filesystem.viewmodel.DeviceViewModel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {
    DeviceRepository repo = RepositoryProvider.getDeviceRepository();
    private DeviceAdapter adapter;
    private final Map<String, String> knownDevices = new HashMap<>();

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        RecyclerView recycler = findViewById(R.id.deviceList);
        recycler.setLayoutManager(new LinearLayoutManager(this));

        adapter = new DeviceAdapter();
        recycler.setAdapter(adapter);

        DeviceViewModel deviceViewModel =
                new ViewModelProvider(this).get(DeviceViewModel.class);

        deviceViewModel.getDevices().observe(this, devices -> {
            adapter.setDevices(devices);
            handleDeviceChanges(devices);
        });

        startDiscoveryService();

        repo.addOrUpdateDevice(
                new Device(
                        UUID.randomUUID().toString(),
                        "Test Phone 1",
                        "192.168.1.22",
                        50051
                )
        );

        repo.addOrUpdateDevice(
                new Device(
                        UUID.randomUUID().toString(),
                        "Test Phone 2",
                        "192.168.1.33",
                        50051
                )
        );
    }

    private void startDiscoveryService() {
        Intent intent = new Intent(this, DiscoveryService.class);
        ContextCompat.startForegroundService(this, intent);
    }

    private void handleDeviceChanges(List<Device> devices) {
        Map<String, String> current = new HashMap<>();

        for (Device d : devices) {
            current.put(d.deviceId, d.deviceName);

            if (!knownDevices.containsKey(d.deviceId)) {
                Toast.makeText(
                        this,
                        "Device discovered: " + d.deviceName,
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        for (String oldId : knownDevices.keySet()) {
            if (!current.containsKey(oldId)) {
                Toast.makeText(
                        this,
                        "Device expired: " + knownDevices.get(oldId),
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        knownDevices.clear();
        knownDevices.putAll(current);
    }
}
