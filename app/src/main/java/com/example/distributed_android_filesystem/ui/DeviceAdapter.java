package com.example.distributed_android_filesystem.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.distributed_android_filesystem.R;
import com.example.distributed_android_filesystem.models.Device;

import java.util.ArrayList;
import java.util.List;

public class DeviceAdapter extends RecyclerView.Adapter<DeviceAdapter.ViewHolder> {
    private List<Device> devices = new ArrayList<>();

    public void setDevices(List<Device> newDevices) {
        devices = newDevices;
        notifyDataSetChanged();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name;
        TextView ip;

        ViewHolder(View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.deviceName);
            ip = itemView.findViewById(R.id.deviceIp);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.device_row, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Device device = devices.get(position);

        holder.name.setText(device.deviceName);
        holder.ip.setText(device.ipAddress);
    }

    @Override
    public int getItemCount() {
        return devices.size();
    }
}
