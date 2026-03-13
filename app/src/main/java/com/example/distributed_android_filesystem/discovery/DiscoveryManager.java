package com.example.distributed_android_filesystem.discovery;

import static android.content.ContentValues.TAG;

import android.content.Context;
import android.net.wifi.WifiManager;
import android.util.Log;

import com.example.distributed_android_filesystem.DeviceIdentity;
import com.example.distributed_android_filesystem.RepositoryProvider;
import com.example.distributed_android_filesystem.models.Device;

import org.json.JSONObject;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.InterfaceAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Collections;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class DiscoveryManager {
    private static final int DISCOVERY_PORT = 42069; // TODO: change this to fetch from xml resources
    private final Context context;
    private ScheduledExecutorService scheduler;
    private volatile boolean running = false;
    private DatagramSocket broadcastSocket;
    private DatagramSocket listenSocket;
    private WifiManager.MulticastLock multicastLock;

    private InetAddress getBroadcastAddress() throws SocketException {
        for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
            if (!ni.isUp() || ni.isLoopback()) continue;

            for (InterfaceAddress ia : ni.getInterfaceAddresses()) {
                InetAddress broadcast = ia.getBroadcast();

                if (broadcast != null) {
                    return broadcast;
                }
            }
        }

        return null;
    }

    public DiscoveryManager(Context context) {
        this.context = context.getApplicationContext();
    }

    public void start() {
        if (running) return;

        running = true;

        try {
            broadcastSocket = new DatagramSocket(null);
            broadcastSocket.setReuseAddress(true);
            broadcastSocket.bind(new InetSocketAddress(0));
            broadcastSocket.setBroadcast(true);

            listenSocket = new DatagramSocket(null);
            listenSocket.setReuseAddress(true);
            listenSocket.bind(new InetSocketAddress(DISCOVERY_PORT));
        } catch (SocketException e) {
            Log.e(TAG, "Failed to create sockets", e);
            return;
        }

        WifiManager wifiManager = (WifiManager) context.getSystemService(Context.WIFI_SERVICE);
        multicastLock = wifiManager.createMulticastLock("dafs_discovery_lock");
        multicastLock.setReferenceCounted(true);
        multicastLock.acquire();

        scheduler = Executors.newScheduledThreadPool(3);

        scheduler.execute(this::startListener);

        scheduler.scheduleWithFixedDelay(
                this::broadcastPacket,
                0,
                5, // TODO: replace with xml resource
                TimeUnit.SECONDS
        )
        ;
        scheduler.scheduleWithFixedDelay(
                this::expireDevices,
                5, // TODO: replace with xml resource
                5,
                TimeUnit.SECONDS
        );
    }

    public void stop() {
        running = false;

        if (listenSocket != null) {
            listenSocket.close();
        }

        if (broadcastSocket != null) {
            broadcastSocket.close();
        }

        if (scheduler != null) {
            scheduler.shutdownNow();
        }

        if (multicastLock != null && multicastLock.isHeld()) {
            multicastLock.release();
        }
    }

    private void broadcastPacket() {
        try {
            String message = createDiscoveryPacket();
            byte[] data = message.getBytes();
            InetAddress broadcastAddress = getBroadcastAddress();

            DatagramPacket packet = new DatagramPacket(
                    data,
                    data.length,
                    broadcastAddress,
                    DISCOVERY_PORT
            );

            broadcastSocket.send(packet);

            Log.d(TAG, "Broadcast sent to " + broadcastAddress.getHostAddress());
        } catch (Exception e) {
            Log.e(TAG, "failed to broadcast packet: ", e);
        }
    }

    private void startListener() {
        try {
            byte[] buffer = new byte[2048];

            while (running) {
                DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                listenSocket.receive(packet);
                String message = new String(packet.getData(), 0, packet.getLength());
                handleDiscoveryPacket(message, packet.getAddress().getHostAddress());
            }
        } catch (IOException e) {
            Log.e(TAG, "UDP listener crashed", e);
        }
    }

    private String createDiscoveryPacket() {
        try {
            JSONObject json = new JSONObject();

            json.put("type", "DISCOVERY_ANNOUNCE");
            json.put("deviceId", DeviceIdentity.getDeviceId(context));
            json.put("deviceName", DeviceIdentity.getDeviceName());
            json.put("grpcPort", 50051); // TODO: replace with xml resource

            return json.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void handleDiscoveryPacket(String message, String ip) {
        try {
            JSONObject json = new JSONObject(message);

            if (!json.getString("type").equals("DISCOVERY_ANNOUNCE"))
                return;

            String deviceId = json.getString("deviceId");

            if (deviceId.equals(DeviceIdentity.getDeviceId(context)))
                return;

            String deviceName = json.getString("deviceName");
            int port = json.getInt("grpcPort");
            Device device = new Device(deviceId, deviceName, ip, port);

            Log.d(TAG, "Packet received from " + ip + " message=" + message);

            RepositoryProvider
                    .getDeviceRepository()
                    .addOrUpdateDevice(device);
        } catch (Exception e) {
            Log.e(TAG, "Failed to receive discovery packet: ", e);
        }
    }

    private void expireDevices() {
        try {
            RepositoryProvider
                    .getDeviceRepository()
                    .removeExpiredDevices();
        } catch(Exception ignored) {}
    }
}
