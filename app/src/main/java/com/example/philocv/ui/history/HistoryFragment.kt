package com.example.philocv.ui.history

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.philocv.data.DBHelper
import com.example.philocv.databinding.FragmentHistoryBinding
import com.example.philocv.detail.AnswerDetailActivity

/**
 * 기록 탭: 저장된 모든 답변을 RecyclerView 로 최신순 표시.
 * 항목을 누르면 명시적 인텐트로 상세 화면(AnswerDetailActivity)을 연다.
 *
 * 사용 수업 기술:
 *  - Fragment (8주차)
 *  - RecyclerView (8주차)
 *  - SQLite (11주차) : 전체 답변 조회
 *  - 명시적 인텐트 + 엑스트라 (9주차) : 상세 화면으로 _id 전달
 */
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!
    private var db: DBHelper? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        db = DBHelper(requireContext())
        loadList()
    }

    /** onResume 에서도 다시 로드 → 홈에서 새 답변을 추가하고 돌아오면 즉시 반영됨. */
    override fun onResume() {
        super.onResume()
        loadList()
    }

    private fun loadList() {
        val answers = db?.getAllAnswers() ?: return

        if (answers.isEmpty()) {
            binding.tvEmpty.visibility = View.VISIBLE
            binding.recyclerView.visibility = View.GONE
            return
        }
        binding.tvEmpty.visibility = View.GONE
        binding.recyclerView.visibility = View.VISIBLE

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = HistoryAdapter(answers) { answer ->
            // 명시적 인텐트로 상세 화면 실행, _id 를 엑스트라로 전달
            val intent = Intent(requireContext(), AnswerDetailActivity::class.java)
            intent.putExtra(AnswerDetailActivity.EXTRA_ANSWER_ID, answer.id)
            startActivity(intent)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        db?.close()
        db = null
        _binding = null
    }
}
