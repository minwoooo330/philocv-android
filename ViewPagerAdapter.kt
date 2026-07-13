package com.example.philocv.data

/**
 * 사용자가 작성한 답변 한 개를 표현하는 데이터 클래스.
 * SQLite 의 answers 테이블 한 행(row)에 대응됨.
 *
 * @property id            DB 기본키 (_id). 새로 만들 땐 0.
 * @property questionId    답변한 질문의 번호
 * @property questionText  답변 당시의 질문 문장 (질문 은행이 바뀌어도 기록 보존)
 * @property answerText    사용자가 입력한 답변
 * @property dayKey        작성 날짜 키 "yyyy-MM-dd" (하루 1회 답변 체크에 사용)
 * @property createdAt     작성 시각 (System.currentTimeMillis)
 */
data class Answer(
    val id: Long = 0,
    val questionId: Int,
    val questionText: String,
    val answerText: String,
    val dayKey: String,
    val createdAt: Long
)
