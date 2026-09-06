package com.example.philocv.util

import android.content.Context

/**
 * 사용자 설정(닉네임, 알림 시각)을 SharedPreferences 에 저장/조회.
 *
 * [이론] SharedPreferences (수업 12주차 - 17-3 공유된 프리퍼런스에 보관하기)
 *  - 데이터를 키-값(key-value) 형태로 저장하는 경량 저장소.
 *  - Context.getSharedPreferences(name, mode) 로 객체를 얻음.
 *  - 저장은 edit() 으로 Editor 를 얻어 putString/putInt 후 apply().
 *  - 조회는 getString/getInt(key, 기본값).
 */
class PrefManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    /** 닉네임 (기본값: "사용자") */
    var nickname: String
        get() = prefs.getString(KEY_NICKNAME, "사용자") ?: "사용자"
        set(value) {
            prefs.edit().putString(KEY_NICKNAME, value).apply()
        }

    /** 알림 시각 - 시 (0~23, 기본값 21시) */
    var notifyHour: Int
        get() = prefs.getInt(KEY_HOUR, 21)
        set(value) {
            prefs.edit().putInt(KEY_HOUR, value).apply()
        }

    /** 알림 시각 - 분 (0~59, 기본값 0분) */
    var notifyMinute: Int
        get() = prefs.getInt(KEY_MINUTE, 0)
        set(value) {
            prefs.edit().putInt(KEY_MINUTE, value).apply()
        }

    /** Gemini API 키 (사용자가 설정 화면에서 직접 입력) */
    var apiKey: String
        get() = prefs.getString(KEY_API, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_API, value).apply()
        }

    companion object {
        private const val PREF_NAME = "philocv_prefs"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_HOUR = "notify_hour"
        private const val KEY_MINUTE = "notify_minute"
        private const val KEY_API = "gemini_api_key"
    }
}
