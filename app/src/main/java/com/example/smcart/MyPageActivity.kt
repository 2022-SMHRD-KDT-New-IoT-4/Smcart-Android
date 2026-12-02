package com.example.smcart
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView

class MyPageActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_my_page)
        findViewById<TextView>(R.id.textView7).text=if(BuildConfig.DEMO_MODE) "데모 사용자" else "사용자 정보 미연결"
        findViewById<TextView>(R.id.textView10).text="0"
        findViewById<TextView>(R.id.textView11).text="0"
        findViewById<Button>(R.id.button).setOnClickListener { startActivity(Intent(this,PayHistoryActivity::class.java)) }
        findViewById<Button>(R.id.button3).setOnClickListener { startActivity(Intent(this,PayActivity::class.java)) }
        findViewById<ImageView>(R.id.imageButton4).setOnClickListener { finish() }
    }
}
