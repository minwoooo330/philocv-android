package com.example.philocv.ui.summary

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.philocv.R
import com.example.philocv.data.DBHelper
import com.example.philocv.databinding.FragmentSummaryBinding
import com.example.philocv.network.GeminiClient
import com.example.philocv.util.PrefManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/**
 * 나의 철학 탭: 누적된 모든 답변을 모아 Gemini API 로 보내
 * 사용자의 가치관/판단기준/일하는 방식을 정리한 '철학적 CV' 요약을 생성.
 *
 * 사용 수업 기술:
 *  - Fragment (8주차)
 *  - SQLite (11주차) : 전체 답변 조회
 *  - SharedPreferences (12주차) : 닉네임, API 키
 *  - 네트워크 + 코루틴 (12주차) : Gemini 분석 요청
 */
class SummaryFragment : Fragment() {

    private var _binding: FragmentSummaryBinding? = null
    private val binding get() = _binding!!

    private val minAnswers = 3

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSummaryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.btnAnalyze.setOnClickListener { analyze() }
    }

    private fun analyze() {
        val context = requireContext()
        val db = DBHelper(context)
        val prefs = PrefManager(context)

        val answers = db.getAllAnswers()
        db.close()
        if (answers.size < minAnswers) {
            binding.tvSummaryDesc.text = getString(R.string.summary_need_more, answers.size)
            return
        }
        val key = prefs.apiKey
        if (key.isBlank()) {
            binding.tvSummaryDesc.text = "설정에서 Gemini API 키를 먼저 입력해주세요."
            return
        }

        // 누적 답변을 하나의 텍스트로 모은다.
        val joined = answers.reversed().joinToString("\n\n") { a ->
            "Q. ${a.questionText}\nA. ${a.answerText}"
        }

        val prompt = """
            아래는 한 사람이 여러 철학적 질문에 답한 기록입니다.
            이 답변들을 종합하여 이 사람의 '가치관 기반 자기소개서(철학적 CV)'를 작성해주세요.

            다음 4개 항목으로 정리하되, 각 항목은 2~3문장으로 작성하세요:
            1. 핵심 가치관
            2. 판단/선택의 기준
            3. 일하고 협업하는 방식
            4. 성장과 실패를 대하는 태도

            단정적으로 규정하지 말고, 답변에서 드러난 경향을 근거로 부드럽게 서술하세요.
            대상: ${prefs.nickname}

            [답변 기록]
            $joined
        """.trimIndent()

        binding.progressSummary.visibility = View.VISIBLE
        binding.resultCard.visibility = View.GONE
        binding.btnAnalyze.isEnabled = false

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val result = GeminiClient(key).generate(prompt)
                _binding?.tvSummaryResult?.text = result
                _binding?.resultCard?.visibility = View.VISIBLE
                _binding?.tvSummaryDesc?.text = "${prefs.nickname}님의 답변 ${answers.size}개를 분석한 결과예요."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _binding?.tvSummaryDesc?.text = "분석에 실패했어요. 네트워크 또는 API 키를 확인해주세요."
            } finally {
                _binding?.progressSummary?.visibility = View.GONE
                _binding?.btnAnalyze?.isEnabled = true
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
