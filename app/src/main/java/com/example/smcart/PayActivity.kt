package com.example.smcart
import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.viewpager2.widget.ViewPager2

/** 서버 결제 승인 구현이 없는 상태에서 실제 결제 성공을 표시하지 않습니다. */
class PayActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_pay)
        findViewById<ImageView>(R.id.imageButton3).setOnClickListener { finish() }
        findViewById<ImageView>(R.id.imageButton4).setOnClickListener { startActivity(Intent(this,MainActivity::class.java)) }
        val names=listOf("데모 신한카드","데모 11번가 카드","데모 비자카드")
        val label=findViewById<TextView>(R.id.textView11)
        findViewById<TextView>(R.id.textView3).text=if(BuildConfig.DEMO_MODE) "데모 결제 · 실제 청구 없음" else "실제 결제 미연결"
        findViewById<ViewPager2>(R.id.vpcard).apply {
            adapter=CardAdapter(this@PayActivity,mutableListOf(R.drawable.card01,R.drawable.card02,R.drawable.card3))
            val padding=(48*resources.displayMetrics.density).toInt()
            setPadding(padding,0,padding,0);clipToPadding=false
            registerOnPageChangeCallback(object: ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) { label.text=if(BuildConfig.DEMO_MODE) names[position] else "결제 서비스 설정 필요" }
            })
        }
        findViewById<ImageView>(R.id.imgBarcode).apply {
            contentDescription="데모 결제 완료"
            setOnClickListener {
                if(CartRepository.checkout(this@PayActivity)) {
                    startActivity(Intent(this@PayActivity,PayDoneActivity::class.java));finish()
                } else Toast.makeText(this@PayActivity,if(BuildConfig.DEMO_MODE) "장바구니가 비어 있습니다." else "실제 결제 API가 연결되지 않았습니다.",Toast.LENGTH_LONG).show()
            }
        }
        findViewById<TextView>(R.id.textView5).text="고정 이미지 예시 · 실제 결제 바코드 아님"
        findViewById<android.view.View>(R.id.btnRefresh).setOnClickListener {
            Toast.makeText(this,"실제 결제 바코드 발급 기능은 구현되지 않았습니다.",Toast.LENGTH_SHORT).show()
        }
    }
}
