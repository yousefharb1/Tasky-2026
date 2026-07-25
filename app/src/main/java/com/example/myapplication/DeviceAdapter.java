package com.example.myapplication;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DeviceAdapter
        extends RecyclerView.Adapter<
        DeviceAdapter.DeviceViewHolder> {

    private ArrayList<Device> deviceList;

    private final OnDeviceClickListener listener;

    public interface OnDeviceClickListener {

        void onDeviceClick(Device device);

        void onDeleteClick(Device device);
    }

    public DeviceAdapter(
            ArrayList<Device> deviceList,
            OnDeviceClickListener listener
    ) {
        this.deviceList =deviceList == null? new ArrayList<>() : deviceList; this.listener = listener;
    }

    @NonNull
    @Override
    public DeviceViewHolder onCreateViewHolder(  @NonNull ViewGroup parent,  int viewType
    ) {
        View view =
                LayoutInflater
                        .from(parent.getContext()).inflate( R.layout.item_device,parent,false);
          return new DeviceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DeviceViewHolder holder, int position
    ) {Device device =deviceList.get(position);

        holder.tvName.setText(
                safeText(
                        device.getName(),
                        "Unnamed Device"       )
        );

        holder.tvCategory.setText(
                safeText(
                        device.getCategory(),
                        "Other"
                )
        );

        String brand =
                safeText(
                        device.getBrand(),
                        "Unknown Brand"
                );

        String model =
                safeText(
                        device.getModel(),"");

        if (model.isEmpty()) {
            holder.tvBrandModel.setText(brand);
        } else {
            holder.tvBrandModel.setText(brand + " • " + model);
        }

        holder.tvStatus.setText(safeText(device.getStatus(),"Working Well")
        );

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {listener.onDeviceClick(device);}
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(device); }}
        )
        ;
    }

    @Override
    public int getItemCount() {return deviceList.size();}

    public void updateList(ArrayList<Device> newList
    ) {
        deviceList = newList == null ? new ArrayList<>(): newList;notifyDataSetChanged();}

    private String safeText(
            String value,
            String defaultValue
    ) {
        if (value == null|| value.trim().isEmpty()) { return defaultValue; }return value.trim();}

    public static class DeviceViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvName;
        private final TextView tvStatus;
        private final TextView tvCategory;
        private final TextView tvBrandModel;
        private final Button btnDelete;

        public DeviceViewHolder(@NonNull View itemView) {super(itemView);

            tvName =itemView.findViewById(R.id.tvItemDeviceName);

            tvStatus =itemView.findViewById(R.id.tvItemDeviceStatus);

            tvCategory =itemView.findViewById(R.id.tvItemDeviceCategory);

            tvBrandModel =itemView.findViewById(R.id.tvItemDeviceBrandModel);

            btnDelete =itemView.findViewById(R.id.btnItemDeviceDelete);
        }
    }
}