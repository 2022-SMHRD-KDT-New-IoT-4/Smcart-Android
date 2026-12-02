package com.example.smcart

import android.os.Bundle
import android.widget.*

/** 입력 스냅샷으로 요청하고 전송 중 버튼을 잠가 중복 가입을 막습니다. */
class JoinActivity : BaseActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState);setContentView(R.layout.activity_join)
        findViewById<ImageView>(R.id.imageButton6).setOnClickListener { finish() }
        val button=findViewById<Button>(R.id.btnJoin)
        if(BuildConfig.DEMO_MODE) button.text="데모 입력 확인 (계정 생성 안 함)"
        button.setOnClickListener {
            val mapping=mapOf("user_id" to R.id.etJoinId,"user_pw" to R.id.etJoinPw,"user_name" to R.id.etJoinName,"user_nick" to R.id.etJoinNickname,"user_phone" to R.id.etJoinPhone)
            val params=mapping.mapValues {
                val value=findViewById<EditText>(it.value).text.toString()
                if(it.key=="user_pw") value else value.trim()
            }
            if(params.values.any { it.isBlank() }) { Toast.makeText(this,"모든 항목을 입력해 주세요.",Toast.LENGTH_SHORT).show();return@setOnClickListener }
            if(BuildConfig.DEMO_MODE) { Toast.makeText(this,"데모 입력 확인 완료. 실제 계정은 만들지 않았습니다.",Toast.LENGTH_LONG).show();finish();return@setOnClickListener }
            button.isEnabled=false
            ApiClient.post(this,this,"AndJoin.do",params,{ response ->
                button.isEnabled=true
                if(CartRules.positiveRow(response)) { Toast.makeText(this,"가입 요청이 완료되었습니다.",Toast.LENGTH_SHORT).show();finish() }
                else Toast.makeText(this,"가입 응답을 확인하지 못했습니다.",Toast.LENGTH_SHORT).show()
            },{ button.isEnabled=true;Toast.makeText(this,it,Toast.LENGTH_LONG).show() })
        }
    }
}
