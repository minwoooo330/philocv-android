package com.example.philocv.settings

import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.philocv.R
import com.example.philocv.databinding.ActivitySettingsBinding
import com.example.philocv.notification.AlarmScheduler
import com.example.philocv.util.PrefManager
import java.util.Locale

/**
 * 설정 화면: 닉네임, 알림 시각, Gemini API 키를 SharedPreferences 에 저장.
 * 저장 시 AlarmManager 로 알림 시각을 다시 예약한다.
 *
 * 사용 수업 기술:
 *  - Activity (2주차)
 *  - 뷰 이벤트 (5주차) : 버튼 클릭, TimePickerDialog
 *  - SharedPreferences (12주차) : 설정 저장/조회
 *  - AlarmManager (10주차) : 알림 시각 재예약
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var prefs: PrefManager

    private var hour = 21
    private var minute = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = getString(R.string.settings_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        prefs = PrefManager(this)

        // 기존 설정 값 불러오기
        binding.etNickname.setText(prefs.nickname)
        binding.etApiKey.setText(prefs.apiKey)
        hour = prefs.notifyHour
        minute = prefs.notifyMinute
        updateTimeText()

        // 시각 선택
        binding.btnPickTime.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                hour = h
                minute = m
                updateTimeText()
            }, hour, minute, true).show()
        }

        // 저장
        binding.btnSaveSettings.setOnClickListener { save() }
    }

    private fun save() {
        prefs.nickname = binding.etNickname.text.toString().trim().ifEmpty { "사용자" }
        prefs.apiKey = binding.etApiKey.text.toString().trim()
        prefs.notifyHour = hour
        prefs.notifyMinute = minute

        // 알림 시각 재예약
        AlarmScheduler.schedule(this, hour, minute)

        Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show()
        finish()
    }

    private fun updateTimeText() {
        binding.tvTime.text = String.format(Locale.getDefault(), "%02d : %02d", hour, minute)
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}
