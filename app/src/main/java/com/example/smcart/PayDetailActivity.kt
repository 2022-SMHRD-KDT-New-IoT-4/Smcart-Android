package com.example.smcart
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class PayDetailActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_pay_detail)
        val receipt=if(BuildConfig.DEMO_MODE) CartRepository.load(this,true) else arrayListOf()
        findViewById<RecyclerView>(R.id.rcPayDetailList).apply {
            layoutManager=LinearLayoutManager(this@PayDetailActivity)
            adapter=PayDetailAdapter(this@PayDetailActivity,receipt)
        }
        findViewById<TextView>(R.id.textView6).text="로컬 데모 영수증 · 실제 결제 내역 아님"
        findViewById<TextView>(R.id.textView31).text=CartRules.total(receipt).toString()
        findViewById<ImageView>(R.id.imageButton).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.imageButton2).setOnClickListener { finish() }
    }
}
