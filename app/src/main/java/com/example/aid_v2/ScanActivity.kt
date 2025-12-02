package com.example.aid_v2

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.aid_v2.databinding.ActivityScanBinding

@SuppressLint("MissingPermission")
class ScanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityScanBinding
    private val TAG = "AID_BLE_SCAN"
    private val REQUEST_ENABLE_BT = 1

    // BLE 관련 변수
    private var bluetoothAdapter: BluetoothAdapter? = null
    private var bluetoothLeScanner: android.bluetooth.le.BluetoothLeScanner? = null

    // 장치 목록 (BluetoothDevice 객체 저장)
    private val deviceList: MutableList<BluetoothDevice> = mutableListOf()
    private val deviceAddresses: MutableSet<String> = mutableSetOf()
    private lateinit var deviceAdapter: DeviceAdapter
    private var isScanning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityScanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter()
        bluetoothLeScanner = bluetoothAdapter?.bluetoothLeScanner

        if (bluetoothAdapter == null || bluetoothLeScanner == null) {
            Toast.makeText(this, "BLE를 지원하지 않는 기기입니다.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        // Bluetooth 활성화 상태 체크 및 요청
        if (bluetoothAdapter?.isEnabled == false) {
            val enableBtIntent = Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE)
            startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT)
            return
        }

        // GPS 활성화 안내
        if (!isLocationEnabled()) {
            Toast.makeText(this, "🚨 GPS(위치 서비스)를 켜야 BLE 장치 검색이 가능합니다.", Toast.LENGTH_LONG).show()
        }

        setupRecyclerView()
        setupListeners()
        startScan()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_ENABLE_BT) {
            if (resultCode == RESULT_OK) {
                setupRecyclerView()
                setupListeners()
                startScan()
            } else {
                Toast.makeText(this, "블루투스를 켜야 장치 검색이 가능합니다.", Toast.LENGTH_LONG).show()
                finish()
            }
        }
    }

    // =======================================================
    // A. BLE 스캔 콜백
    // =======================================================
    private val leScanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            super.onScanResult(callbackType, result)
            val device = result.device
            val address = device.address
            val name = device.name ?: ""

            // 장치 주소를 기준으로 중복 검사 + 이름 필터링 (ESP32 또는 FIRE_AID 포함)
            if (!deviceAddresses.contains(address) &&
                (name.contains("ESP32", ignoreCase = true) || name.contains("FIRE_AID", ignoreCase = true))) {

                deviceList.add(device)
                deviceAddresses.add(address)

                Handler(Looper.getMainLooper()).post {
                    deviceAdapter.updateDevices(deviceList)
                    Log.d(TAG, "Found BLE device: $name ($address)")
                }
            }
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>?) {
            super.onBatchScanResults(results)
        }

        override fun onScanFailed(errorCode: Int) {
            super.onScanFailed(errorCode)
            Handler(Looper.getMainLooper()).post {
                Toast.makeText(this@ScanActivity, "스캔 실패: $errorCode", Toast.LENGTH_SHORT).show()
            }
            stopScan()
        }
    }

    // =======================================================
    // B. 스캔 시작 및 중지 로직 (필터 없이 스캔)
    // =======================================================
    private fun startScan() {
        if (isScanning) return

        deviceList.clear()
        deviceAddresses.clear()
        deviceAdapter.updateDevices(deviceList)

        binding.scanButton.text = "장치 검색 중..."
        isScanning = true

        val scanSettings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()

        // ★ 필터 없이 스캔 (null 전달)
        bluetoothLeScanner?.startScan(null, scanSettings, leScanCallback)

        // 10초 후 스캔 자동 중지
        Handler(Looper.getMainLooper()).postDelayed({
            if (isScanning) {
                stopScan()
                Toast.makeText(this, "자동 검색 종료", Toast.LENGTH_SHORT).show()
            }
        }, 10000)
    }

    private fun stopScan() {
        if (!isScanning) return
        bluetoothLeScanner?.stopScan(leScanCallback)
        isScanning = false
        binding.scanButton.text = "다시 검색 시작"
    }

    // =======================================================
    // C. 연결 시도 로직 (GATT 연결)
    // =======================================================
    private fun connectToDevice(device: BluetoothDevice) {
        stopScan()
        Toast.makeText(this, "${device.name ?: device.address}에 연결 시도...", Toast.LENGTH_SHORT).show()

        val intent = Intent(this, ControlActivity::class.java).apply {
            putExtra("device_address", device.address)
        }
        startActivity(intent)
        finish()
    }

    // =======================================================
    // D. 기타 설정 및 유틸리티
    // =======================================================
    private fun setupRecyclerView() {
        deviceAdapter = DeviceAdapter(deviceList) { device ->
            connectToDevice(device)
        }
        binding.deviceRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@ScanActivity)
            adapter = deviceAdapter
        }
    }

    private fun setupListeners() {
        binding.scanButton.setOnClickListener {
            startScan()
        }
    }

    private fun isLocationEnabled(): Boolean {
        val locationManager = getSystemService(Context.LOCATION_SERVICE) as android.location.LocationManager
        return locationManager.isProviderEnabled(android.location.LocationManager.GPS_PROVIDER) ||
                locationManager.isProviderEnabled(android.location.LocationManager.NETWORK_PROVIDER)
    }

    private fun saveConnectionState(isConnected: Boolean, address: String?) {
        getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).edit().apply {
            putBoolean("is_connected", isConnected)
            if (isConnected && address != null) {
                putString("connected_device_address", address)
            } else {
                remove("connected_device_address")
            }
            apply()
        }
    }

    override fun onPause() {
        super.onPause()
        stopScan()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopScan()
    }
}
