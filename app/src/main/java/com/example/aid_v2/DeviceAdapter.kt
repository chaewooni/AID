package com.example.aid_v2

import android.annotation.SuppressLint
import android.bluetooth.BluetoothDevice
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class DeviceAdapter(
    private val devices: MutableList<BluetoothDevice>,
    private val clickListener: (BluetoothDevice) -> Unit
) : RecyclerView.Adapter<DeviceAdapter.DeviceViewHolder>() {

    class DeviceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val nameTextView: TextView = view.findViewById(R.id.deviceName)
        val addressTextView: TextView = view.findViewById(R.id.deviceAddress)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DeviceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.device_item, parent, false)
        return DeviceViewHolder(view)
    }

    @SuppressLint("MissingPermission")
    override fun onBindViewHolder(holder: DeviceViewHolder, position: Int) {
        val device = devices[position]
        holder.nameTextView.text = device.name ?: "Unknown Device"
        holder.addressTextView.text = device.address
        holder.itemView.setOnClickListener {
            clickListener(device)
        }
    }

    override fun getItemCount() = devices.size

    // ★ 수정: clear/addAll 제거, 갱신 알림만 수행
    fun updateDevices(newDevices: List<BluetoothDevice>) {
        notifyDataSetChanged()
    }
}
