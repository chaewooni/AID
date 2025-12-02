package com.example.aid_v2

import android.Manifest
import android.annotation.SuppressLint
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aid_v2.databinding.ActivityMainBinding

@SuppressLint("MissingPermission")
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val REQUEST_PERMISSIONS = 100

    // 색상 상수
    private val FIRE_RED = 0xFFFF5722.toInt()
    private val CONNECTED_GREEN = 0xFF4CAF50.toInt()
    private val SMOKY_GLASS = 0xFF2C2C2C.toInt()
    private val DISABLED_GRAY = 0xFF1C1C1C.toInt()
    private val WHITE = 0xFFFFFFFF.toInt()
    private val GRAY = 0xFF555555.toInt()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()
        requestBluetoothPermissions()
    }

    override fun onResume() {
        super.onResume()
        updateUIBasedOnConnection()
        setupListeners()
    }

    private fun setupListeners() {
        binding.scanButton.setOnClickListener {
            startActivity(Intent(this, ScanActivity::class.java))
        }

        binding.statusCard.setOnClickListener {
            val targetActivity = if (BleManager.isConnected) ControlActivity::class.java else ScanActivity::class.java
            startActivity(Intent(this, targetActivity))
        }

        binding.controlCardButton.setOnClickListener {
            if (BleManager.isConnected) {
                startActivity(Intent(this, ControlActivity::class.java))
            } else {
                Toast.makeText(this, "장치 연결 후 이용 가능합니다.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.safetyCardButton.setOnClickListener {
            startActivity(Intent(this, SafetyActivity::class.java))
        }

        binding.footerImageTape.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
    }

    private fun updateUIBasedOnConnection() {
        if (BleManager.isConnected) {
            binding.statusTextView.text = "SYSTEM ONLINE: ${BleManager.connectedDeviceName.orEmpty()}"
            binding.statusTextView.setTextColor(CONNECTED_GREEN)

            binding.controlCardButton.isEnabled = true
            binding.controlCardButton.setCardBackgroundColor(SMOKY_GLASS)
            binding.controlButton.setTextColor(WHITE)
        } else {
            binding.statusTextView.text = "DANGER: Disconnected"
            binding.statusTextView.setTextColor(FIRE_RED)

            binding.controlCardButton.isEnabled = false
            binding.controlCardButton.setCardBackgroundColor(DISABLED_GRAY)
            binding.controlButton.setTextColor(GRAY)
        }
    }

    private fun requestBluetoothPermissions() {
        val permissionsToRequest = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_SCAN)
            }
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED) {
                permissionsToRequest.add(Manifest.permission.BLUETOOTH_CONNECT)
            }
        }

        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            permissionsToRequest.add(Manifest.permission.ACCESS_FINE_LOCATION)
        }

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissions(permissionsToRequest.toTypedArray(), REQUEST_PERMISSIONS)
        }
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (grantResults.any { it != PackageManager.PERMISSION_GRANTED }) {
                Toast.makeText(this, "권한이 거부되어 블루투스 통신을 할 수 없습니다.", Toast.LENGTH_LONG).show()
            }
        }
    }
}