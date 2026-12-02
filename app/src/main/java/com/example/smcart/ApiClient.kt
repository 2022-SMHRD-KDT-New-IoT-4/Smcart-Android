package com.example.smcart

import android.content.Context
import com.android.volley.DefaultRetryPolicy
import com.android.volley.Request
import com.android.volley.RequestQueue
import com.android.volley.toolbox.StringRequest
import com.android.volley.toolbox.Volley

/** Activity 간 lateinit 전역 큐를 제거하고 앱 컨텍스트 기반 큐를 공유합니다. */
object ApiClient {
    private var queue: RequestQueue? = null
    fun post(context: Context, tag: Any, endpoint: String, params: Map<String, String>,
             success: (String) -> Unit, error: (String) -> Unit) {
        val base = BuildConfig.API_BASE_URL.trimEnd('/')
        if (!base.startsWith("https://")) { error("실제 서버의 HTTPS 주소가 설정되지 않았습니다."); return }
        val requests = queue ?: Volley.newRequestQueue(context.applicationContext).also { queue = it }
        val request = object : StringRequest(Request.Method.POST, "$base/$endpoint", { success(it) },
            { error("서버 연결에 실패했습니다. 연결 상태와 서버 설정을 확인해 주세요.") }) {
            override fun getParams(): Map<String, String> = params
        }
        request.tag = tag
        request.setShouldCache(false)
        // 가입·QR 연결을 중복 전송하지 않도록 자동 재시도를 끕니다.
        request.retryPolicy = DefaultRetryPolicy(10_000, 0, 1f)
        requests.add(request)
    }
    fun cancel(tag: Any) { queue?.cancelAll(tag) }
}
