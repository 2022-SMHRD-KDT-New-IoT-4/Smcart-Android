package com.example.smcart

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

/** 비동기 응답 후 목록을 갱신하고 합계도 같은 모델에서 계산합니다. */
class BasketActivity : BaseActivity() {
    private val data=arrayListOf<BasketVO>()
    private lateinit var basketAdapter: BasketAdapter
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_basket)
        // 선택·찜의 서버 계약은 없어 동작하지 않는 선택 UI는 활성 기능처럼 표시하지 않습니다.
        findViewById<android.widget.CheckBox>(R.id.checkBox2).isEnabled=false
        findViewById<android.widget.Switch>(R.id.btnSwitch).isEnabled=false
        basketAdapter=BasketAdapter(this,data) { CartRepository.save(this,data);updateTotals() }
        findViewById<RecyclerView>(R.id.rcBasketList).apply {
            layoutManager=LinearLayoutManager(this@BasketActivity);adapter=basketAdapter
        }
        findViewById<ImageView>(R.id.imageButton).setOnClickListener { startActivity(Intent(this,QRActivity::class.java)) }
        findViewById<ImageView>(R.id.imageButton2).setOnClickListener { startActivity(Intent(this,MainActivity::class.java)) }
        findViewById<TextView>(R.id.tvPay).setOnClickListener {
            if(data.isEmpty()) message("장바구니가 비어 있습니다.") else startActivity(Intent(this,PayActivity::class.java))
        }
    }
    override fun onResume() {
        super.onResume()
        if(BuildConfig.DEMO_MODE) replace(CartRepository.load(this))
        else ApiClient.post(this,this,"Barcode2.do",emptyMap(),{ response ->
            try { replace(CartRepository.parse(response)) }
            catch (_: Exception) { replace(emptyList());message("상품 응답 형식이 올바르지 않습니다.") }
        },{ replace(emptyList());message(it) })
    }
    private fun replace(items: List<BasketVO>) { data.clear();data.addAll(items);basketAdapter.notifyDataSetChanged();updateTotals() }
    private fun message(text: String) { Toast.makeText(this,text,Toast.LENGTH_LONG).show() }
    private fun updateTotals() {
        val total=CartRules.total(data).toString()
        findViewById<TextView>(R.id.cash1).text=total;findViewById<TextView>(R.id.cash2).text="0";findViewById<TextView>(R.id.cash3).text=total
        findViewById<TextView>(R.id.tvPay).text=if(BuildConfig.DEMO_MODE) "데모 결제 (실제 청구 없음)" else "결제 정보 보기"
    }
}
