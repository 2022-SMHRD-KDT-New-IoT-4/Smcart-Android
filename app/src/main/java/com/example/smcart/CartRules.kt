package com.example.smcart

/** 화면 문자열 대신 모델 단가·수량으로 계산합니다. 금액 곱셈은 Long으로 승격합니다. */
object CartRules {
    const val MAX_QUANTITY = 999
    fun total(items: List<BasketVO>): Long = items.sumOf { it.price.toLong() * it.cnt }
    fun quantity(current: Int, delta: Int): Int = (current.toLong() + delta).coerceIn(1, MAX_QUANTITY.toLong()).toInt()
    fun acceptedResponse(response: String): Boolean = response.trim().lowercase().let {
        it.isNotEmpty() && it !in setOf("null", "false", "0", "-1", "error", "fail") && !it.startsWith("<")
    }
    fun positiveRow(response: String): Boolean = (response.trim().toIntOrNull() ?: 0) > 0
}
