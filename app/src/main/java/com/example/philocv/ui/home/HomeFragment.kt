package com.example.philocv.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.philocv.data.Answer
import com.example.philocv.data.DBHelper
import com.example.philocv.data.Question
import com.example.philocv.data.QuestionBank
import com.example.philocv.databinding.FragmentHomeBinding
import com.example.philocv.network.GeminiClient
import com.example.philocv.util.PrefManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * 홈 탭: 오늘의 질문을 보여주고, 답변을 SQLite 에 저장하며,
 * 저장 직후 Gemini API 로 '오늘의 인사이트'를 받아 보여준다.
 *
 * 사용 수업 기술:
 *  - Fragment (8주차)        : 탭 화면 구성
 *  - 뷰 이벤트 (5주차)        : 저장 버튼 클릭 처리
 *  - SQLite (11주차)         : 답변 저장 / 오늘 답변 여부 조회
 *  - SharedPreferences (12주차): 닉네임, API 키 읽기
 *  - 네트워크 + 코루틴 (12주차) : Gemini API 호출
 */
class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private lateinit var db: DBHelper
    private lateinit var prefs: PrefManager
    private lateinit var todayQuestion: Question

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        db = DBHelper(requireContext())
        prefs = PrefManager(requireContext())
        todayQuestion = QuestionBank.questionForToday()

        // 인사말 + 질문 표시
        binding.tvGreeting.text = "${prefs.nickname}님, 안녕하세요 👋"
        binding.tvCategory.text = "오늘의 질문 · ${todayQuestion.category}"
        binding.tvQuestion.text = todayQuestion.text

        // 오늘 이미 답변했는지 확인
        val existing = db.getAnswerByDay(QuestionBank.todayKey())
        if (existing != null) {
            showAnsweredState(existing.answerText)
        }

        binding.btnSave.setOnClickListener { saveAnswer() }
    }

    /** 답변 저장 → DB insert → AI 인사이트 요청 */
    private fun saveAnswer() {
        val text = binding.etAnswer.text.toString().trim()
        if (text.isEmpty()) {
            Toast.makeText(requireContext(), getString(com.example.philocv.R.string.home_empty_warning), Toast.LENGTH_SHORT).show()
            return
        }

        val answer = Answer(
            questionId = todayQuestion.id,
            questionText = todayQuestion.text,
            answerText = text,
            dayKey = QuestionBank.todayKey(),
            createdAt = System.currentTimeMillis()
        )
        db.insertAnswer(answer)

        // 입력창/버튼 잠금
        showAnsweredState(text)

        // AI 인사이트 요청
        requestInsight(todayQuestion.text, text)
    }

    /** Gemini 로 오늘 답변에 대한 짧은 인사이트를 받아온다. */
    private fun requestInsight(question: String, answer: String) {
        val key = prefs.apiKey
        if (key.isBlank()) {
            // API 키가 없으면 인사이트는 생략하고 안내만.
            binding.insightCard.visibility = View.VISIBLE
            binding.tvInsight.text = "설정에서 Gemini API 키를 입력하면 답변에 대한 AI 인사이트를 받을 수 있어요."
            return
        }

        binding.progress.visibility = View.VISIBLE
        val prompt = """
            아래는 사용자가 철학적 질문에 답한 내용입니다.
            이 답변에서 드러나는 가치관이나 사고방식의 특징을 따뜻한 말투로 2~3문장으로 짚어주세요.
            평가하거나 판단하지 말고, 관찰한 패턴을 알려주는 톤으로 작성하세요.

            [질문] $question
            [답변] $answer
        """.trimIndent()

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = GeminiClient(key).generate(prompt)
                _binding?.insightCard?.visibility = View.VISIBLE
                _binding?.tvInsight?.text = result
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _binding?.insightCard?.visibility = View.VISIBLE
                _binding?.tvInsight?.text = "인사이트를 불러오지 못했어요. (네트워크 또는 API 키를 확인해주세요)"
            } finally {
                _binding?.progress?.visibility = View.GONE
            }
        }
    }

    /** 답변 완료 상태로 UI 전환 */
    private fun showAnsweredState(answerText: String) {
        binding.etAnswer.setText(answerText)
        binding.etAnswer.isEnabled = false
        binding.btnSave.isEnabled = false
        binding.tvAlready.visibility = View.VISIBLE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        db.close()
        _binding = null
    }
}
