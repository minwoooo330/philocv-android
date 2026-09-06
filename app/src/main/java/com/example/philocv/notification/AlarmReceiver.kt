package com.example.philocv.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.philocv.data.QuestionBank

/**
 * AlarmManager 가 정해진 시각에 보내는 방송을 수신하여 "오늘의 질문" 알림을 띄우는 리시버.
 *
 * [이론] 브로드캐스트 리시버 (수업 2주차 컴포넌트 소개 / 9주차 인텐트)
 *  - BroadcastReceiver 를 상속하고 onReceive() 를 재정의.
 *  - 매니페스트에 <receiver> 로 등록되어, AlarmManager 의 PendingIntent 가 도달하면 실행됨.
 *  - 여기서 NotificationHelper 를 호출해 알림을 발행한다. (7주차 알림과 연결)
 */
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val question = QuestionBank.questionForToday()
        NotificationHelper.createChannel(context)
        NotificationHelper.showDailyQuestion(context, question.text)
    }
}
