package com.example.aid_v2

import android.annotation.SuppressLint
import android.bluetooth.*
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.Log
import java.util.*

@SuppressLint("MissingPermission")
object BleManager {

    private val TAG = "AID_BLE_MANAGER"

    var bluetoothGatt: BluetoothGatt? = null
    var rxCharacteristic: BluetoothGattCharacteristic? = null
    var txCharacteristic: BluetoothGattCharacteristic? = null

    var isConnected = false
    var connectedDeviceName: String? = null

    // 콜백 리스너 (ControlActivity에서 등록)
    var onDataReceived: ((String) -> Unit)? = null
    var onConnectionChanged: ((Boolean) -> Unit)? = null

    // GATT UUID
    private val SERVICE_UUID: UUID = UUID.fromString("4fafc201-1fb5-459e-8fcc-c5c9c331914b")
    private val CHAR_UUID_RX: UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a8")
    private val CHAR_UUID_TX: UUID = UUID.fromString("beb5483e-36e1-4688-b7f5-ea07361b26a7")

    private val gattCallback = object : BluetoothGattCallback() {

        override fun onConnectionStateChange(gatt: BluetoothGatt?, status: Int, newState: Int) {
            if (newState == BluetoothProfile.STATE_CONNECTED) {
                isConnected = true
                connectedDeviceName = gatt?.device?.name
                Log.d(TAG, "GATT 연결됨")
                gatt?.discoverServices()
                Handler(Looper.getMainLooper()).post {
                    onConnectionChanged?.invoke(true)
                }
            } else if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                isConnected = false
                connectedDeviceName = null
                Log.d(TAG, "GATT 연결 끊김")
                Handler(Looper.getMainLooper()).post {
                    onConnectionChanged?.invoke(false)
                }
            }
        }

        override fun onServicesDiscovered(gatt: BluetoothGatt?, status: Int) {
            if (status == BluetoothGatt.GATT_SUCCESS) {
                val service = gatt?.getService(SERVICE_UUID)
                if (service != null) {
                    rxCharacteristic = service.getCharacteristic(CHAR_UUID_RX)
                    txCharacteristic = service.getCharacteristic(CHAR_UUID_TX)

                    // TX Notify 활성화
                    txCharacteristic?.let { tx ->
                        gatt.setCharacteristicNotification(tx, true)
                        val descriptor = tx.getDescriptor(
                            UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")
                        )
                        descriptor?.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE)
                        gatt.writeDescriptor(descriptor)
                    }
                    Log.d(TAG, "서비스 및 Characteristic 설정 완료")
                }
            }
        }

        override fun onCharacteristicChanged(gatt: BluetoothGatt?, characteristic: BluetoothGattCharacteristic?) {
            if (characteristic?.uuid == CHAR_UUID_TX) {
                val data = characteristic.value.toString(Charsets.UTF_8)
                Handler(Looper.getMainLooper()).post {
                    onDataReceived?.invoke(data)
                }
            }
        }
    }

    fun connect(context: Context, address: String) {
        val adapter = BluetoothAdapter.getDefaultAdapter()
        val device = adapter?.getRemoteDevice(address)
        device?.let {
            bluetoothGatt = it.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        }
    }

    fun sendCommand(command: String): Boolean {
        val charRx = rxCharacteristic ?: return false
        val gatt = bluetoothGatt ?: return false

        charRx.value = command.toByteArray(Charsets.UTF_8)
        charRx.writeType = BluetoothGattCharacteristic.WRITE_TYPE_NO_RESPONSE
        return gatt.writeCharacteristic(charRx)
    }

    fun disconnect() {
        bluetoothGatt?.close()
        bluetoothGatt = null
        rxCharacteristic = null
        txCharacteristic = null
        isConnected = false
        connectedDeviceName = null
    }
}


