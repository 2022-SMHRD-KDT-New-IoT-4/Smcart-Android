package com.example.smcart

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper

/** 화면 종료 후 예약 콜백을 취소해 사라진 Activity가 다시 화면을 여는 일을 막습니다. */
class SplashActivity : BaseActivity() {
    private val handler=Handler(Looper.getMainLooper())
    private val openLogin=Runnable { startActivity(Intent(this,LoginActivity::class.java));finish() }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_splash)
    }
    override fun onStart() { super.onStart();handler.postDelayed(openLogin,700) }
    override fun onStop() { handler.removeCallbacks(openLogin);super.onStop() }
}
