package com.example.aid_v2

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aid_v2.databinding.ActivityControlBinding
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("MissingPermission")
class ControlActivity : AppCompatActivity() {

    private lateinit var binding: ActivityControlBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityControlBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val address = intent.getStringExtra("device_address")
        if (address != null && !BleManager.isConnected) {
            BleManager.connect(this, address)
        }
        BleManager.onConnectionChanged = { connected ->
            if (connected) {
                binding.connectionInfo.text = "Device: ${BleManager.connectedDeviceName} (Connected)"
                binding.realtimeStatus.text = "상태: 정상 (화재 미감지)"
                binding.realtimeStatus.setTextColor(0xFF4CAF50.toInt())
                logMessage("BLE 연결 성공")
            } else {
                logMessage("BLE 연결 끊김")
                Toast.makeText(this, "BLE 연결이 끊어졌습니다.", Toast.LENGTH_SHORT).show()
                finish() // 연결 끊기면 화면 종료
            }
        }
        BleManager.onDataReceived = { data ->
            handleReceivedData(data)
        }
        // 이미 연결된 상태면 UI 업데이트
        if (BleManager.isConnected) {
            binding.connectionInfo.text = "Device: ${BleManager.connectedDeviceName} (Connected)"
            binding.realtimeStatus.text = "상태: 정상 (화재 미감지)"
            binding.realtimeStatus.setTextColor(0xFF4CAF50.toInt())
        }
        setupListeners()
    }

    private fun setupListeners() {
        binding.pumpOnButton.setOnClickListener {
            if (BleManager.sendCommand("PUMP_ON")) logMessage("명령 송신 성공: PUMP_ON")
            else logMessage("명령 송신 실패")
        }
        binding.pumpOffButton.setOnClickListener {
            if (BleManager.sendCommand("PUMP_OFF")) logMessage("명령 송신 성공: PUMP_OFF")
            else logMessage("명령 송신 실패")
        }
        binding.btnCall119.setOnClickListener {
            callPhoneNumber("119")
        }
        binding.btnCallCustom.setOnClickListener {
            val prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE)
            callPhoneNumber(prefs.getString("emergency_number", "119"))
        }
    }

    private fun handleReceivedData(data: String) {
        logMessage("수신 데이터: $data")
        if (data == "FIRE_DETECTED") {
            binding.realtimeStatus.text = "🚨🚨 화재 감지! 자동 소화 작동 🚨🚨"
            binding.realtimeStatus.setTextColor(0xFFFF5722.toInt())
        }
    }

    private fun logMessage(message: String) {
        val currentLog = binding.logTextView.text.toString()
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        binding.logTextView.text = "$currentLog\n[$timestamp] $message"
    }

    private fun callPhoneNumber(phoneNumber: String?) {
        val dialIntent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:$phoneNumber")
        }
        try { startActivity(dialIntent) }
        catch (e: Exception) {
            Toast.makeText(this, "전화 걸기 실패", Toast.LENGTH_SHORT).show()
        }
    }

    // ★ onDestroy에서 연결 끊지 않음(콜백만 해제)
    override fun onDestroy() {
        super.onDestroy()
        BleManager.onConnectionChanged = null
        BleManager.onDataReceived = null
    }
}

