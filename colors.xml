package com.example.philocv.ui.history

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.philocv.data.Answer
import com.example.philocv.databinding.ItemAnswerBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * 과거 답변 목록을 RecyclerView 에 표시하는 어댑터.
 *
 * [이론] RecyclerView (수업 8주차 - 11-4 리사이클러 뷰)
 *  - 구성요소: ViewHolder(항목 뷰 보관) + Adapter(항목 구성) + LayoutManager(배치).
 *  - onCreateViewHolder(): 항목 뷰홀더 생성.
 *  - onBindViewHolder(): 해당 위치의 데이터를 뷰에 출력.
 *  - getItemCount(): 항목 개수 반환.
 *
 * @param items   표시할 답변 목록
 * @param onClick 항목 클릭 시 해당 Answer 를 전달하는 콜백 (상세 화면 이동에 사용)
 */
class HistoryAdapter(
    private val items: List<Answer>,
    private val onClick: (Answer) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.AnswerViewHolder>() {

    inner class AnswerViewHolder(val binding: ItemAnswerBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(answer: Answer) {
            binding.tvItemDate.text = formatDate(answer.createdAt)
            binding.tvItemQuestion.text = answer.questionText
            binding.tvItemAnswer.text = answer.answerText
            binding.root.setOnClickListener { onClick(answer) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AnswerViewHolder {
        val binding = ItemAnswerBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return AnswerViewHolder(binding)
    }

    override fun onBindViewHolder(holder: AnswerViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    private fun formatDate(millis: Long): String {
        val fmt = SimpleDateFormat("yyyy년 M월 d일 (E)", Locale.KOREAN)
        return fmt.format(Date(millis))
    }
}
