package com.example.smcart

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

/** 스캔 성공과 서버 확인 후에만 이동합니다. 기존 4초 강제 이동과 전역 결과 변수를 제거했습니다. */
class QRActivity : BaseActivity() {
    private val scanner=registerForActivityResult(ScanContract()) { result ->
        val value=result.contents
        if(value.isNullOrBlank()) message("스캔을 취소했습니다.")
        else if(BuildConfig.DEMO_MODE) openBasket()
        else ApiClient.post(this,this,"Qr.do",mapOf("qr_code" to value),{ response ->
            if(CartRules.positiveRow(response)) openBasket() else message("QR 연결을 확인하지 못했습니다.")
        },{ message(it) })
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_qractivity)
        findViewById<Button>(R.id.btnScan).apply {
            if(BuildConfig.DEMO_MODE) text="데모 장바구니 열기 (QR 연동 아님)"
            setOnClickListener {
                if(BuildConfig.DEMO_MODE) openBasket()
                else scanner.launch(ScanOptions().setPrompt("카트 모듈 QR을 스캔해 주세요").setOrientationLocked(true))
            }
        }
    }
    private fun openBasket() { startActivity(Intent(this,BasketActivity::class.java));finish() }
    private fun message(value: String) { Toast.makeText(this,value,Toast.LENGTH_LONG).show() }
}
