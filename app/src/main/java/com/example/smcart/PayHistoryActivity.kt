package com.example.smcart
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PayHistoryActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_pay_history)
        val receipt=if(BuildConfig.DEMO_MODE) CartRepository.load(this,true) else arrayListOf()
        val data=arrayListOf<PayHistoryVO>()
        if(receipt.isNotEmpty()) data.add(PayHistoryVO(receipt.first().name,"로컬 데모",receipt.sumOf { it.cnt },R.drawable.card01,0))
        // 기존 VO의 total은 Int라서 범위를 넘는 영수증은 별도 Long 값으로 바인딩합니다.
        findViewById<RecyclerView>(R.id.rcPayHistory).apply {
            layoutManager=LinearLayoutManager(this@PayHistoryActivity)
            adapter=PayHistoryAdapter(this@PayHistoryActivity,data,CartRules.total(receipt))
        }
        findViewById<android.view.View>(R.id.btnPre).setOnClickListener { finish() }
        findViewById<android.view.View>(R.id.btnNext).setOnClickListener { finish() }
    }
}
