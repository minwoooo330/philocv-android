package com.example.philocv.detail

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.WindowCompat
import com.example.philocv.R
import com.example.philocv.data.DBHelper
import com.example.philocv.data.QuestionBank
import com.example.philocv.databinding.ActivityAnswerDetailBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 답변 상세 화면. 히스토리에서 명시적 인텐트로 전달받은 _id 로 답변을 조회해 표시.
 *
 * 사용 수업 기술:
 *  - Activity (2주차)
 *  - 명시적 인텐트 + 엑스트라 수신 (9주차) : getLongExtra 로 _id 획득
 *  - SQLite (11주차) : _id 로 답변 조회
 *  - 액션바 뒤로가기 (생명주기/네비게이션)
 */
class AnswerDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAnswerDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, true)
        binding = ActivityAnswerDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.title = getString(R.string.detail_title)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // 인텐트에서 _id 추출
        val id = intent.getLongExtra(EXTRA_ANSWER_ID, -1L)
        if (id == -1L) {
            finish()
            return
        }

        val dbHelper = DBHelper(this)
        val answer = dbHelper.getAnswerById(id)
        dbHelper.close()
        if (answer == null) {
            finish()
            return
        }

        binding.tvDetailDate.text = formatDate(answer.createdAt)
        binding.tvDetailCategory.text =
            QuestionBank.findById(answer.questionId)?.category?.let { "분류 · $it" } ?: ""
        binding.tvDetailQuestion.text = answer.questionText
        binding.tvDetailAnswer.text = answer.answerText
    }

    // 액션바 뒤로가기 버튼 처리
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }

    private fun formatDate(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy년 M월 d일 (E) a h:mm", Locale.KOREAN)
        return fmt.format(Date(millis))
    }

    companion object {
        const val EXTRA_ANSWER_ID = "extra_answer_id"
    }
}
