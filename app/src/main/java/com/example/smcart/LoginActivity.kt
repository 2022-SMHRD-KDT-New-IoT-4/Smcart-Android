package com.example.smcart

import android.content.Intent
import android.os.Bundle
import android.widget.*

/** 데모 진입과 실제 로그인을 분리합니다. 비밀번호·서버 응답을 Logcat에 기록하지 않습니다. */
class LoginActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_login)
        val button=findViewById<Button>(R.id.btnLogin)
        val id=findViewById<EditText>(R.id.etLoginId);val password=findViewById<EditText>(R.id.etLoginPw)
        if(BuildConfig.DEMO_MODE) { button.text="데모 시작 (실제 로그인 아님)";id.hint="데모: 임의 아이디";password.hint="데모: 임의 비밀번호" }
        findViewById<TextView>(R.id.textView17).apply { text="회원가입";setOnClickListener { startActivity(Intent(this@LoginActivity,JoinActivity::class.java)) } }
        findViewById<TextView>(R.id.textView16).setOnClickListener { Toast.makeText(this,"계정 찾기는 운영 서버에서 제공해야 합니다.",Toast.LENGTH_SHORT).show() }
        button.setOnClickListener {
            val user=id.text.toString().trim();val secret=password.text.toString()
            if(user.isBlank() || secret.isBlank()) { Toast.makeText(this,"아이디와 비밀번호를 입력해 주세요.",Toast.LENGTH_SHORT).show();return@setOnClickListener }
            fun enter() { startActivity(Intent(this,MainActivity::class.java));finish() }
            if(BuildConfig.DEMO_MODE) enter() else {
                button.isEnabled=false
                ApiClient.post(this,this,"AndLogin.do",mapOf("user_id" to user,"user_pw" to secret),{ response ->
                    button.isEnabled=true
                    if(CartRules.acceptedResponse(response)) enter() else Toast.makeText(this,"로그인 정보를 확인해 주세요.",Toast.LENGTH_SHORT).show()
                },{ button.isEnabled=true;Toast.makeText(this,it,Toast.LENGTH_LONG).show() })
            }
        }
    }
}
