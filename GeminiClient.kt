<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <!-- 네트워크 통신 (Gemini API) - 6주차 퍼미션 -->
    <uses-permission android:name="android.permission.INTERNET" />
    <!-- 알림 권한 (Android 13+) - 6주차 퍼미션 / 7주차 알림 -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />

    <application
        android:allowBackup="true"
        android:icon="@drawable/ic_notification"
        android:label="@string/app_name"
        android:roundIcon="@drawable/ic_notification"
        android:supportsRtl="true"
        android:theme="@style/Theme.PhiloCV">

        <!-- 메인 화면 (런처) -->
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:windowSoftInputMode="adjustResize">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>

        <!-- 답변 상세 -->
        <activity
            android:name=".detail.AnswerDetailActivity"
            android:exported="false" />

        <!-- 설정 -->
        <activity
            android:name=".settings.SettingsActivity"
            android:exported="false"
            android:windowSoftInputMode="adjustResize" />

        <!-- 알람 수신 리시버 (매일 알림) - 9주차 컴포넌트 -->
        <receiver
            android:name=".notification.AlarmReceiver"
            android:exported="false" />

        <!-- 알림 "바로 답변하기"(RemoteInput) 수신 리시버 - 7주차 알림 / 9주차 컴포넌트 -->
        <receiver
            android:name=".notification.ReplyReceiver"
            android:exported="false" />

    </application>

</manifest>
