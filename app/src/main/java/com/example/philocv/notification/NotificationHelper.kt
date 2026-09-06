package com.example.philocv.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.philocv.MainActivity
import com.example.philocv.R

/**
 * 알림 채널을 만들고 "오늘의 질문" 알림을 띄우는 헬퍼.
 *
 * [이론] Notification (수업 7주차 - 10-5 알림 띄우기)
 *  - API 26(Oreo)부터는 NotificationChannel 을 먼저 만들어야 알림을 띄울 수 있음.
 *  - NotificationCompat.Builder 로 알림 내용을 구성.
 *  - 알림 터치 시 동작은 PendingIntent 로 지정 (MainActivity 실행).
 *  - API 33(TIRAMISU)부터는 POST_NOTIFICATIONS 런타임 퍼미션이 필요 (6주차 퍼미션).
 */
object NotificationHelper {

    private const val CHANNEL_ID = "philocv_daily"
    private const val CHANNEL_NAME = "오늘의 질문"
    const val NOTI_ID = 1001

    /** 알림 채널 생성. 앱 시작 시 1회 호출하면 충분(중복 생성해도 무해). */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "매일 정해진 시각에 철학적 질문을 알려드립니다."
                enableVibration(true)
            }
            val manager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    /** 실제 알림을 화면에 표시. */
    fun showDailyQuestion(context: Context, questionText: String) {
        // 알림 터치 → 앱 열기
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingFlags =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
            else
                PendingIntent.FLAG_UPDATE_CURRENT
        val pendingIntent = PendingIntent.getActivity(context, 0, intent, pendingFlags)

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle("오늘의 질문이 도착했어요 ✨")
            .setContentText(questionText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(questionText))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        val manager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // API 33+ 에서 퍼미션이 없으면 notify 가 무시됨 → 호출부에서 퍼미션을 먼저 요청.
        manager.notify(NOTI_ID, notification)
    }
}
