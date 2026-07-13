package com.example.philocv.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * 철학적 질문 은행.
 * 일상/일/관계/선택/윤리/성장/실패/협업 8개 영역의 질문을 담고 있으며,
 * 날짜를 기준으로 "오늘의 질문"을 결정한다.
 *
 * [설계 의도]
 *  - 매일 같은 사용자에게 같은 질문이 나오고, 날짜가 바뀌면 다른 질문이 나오도록 함.
 *  - 외부 라이브러리(java.time 등) 없이 minSdk 24 에서도 안전하게 동작하도록
 *    SimpleDateFormat 으로 날짜 키를 만들고, 그 숫자를 질문 개수로 나눈 나머지로 인덱스를 정함.
 */
object QuestionBank {

    val questions: List<Question> = listOf(
        Question(0, "일상", "오늘 하루 중 '나답다'고 느낀 순간은 언제였나요?"),
        Question(1, "일상", "아무것도 하지 않아도 되는 하루가 주어진다면 무엇을 하시겠어요?"),
        Question(2, "일상", "당신이 반복하는 습관 중, 사실은 바꾸고 싶은 것은 무엇인가요?"),
        Question(3, "일", "당신에게 '좋은 일'이란 돈, 의미, 성장 중 무엇에 가장 가깝나요?"),
        Question(4, "일", "일을 잘한다는 것은 당신에게 어떤 의미인가요?"),
        Question(5, "일", "성과가 나지 않아도 계속하고 싶은 일이 있나요? 있다면 왜인가요?"),
        Question(6, "관계", "당신은 사람을 처음 판단할 때 무엇을 가장 먼저 보나요?"),
        Question(7, "관계", "좋은 관계를 유지하기 위해 당신이 포기하지 못하는 원칙은 무엇인가요?"),
        Question(8, "관계", "누군가에게 실망했을 때, 당신은 보통 어떻게 반응하나요?"),
        Question(9, "선택", "최근에 한 가장 어려운 선택은 무엇이었고, 무엇을 기준으로 결정했나요?"),
        Question(10, "선택", "안정과 도전 중 하나를 택해야 한다면, 지금의 당신은 어느 쪽인가요?"),
        Question(11, "선택", "후회하는 선택이 있다면, 다시 돌아가도 같은 선택을 할 것 같나요?"),
        Question(12, "윤리", "손해를 보더라도 지키고 싶은 가치가 있나요?"),
        Question(13, "윤리", "모두가 'YES'라고 할 때 'NO'라고 말해본 적이 있나요?"),
        Question(14, "윤리", "옳은 일과 이로운 일이 충돌할 때, 당신은 무엇을 택하나요?"),
        Question(15, "성장", "1년 전의 나와 지금의 나, 가장 크게 달라진 점은 무엇인가요?"),
        Question(16, "성장", "당신을 성장시킨 것은 칭찬이었나요, 아니면 비판이었나요?"),
        Question(17, "성장", "지금의 당신을 만든 가장 결정적인 경험은 무엇인가요?"),
        Question(18, "실패", "가장 크게 실패했던 경험에서 무엇을 배웠나요?"),
        Question(19, "실패", "실패가 두려워 시도하지 못한 일이 있나요?"),
        Question(20, "실패", "실패한 자신을 어떻게 대하나요? 다그치나요, 다독이나요?"),
        Question(21, "협업", "함께 일하기 좋은 사람의 첫 번째 조건은 무엇이라고 생각하나요?"),
        Question(22, "협업", "팀에서 의견이 갈릴 때, 당신은 보통 어떤 역할을 하나요?"),
        Question(23, "협업", "혼자 빠르게 vs 함께 천천히, 당신은 어느 쪽을 선호하나요?"),
        Question(24, "선택", "당신의 시간을 가장 많이 쓰는 곳이 곧 당신의 우선순위라면, 지금 1순위는 무엇인가요?"),
        Question(25, "성장", "10년 뒤의 당신은 지금의 당신에게 어떤 조언을 할 것 같나요?"),
        Question(26, "관계", "당신이 가장 닮고 싶은 사람은 누구이며, 그 이유는 무엇인가요?"),
        Question(27, "일상", "행복은 강도와 빈도 중 무엇이라고 생각하나요?"),
        Question(28, "윤리", "거짓말이 누군가를 보호한다면, 그 거짓말은 정당할까요?"),
        Question(29, "일", "내일 일을 그만둬도 된다면, 그래도 지금 하는 일을 계속할 건가요?")
    )

    /**
     * 현재 10분 블록을 식별하는 키를 반환. (10분 1회 답변 판단 + 기록 저장에 사용)
     * 예: "2026-06-10-14-3" = 6월10일 14시 30~39분 블록
     */
    fun todayKey(): String {
        val cal = Calendar.getInstance()
        val tenMinBlock = cal.get(Calendar.MINUTE) / 10
        val fmt = SimpleDateFormat("yyyy-MM-dd-HH", Locale.getDefault())
        return "${fmt.format(cal.time)}-$tenMinBlock"
    }

    /** 현재 10분 블록 번호(epoch 기준)를 인덱스로 사용해 질문을 반환. */
    fun questionForToday(): Question {
        val blockIndex = System.currentTimeMillis() / (10L * 60 * 1000)
        val index = (blockIndex % questions.size).toInt()
        return questions[index]
    }

    /** 다음 10분 블록 시작까지 남은 밀리초. */
    fun millisUntilNextBlock(): Long {
        val blockMs = 10L * 60 * 1000
        return blockMs - (System.currentTimeMillis() % blockMs)
    }

    /** id 로 질문을 찾는다. (없으면 null) */
    fun findById(id: Int): Question? = questions.firstOrNull { it.id == id }

    /** 인덱스로 질문을 반환한다. 범위를 초과하면 순환한다. */
    fun questionAtIndex(index: Int): Question {
        val safe = ((index % questions.size) + questions.size) % questions.size
        return questions[safe]
    }
}
