package com.example.aid_v2

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        // 상단 액션바(제목 표시줄) 숨기기
        supportActionBar?.hide()

        // 2초 후에 다음 Activity로 이동하는 로직 실행
        Handler(Looper.getMainLooper()).postDelayed({
            checkSetupAndNavigate()
        }, 2000) // 2000ms = 2초 로딩 시간
    }

    /**
     * 설정 완료 여부를 확인하고 다음 화면으로 이동시키는 함수
     */
    private fun checkSetupAndNavigate() {
        // SharedPreferences에서 설정 완료 상태 확인
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val isSetupComplete = prefs.getBoolean("is_setup_complete", false)

        // 다음에 시작할 Activity를 결정
        val nextActivity = if (isSetupComplete) {
            // 설정 완료: 메인 허브 (MainActivity)로 이동
            MainActivity::class.java
        } else {
            // 설정 미완료: 초기 설정 화면 (SetupActivity)로 이동
            SetupActivity::class.java
        }

        // 다음 Activity 시작
        startActivity(Intent(this, nextActivity))

        // SplashActivity는 다시 돌아올 필요가 없으므로 종료
        finish()
    }
}