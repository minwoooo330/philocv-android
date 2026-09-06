package com.example.philocv.data

/**
 * 철학적 질문 한 개를 표현하는 데이터 클래스.
 *
 * [이론] 코틀린 data class (수업 4주차 - 04-3 코틀린의 클래스 종류)
 *  - data 키워드로 선언하면 equals(), hashCode(), toString(), copy() 가 자동 생성됨.
 *  - VO(Value Object)를 간결하게 만들 때 사용.
 *
 * @property id        질문 고유 번호 (질문 은행 인덱스 기반)
 * @property category  질문 분류 (일상 / 일 / 관계 / 선택 / 윤리 / 성장 / 실패 / 협업)
 * @property text      실제 질문 문장
 */
data class Question(
    val id: Int,
    val category: String,
    val text: String
)
