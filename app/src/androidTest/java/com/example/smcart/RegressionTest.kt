package com.example.smcart

import android.content.Intent
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.*
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.*
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import android.graphics.Bitmap
import java.io.File

/** 실제 Android의 JSON, SharedPreferences, Activity, RecyclerView로 주요 회귀를 검사합니다. */
@RunWith(AndroidJUnit4::class)
class RegressionTest {
    private val context get()=InstrumentationRegistry.getInstrumentation().targetContext
    @Before fun resetDemo() {
        assertTrue("이 검사는 실제 서비스에 요청하지 않는 debug 데모에서만 실행합니다.",BuildConfig.DEMO_MODE)
        context.getSharedPreferences("smcart_demo",0).edit().clear().commit()
    }
    @Test fun parseRejectsBadAndOutOfRangeResponses() {
        assertEquals(0,CartRepository.parse("[]").size)
        listOf("not-json","[{\"prod_cnt\":0,\"prod_price\":10,\"prod_name\":\"x\"}]","[{\"prod_cnt\":1.5,\"prod_price\":10,\"prod_name\":\"x\"}]","[{\"prod_cnt\":1,\"prod_price\":999999999999,\"prod_name\":\"x\"}]").forEach {
            assertThrows(Exception::class.java) { CartRepository.parse(it) }
        }
    }
    @Test fun quantityPersistsAcrossRebindingAndRecreation() {
        ActivityScenario.launch(BasketActivity::class.java).use { scenario ->
            onView(withId(cash1())).check(matches(withText("15800")))
            scenario.onActivity { activity ->
                val recycler=activity.findViewById<RecyclerView>(R.id.rcBasketList)
                val holder=recycler.findViewHolderForAdapterPosition(0)!!
                holder.itemView.findViewById<ImageView>(R.id.imgPlus).performClick()
                assertEquals(2,CartRepository.load(activity)[0].cnt)
                recycler.adapter!!.notifyDataSetChanged()
            }
            onView(withId(R.id.cash1)).check(matches(withText("19400")))
            scenario.recreate()
            onView(withId(R.id.cash1)).check(matches(withText("19400")))
        }
    }
    @Test fun deletionUpdatesTotalAndSurvivesReload() {
        ActivityScenario.launch(BasketActivity::class.java).use { scenario ->
            onView(withId(R.id.rcBasketList)).check(matches(isDisplayed()))
            scenario.onActivity { activity ->
                val holder=activity.findViewById<RecyclerView>(R.id.rcBasketList).findViewHolderForAdapterPosition(0)!!
                holder.itemView.findViewById<android.view.View>(R.id.btnTrashcan).performClick()
            }
            onView(withId(R.id.cash1)).check(matches(withText("12200")))
            scenario.recreate()
            onView(withId(R.id.cash1)).check(matches(withText("12200")))
        }
    }
    @Test fun demoCheckoutIsSingleUseAndReceiptIsStable() {
        CartRepository.save(context,CartRepository.demoItems())
        assertTrue(CartRepository.checkout(context));assertFalse(CartRepository.checkout(context))
        assertEquals(15800L,CartRules.total(CartRepository.load(context,true)))
        ActivityScenario.launch(PayDetailActivity::class.java).use {
            onView(withId(R.id.textView31)).check(matches(withText("15800")))
        }
    }
    @Test fun qrScreenDoesNotAutomaticallyNavigateAfterFourSeconds() {
        ActivityScenario.launch(QRActivity::class.java).use {
            Thread.sleep(4500)
            onView(withId(R.id.btnScan)).check(matches(isDisplayed()))
        }
    }
    @Test fun loginAndMainNavigationWorkWithoutLegacyServer() {
        ActivityScenario.launch(LoginActivity::class.java).use {
            screenshot("login")
            onView(withId(R.id.etLoginId)).perform(typeText("demo"),closeSoftKeyboard())
            onView(withId(R.id.etLoginPw)).perform(typeText("demo"),closeSoftKeyboard())
            onView(withId(R.id.btnLogin)).perform(click())
            onView(withId(R.id.btnMainStart)).check(matches(isDisplayed()))
            screenshot("main")
            onView(withId(R.id.btnMainStart)).perform(click())
            onView(withId(R.id.btnScan)).perform(click())
            onView(withId(R.id.cash1)).check(matches(withText("15800")))
        }
    }
    @Test fun paymentScreensUseDemoReceiptAndDoNotClaimRealCharge() {
        ActivityScenario.launch(BasketActivity::class.java).use {
            onView(withId(R.id.cash1)).check(matches(withText("15800")))
            screenshot("basket")
            onView(withId(R.id.tvPay)).perform(click())
            onView(withId(R.id.imgBarcode)).perform(click())
            onView(withId(R.id.textView9)).check(matches(withText("데모 처리 완료 · 실제 청구 없음")))
            onView(withId(R.id.textView23)).check(matches(withText("15800")))
            screenshot("receipt")
            onView(withId(R.id.btnPayDetail)).perform(click())
            onView(withId(R.id.textView31)).check(matches(withText("15800")))
            screenshot("detail")
        }
    }
    @Test fun emptyCartDoesNotOpenPayment() {
        CartRepository.save(context,emptyList())
        ActivityScenario.launch(BasketActivity::class.java).use { scenario ->
            onView(withId(R.id.tvPay)).perform(click())
            // 빈 RecyclerView는 wrap_content 높이가 0일 수 있으므로 화면 잔류와 데이터로 확인합니다.
            onView(withId(R.id.tvPay)).check(matches(isDisplayed()))
            scenario.onActivity { activity ->
                assertEquals(0,activity.findViewById<RecyclerView>(R.id.rcBasketList).adapter!!.itemCount)
            }
        }
    }
    @Test fun unconfiguredLiveApiFailsWithoutSendingCredentials() {
        assertEquals("",BuildConfig.API_BASE_URL)
        var error: String?=null
        ApiClient.post(context,this,"AndLogin.do",mapOf("user_id" to "test"),{ fail("설정이 없는데 성공 콜백 호출") },{ error=it })
        assertTrue(error!!.contains("HTTPS"))
    }
    private fun cash1()=R.id.cash1
    private fun screenshot(name: String) {
        val bitmap=InstrumentationRegistry.getInstrumentation().uiAutomation.takeScreenshot() ?: return
        val directory=context.getExternalFilesDir("validation")!!;directory.mkdirs()
        File(directory,"$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG,100,it) }
        bitmap.recycle()
    }
}
