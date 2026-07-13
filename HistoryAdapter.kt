package com.example.philocv.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * 답변 데이터를 SQLite 에 저장/조회하는 헬퍼.
 *
 * [이론] SQLite + SQLiteOpenHelper (수업 11주차 - 17-1 데이터베이스에 보관하기)
 *  - 안드로이드 기본 내장 DBMS 인 SQLite 를 사용.
 *  - SQLiteOpenHelper(추상 클래스)를 상속해 onCreate()/onUpgrade() 를 재정의하면
 *    DB 생성과 버전 관리를 구조적으로 처리할 수 있음.
 *  - writableDatabase / readableDatabase 로 SQLiteDatabase 객체를 얻어 쿼리 실행.
 */
class DBHelper(context: Context) :
    SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        // answers 테이블 생성
        db.execSQL(
            """
            CREATE TABLE $TABLE (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_QID INTEGER NOT NULL,
                $COL_QTEXT TEXT NOT NULL,
                $COL_ATEXT TEXT NOT NULL,
                $COL_DAYKEY TEXT NOT NULL,
                $COL_CREATED INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 데모 단계에서는 단순히 테이블을 다시 만든다. (실서비스라면 마이그레이션 필요)
        db.execSQL("DROP TABLE IF EXISTS $TABLE")
        onCreate(db)
    }

    /** 답변 1건 저장. 저장된 행의 _id 를 반환. */
    fun insertAnswer(answer: Answer): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_QID, answer.questionId)
            put(COL_QTEXT, answer.questionText)
            put(COL_ATEXT, answer.answerText)
            put(COL_DAYKEY, answer.dayKey)
            put(COL_CREATED, answer.createdAt)
        }
        return db.insert(TABLE, null, values)
    }

    /** 모든 답변을 최신순으로 반환. (히스토리 화면용) */
    fun getAllAnswers(): List<Answer> {
        val list = mutableListOf<Answer>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE, null, null, null, null, null,
            "$COL_CREATED DESC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(cursorToAnswer(c))
            }
        }
        return list
    }

    /**
     * 오늘(자정 0시 이후) 작성된 답변 목록을 반환.
     * 8개 영역 타일에서 "오늘 이 영역에 답했는지" 판단할 때 사용.
     */
    fun getAnswersToday(): List<Answer> {
        // 오늘 0시 0분 0초의 밀리초 계산
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val todayStart = cal.timeInMillis

        val list = mutableListOf<Answer>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE, null, "$COL_CREATED >= ?", arrayOf(todayStart.toString()),
            null, null, "$COL_CREATED DESC"
        )
        cursor.use { c ->
            while (c.moveToNext()) {
                list.add(cursorToAnswer(c))
            }
        }
        return list
    }

    /** 특정 날짜(dayKey)에 작성한 답변을 반환. 오늘 답변했는지 확인할 때 사용. */
    fun getAnswerByDay(dayKey: String): Answer? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE, null, "$COL_DAYKEY = ?", arrayOf(dayKey),
            null, null, "$COL_CREATED DESC", "1"
        )
        cursor.use { c ->
            return if (c.moveToFirst()) cursorToAnswer(c) else null
        }
    }

    /** _id 로 답변 1건 조회. (상세 화면용) */
    fun getAnswerById(id: Long): Answer? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE, null, "$COL_ID = ?", arrayOf(id.toString()),
            null, null, null, "1"
        )
        cursor.use { c ->
            return if (c.moveToFirst()) cursorToAnswer(c) else null
        }
    }

    /** 저장된 전체 답변 개수. (요약 분석 가능 여부 판단용) */
    fun getAnswerCount(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(*) FROM $TABLE", null)
        cursor.use { c ->
            return if (c.moveToFirst()) c.getInt(0) else 0
        }
    }

    /** Cursor 의 현재 행을 Answer 객체로 변환. */
    private fun cursorToAnswer(c: android.database.Cursor): Answer {
        return Answer(
            id = c.getLong(c.getColumnIndexOrThrow(COL_ID)),
            questionId = c.getInt(c.getColumnIndexOrThrow(COL_QID)),
            questionText = c.getString(c.getColumnIndexOrThrow(COL_QTEXT)),
            answerText = c.getString(c.getColumnIndexOrThrow(COL_ATEXT)),
            dayKey = c.getString(c.getColumnIndexOrThrow(COL_DAYKEY)),
            createdAt = c.getLong(c.getColumnIndexOrThrow(COL_CREATED))
        )
    }

    companion object {
        private const val DB_NAME = "philocv.db"
        private const val DB_VERSION = 1

        private const val TABLE = "answers"
        private const val COL_ID = "_id"
        private const val COL_QID = "question_id"
        private const val COL_QTEXT = "question_text"
        private const val COL_ATEXT = "answer_text"
        private const val COL_DAYKEY = "day_key"
        private const val COL_CREATED = "created_at"
    }
}
