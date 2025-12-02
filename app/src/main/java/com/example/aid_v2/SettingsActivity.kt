package com.example.aid_v2

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aid_v2.databinding.ActivitySettingsBinding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 툴바 숨기기 (필요시)
        supportActionBar?.hide()

        loadCurrentSettings()
        setupSaveButton()
    }

    /**
     * 현재 저장된 사용자 지정 비상 연락처 정보를 불러와 UI에 표시합니다.
     */
    private fun loadCurrentSettings() {
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)

        // SetupActivity에서 저장된 "emergency_number"를 불러옵니다.
        // getString의 두 번째 인수가 빈 문자열이므로 null이 아님이 보장됩니다.
        val currentNumber = prefs.getString("emergency_number", "") // String? 타입

        // 💡 오류 해결: Non-null assertion (!!)을 사용하여 String으로 처리
        binding.currentCustomNumber.text = currentNumber!!.ifEmpty { "미설정" }

        // 2. 새로운 번호를 입력할 EditText에 현재 번호를 미리 채워줍니다.
        binding.newPhoneInput.setText(currentNumber) // 여기서도 currentNumber가 String이므로 오류 해결
    }

    /**
     * '비상 연락처 변경 완료' 버튼 클릭 리스너를 설정합니다.
     */
    private fun setupSaveButton() {
        binding.saveButton.setOnClickListener {
            val newNumber = binding.newPhoneInput.text.toString().trim()

            // 💡 숫자 외 문자를 제거하여 안전하게 처리
            val cleanedNumber = newNumber.replace("[^0-9]".toRegex(), "")

            if (cleanedNumber.isEmpty()) {
                Toast.makeText(this, "유효한 비상 연락처를 입력해주세요.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (cleanedNumber == "119") {
                Toast.makeText(this, "119는 고정 신고 번호입니다. 보호자 연락처를 입력해주세요.", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            // SharedPreferences에 새로운 번호 저장
            getSharedPreferences("AppPrefs", Context.MODE_PRIVATE).edit().apply {
                putString("emergency_number", cleanedNumber)
                apply()
            }

            Toast.makeText(this, "비상 연락처가 $cleanedNumber (으)로 변경되었습니다.", Toast.LENGTH_LONG).show()
            finish()
        }
    }
}