package com.example.smcart

import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowCompat
import android.os.Bundle

/** 최신 Android 시스템 바가 기존 XML 화면을 덮지 않도록 공통 여백을 적용합니다. */
open class BaseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // 밝은 기존 화면에서 시스템 시계·탐색 아이콘이 흰색으로 사라지지 않게 합니다.
        WindowCompat.getInsetsController(window,window.decorView).apply {
            isAppearanceLightStatusBars=true
            isAppearanceLightNavigationBars=true
        }
    }
    override fun setContentView(layoutResID: Int) {
        super.setContentView(layoutResID)
        val content = findViewById<android.view.View>(android.R.id.content)
        ViewCompat.setOnApplyWindowInsetsListener(content) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }
        ViewCompat.requestApplyInsets(content)
    }
    override fun onDestroy() { ApiClient.cancel(this); super.onDestroy() }
}
