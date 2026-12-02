package com.example.smcart

// 장바구니와 결제 상세내역에 사용됩니다.
data class BasketVO(val cnt : Int, val img : String, val price : Int, val name : String) {
    init {
        require(cnt in 1..CartRules.MAX_QUANTITY) { "수량 범위가 올바르지 않습니다." }
        require(price in 0..1_000_000_000) { "단가 범위가 올바르지 않습니다." }
        require(name.isNotBlank()) { "상품명이 비어 있습니다." }
    }
}
