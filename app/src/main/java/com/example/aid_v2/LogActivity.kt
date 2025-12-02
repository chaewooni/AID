package com.example.aid_v2

import android.content.Context
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.example.aid_v2.databinding.ActivityLogBinding

class LogActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLogBinding
    // private lateinit var logAdapter: LogAdapter // TODO: 로그 어댑터 필요

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLogBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. SetupActivity에서 저장된 방 위치 정보 불러오기
        val prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE)
        val roomLocation = prefs.getString("device_room", "미설정")

        binding.logInfo.text = "장치: AID System | 위치: $roomLocation"

        // 2. TODO: RecyclerView 설정
        // setupLogRecyclerView()

        // 3. TODO: Log 데이터를 파일/DB에서 불러와 LogAdapter에 전달하는 로직 추가
    }

    // private fun setupLogRecyclerView() {
    //     logAdapter = LogAdapter(mutableListOf())
    //     binding.logRecyclerView.apply {
    //         layoutManager = LinearLayoutManager(this@LogActivity)
    //         adapter = logAdapter
    //     }
    // }
}