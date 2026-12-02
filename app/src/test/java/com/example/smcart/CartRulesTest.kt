package com.example.smcart

import org.junit.Assert.*
import org.junit.Test

/** 기존 UI 문자열 계산에서 발생하던 단가·재바인딩·오버플로 경계를 순수 모델로 검사합니다. */
class CartRulesTest {
    @Test fun totalUsesUnitPriceAndQuantity() { assertEquals(12000L,CartRules.total(listOf(BasketVO(2,"",4200,"대파"),BasketVO(1,"",3600,"당근")))) }
    @Test fun emptyCartHasZeroTotal() { assertEquals(0L,CartRules.total(emptyList())) }
    @Test fun totalDoesNotOverflowInt() { assertEquals(999_000_000_000L,CartRules.total(listOf(BasketVO(999,"",1_000_000_000,"상품")))) }
    @Test fun quantityCannotDropBelowOne() { assertEquals(1,CartRules.quantity(1,-1)) }
    @Test fun quantityCannotExceedLimit() { assertEquals(999,CartRules.quantity(999,1)) }
    @Test fun quantityHandlesLargeDelta() { assertEquals(999,CartRules.quantity(1,Int.MAX_VALUE)) }
    @Test fun zeroQuantityIsRejected() { assertThrows(IllegalArgumentException::class.java) { BasketVO(0,"",10,"상품") } }
    @Test fun negativePriceIsRejected() { assertThrows(IllegalArgumentException::class.java) { BasketVO(1,"",-1,"상품") } }
    @Test fun blankNameIsRejected() { assertThrows(IllegalArgumentException::class.java) { BasketVO(1,"",10," ") } }
    @Test fun rowResponseDoesNotCrashOnMalformedData() { listOf("","null","html","0","-1","2147483648").forEach { assertFalse(CartRules.positiveRow(it)) };assertTrue(CartRules.positiveRow(" 1 ")) }
    @Test fun knownLoginFailuresAreNotSuccess() { listOf("","null"," false ","0","<html>error</html>").forEach { assertFalse(CartRules.acceptedResponse(it)) } }
}
