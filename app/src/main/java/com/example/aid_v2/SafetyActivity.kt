package com.example.aid_v2

import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.aid_v2.databinding.ActivitySafetyBinding

class SafetyActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySafetyBinding
    // 💡 재생할 유튜브 동영상 링크
    private val YOUTUBE_URL = "https://www.youtube.com/watch?v=_s8NDJgGuag"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySafetyBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.hide()

        setupVideoPlayback()
    }

    private fun setupVideoPlayback() {
        binding.playVideoButton.setOnClickListener {
            // Intent를 사용하여 기기에 설치된 YouTube 앱을 실행합니다.
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(YOUTUBE_URL))

            // 이 Intent를 처리할 수 있는 앱이 있는지 확인 후 실행
            if (intent.resolveActivity(packageManager) != null) {
                startActivity(intent)
            } else {
                // YouTube 앱이 없으면 웹 브라우저로 링크 열기 (대체 방법)
                Toast.makeText(this, "YouTube 앱을 찾을 수 없습니다. 브라우저로 이동합니다.", Toast.LENGTH_LONG).show()
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(YOUTUBE_URL)))
            }
        }
    }
}