package com.example.distributed_android_filesystem.models;

public class Device {
    public String deviceId;
    public String deviceName;
    public String ipAddress;
    public int grpcPort;
    public long lastSeen;

    public Device(String deviceId, String deviceName, String ipAddress, int grpcPort) {
        this.deviceId = deviceId;
        this.deviceName = deviceName;
        this.ipAddress = ipAddress;
        this.grpcPort = grpcPort;
        this.lastSeen = System.currentTimeMillis();
    }
}
