package com.example.philocv.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Google Gemini API 를 호출해 텍스트 응답을 받는 클라이언트.
 *
 * [이론] 네트워크 통신 (수업 12주차 - 18-1 스마트폰 정보/네트워크, INTERNET 퍼미션)
 *  - HttpURLConnection 으로 REST API 에 HTTPS POST 요청을 보냄.
 *  - 요청/응답 본문은 JSON 형식 → org.json 으로 직렬화/파싱.
 *  - 네트워크 작업은 메인(UI) 스레드에서 하면 NetworkOnMainThreadException 이 발생하므로
 *    코루틴의 Dispatchers.IO 에서 실행한다. (백그라운드 스레드 처리)
 *
 * 사용 전 준비:
 *  - Google AI Studio(aistudio.google.com)에서 무료 API 키 발급
 *  - 설정 화면에서 키 입력 → PrefManager 에 저장 → 여기로 전달
 */
class GeminiClient(private val apiKey: String) {

    /**
     * 프롬프트를 보내고 모델의 텍스트 응답을 반환하는 suspend 함수.
     * 네트워크/파싱 오류 시 예외를 던지므로 호출부에서 try-catch 로 처리한다.
     */
    suspend fun generate(prompt: String): String = withContext(Dispatchers.IO) {
        val endpoint =
            "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent?key=$apiKey"

        val url = URL(endpoint)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            setRequestProperty("Content-Type", "application/json")
            connectTimeout = 15_000
            readTimeout = 20_000
            doOutput = true
        }

        // 1) 요청 JSON 만들기 : { "contents": [ { "parts": [ { "text": "..." } ] } ] }
        val body = JSONObject().apply {
            put("contents", org.json.JSONArray().apply {
                put(JSONObject().apply {
                    put("parts", org.json.JSONArray().apply {
                        put(JSONObject().put("text", prompt))
                    })
                })
            })
        }.toString()

        // 2) 요청 본문 전송
        OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
            writer.write(body)
            writer.flush()
        }

        // 3) 응답 읽기
        val code = conn.responseCode
        if (code !in 200..299) {
            // errorStream can be null when the server sends no error body
            val errorBody = conn.errorStream
                ?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }
                ?: ""
            conn.disconnect()
            throw RuntimeException("Gemini API 오류 ($code): $errorBody")
        }
        val response = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
        conn.disconnect()

        // 4) 응답 JSON 파싱
        //    candidates[0].content.parts[0].text 에 결과 텍스트가 들어있음.
        parseText(response)
    }

    private fun parseText(json: String): String {
        val root = JSONObject(json)
        val candidates = root.optJSONArray("candidates")
            ?: throw RuntimeException("응답에 candidates 가 없습니다.")
        if (candidates.length() == 0) throw RuntimeException("응답이 비어 있습니다.")

        val parts = candidates.getJSONObject(0)
            .getJSONObject("content")
            .getJSONArray("parts")

        val sb = StringBuilder()
        for (i in 0 until parts.length()) {
            sb.append(parts.getJSONObject(i).optString("text", ""))
        }
        return sb.toString().trim()
    }

    companion object {
        // 모델명은 시간이 지나면 바뀔 수 있음. 동작하지 않으면 최신 모델명으로 교체.
        // (예: gemini-2.5-flash, gemini-2.5-flash-lite 등)
        private const val MODEL = "gemini-2.5-flash"
    }
}
