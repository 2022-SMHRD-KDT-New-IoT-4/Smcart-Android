package com.example.smcart
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView

/** 마지막 로컬 영수증의 금액을 표시하며 서버 결제 결과처럼 보이지 않게 안내합니다. */
class PayDoneActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_pay_done)
        val receipt=if(BuildConfig.DEMO_MODE) CartRepository.load(this,true) else arrayListOf()
        val total=CartRules.total(receipt).toString()
        findViewById<TextView>(R.id.textView9).text="데모 처리 완료 · 실제 청구 없음"
        findViewById<TextView>(R.id.textView3).text="로컬 시연 내역"
        findViewById<TextView>(R.id.textView12).text=receipt.joinToString { it.name }
        findViewById<TextView>(R.id.textView17).text=total
        findViewById<TextView>(R.id.textView20).text="0"
        findViewById<TextView>(R.id.textView23).text=total
        findViewById<Button>(R.id.btnGoShop).setOnClickListener { startActivity(Intent(this,MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP));finish() }
        findViewById<Button>(R.id.btnPayDetail).setOnClickListener { startActivity(Intent(this,PayDetailActivity::class.java)) }
    }
}
