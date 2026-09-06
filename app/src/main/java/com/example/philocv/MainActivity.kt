package com.example.philocv

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import com.example.philocv.databinding.ActivityMainBinding
import com.example.philocv.notification.AlarmScheduler
import com.example.philocv.notification.NotificationHelper
import com.example.philocv.settings.SettingsActivity
import com.example.philocv.ui.ViewPagerAdapter
import com.example.philocv.util.PrefManager
import com.google.android.material.tabs.TabLayoutMediator

/**
 * 앱의 메인 화면. 3개 탭(홈/기록/나의 철학)을 ViewPager2 + TabLayout 으로 구성.
 *
 * 사용 수업 기술:
 *  - Activity (2주차)
 *  - 뷰페이저2 + 탭 (8주차)
 *  - 퍼미션 런타임 요청 (6주차) : POST_NOTIFICATIONS (Android 13+)
 *  - 알림 채널 생성 (7주차)
 *  - AlarmManager 알람 예약 (10주차)
 *  - 옵션 메뉴 + 명시적 인텐트 (9주차) : 설정 화면 이동
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // 알림 퍼미션 요청 런처 (6주차 - ActivityResultLauncher)
    private val notiPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* 결과는 별도 처리 안 함 */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // targetSdk 35+ 에서는 edge-to-edge 가 강제됨 → 전통적 동작(시스템바 아래에 콘텐츠 배치)으로 복원
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupTabs()

        // 알림 채널 생성 + 권한 요청 + 알람 예약
        NotificationHelper.createChannel(this)
        requestNotificationPermissionIfNeeded()
        scheduleDailyAlarm()
    }

    private fun setupTabs() {
        binding.viewPager.adapter = ViewPagerAdapter(this)

        val titles = listOf(
            getString(R.string.tab_home),
            getString(R.string.tab_history),
            getString(R.string.tab_summary)
        )
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = titles[position]
        }.attach()
    }

    /** Android 13(TIRAMISU)+ 에서는 알림을 띄우려면 런타임 퍼미션이 필요. */
    private fun requestNotificationPermissionIfNeeded() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notiPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    /** 저장된 알림 시각으로 매일 반복 알람을 예약. */
    private fun scheduleDailyAlarm() {
        val prefs = PrefManager(this)
        AlarmScheduler.schedule(this, prefs.notifyHour, prefs.notifyMinute)
    }

    // ---- 옵션 메뉴 (설정) ----
    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return if (item.itemId == R.id.action_settings) {
            startActivity(Intent(this, SettingsActivity::class.java))
            true
        } else {
            super.onOptionsItemSelected(item)
        }
    }
}
