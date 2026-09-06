package com.example.philocv.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import java.util.Calendar

/**
 * 매일 지정된 시각에 알림이 울리도록 AlarmManager 로 반복 알람을 예약.
 *
 * [이론] AlarmManager + 백그라운드 동작 (수업 10주차 - 15장 서비스/백그라운드)
 *  - AlarmManager 는 앱이 실행 중이 아니어도 정해진 시각에 PendingIntent 를 실행시켜 줌.
 *  - setInexactRepeating + INTERVAL_DAY 로 하루 주기 반복 알람을 건다.
 *    (정확 알람과 달리 특별한 권한이 필요 없어 데모에 적합)
 *  - PendingIntent 의 대상은 AlarmReceiver(브로드캐스트 리시버).
 */
object AlarmScheduler {

    private const val REQUEST_CODE = 2001

    /** 매일 hour:minute 에 반복되는 알람을 예약(기존 알람은 갱신). */
    fun schedule(context: Context, hour: Int, minute: Int) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = buildPendingIntent(context)

        // 오늘 hour:minute 시각 계산. 이미 지났으면 내일로.
        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }

        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            pendingIntent
        )
    }

    /** 예약된 알람 취소. */
    fun cancel(context: Context) {
        val alarmManager =
            context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(buildPendingIntent(context))
    }

    private fun buildPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java)
        val flags =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        return PendingIntent.getBroadcast(context, REQUEST_CODE, intent, flags)
    }
}
