package com.example.aid_v2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aid_v2.databinding.ActivitySetupBinding

class SetupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySetupBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 툴바 숨기기 (필요시)
        supportActionBar?.hide()

        setupSpinner()
        setupNextButton()
    }

    private fun setupSpinner() {
        // 드롭다운 메뉴 (Spinner)에 들어갈 배열 (방 위치)
        val rooms = arrayOf("거실", "주방", "안방", "작은방1", "작은방2", "복도/계단")

        // ArrayAdapter를 사용하여 배열을 Spinner에 연결
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            rooms
        )
        binding.roomSpinner.adapter = adapter
    }

    private fun setupNextButton() {
        binding.nextButton.setOnClickListener {
            val room = binding.roomSpinner.selectedItem.toString()
            val number = binding.phoneInput.text.toString().trim()

            // 💡💡💡 숫자 외 문자를 제거하여 저장 (하이픈, 공백 제거)
            val cleanedNumber = number.replace("[^0-9]".toRegex(), "")

            // 유효성 검사
            if (cleanedNumber.isEmpty()) {
                Toast.makeText(this, "비상 연락처를 입력해주세요.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (cleanedNumber == "119") {
                Toast.makeText(this, "119 외의 보호자 연락처를 입력해주세요.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // 1. 설정 저장
            getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).edit().apply {
                putString("device_room", room)
                putString("emergency_number", cleanedNumber)
                putBoolean("is_setup_complete", true)
                apply()
            }

            // 2. 메인 허브 화면으로 이동
            goToMainActivity()
        }
    }

    private fun goToMainActivity() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}