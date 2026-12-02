package com.example.smcart

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** 로컬 시연 장바구니·마지막 영수증만 저장하며 실제 결제를 생성하지 않습니다. */
object CartRepository {
    private fun prefs(context: Context) = context.getSharedPreferences("smcart_demo", Context.MODE_PRIVATE)
    fun demoItems(): ArrayList<BasketVO> = arrayListOf(
        BasketVO(1,"R.drawable.carrot",3600,"[데모] 세척당근"),
        BasketVO(2,"R.drawable.greenonion",4200,"[데모] 대파"),
        BasketVO(1,"R.drawable.snack",3800,"[데모] 스낵"))
    fun parse(response: String): ArrayList<BasketVO> {
        val array = JSONArray(response)
        require(array.length() <= 500)
        return ArrayList((0 until array.length()).map { index ->
            val row = array.getJSONObject(index)
            // getLong은 소수를 잘라낼 수 있으므로 정수 문자열로 엄격히 확인합니다.
            val count = requireNotNull(row.get("prod_cnt").toString().toLongOrNull())
            val price = requireNotNull(row.get("prod_price").toString().toLongOrNull())
            require(count in 1..CartRules.MAX_QUANTITY.toLong() && price in 0..1_000_000_000L)
            BasketVO(count.toInt(),row.optString("prod_img"),price.toInt(),row.getString("prod_name"))
        })
    }
    private fun encode(items: List<BasketVO>): String = JSONArray().apply {
        items.forEach { put(JSONObject().put("prod_cnt",it.cnt).put("prod_img",it.img).put("prod_price",it.price).put("prod_name",it.name)) }
    }.toString()
    fun load(context: Context, receipt: Boolean = false): ArrayList<BasketVO> {
        val raw = prefs(context).getString(if(receipt) "receipt" else "cart",null)
        return if(raw==null) { if(receipt) arrayListOf() else demoItems() }
        else try { parse(raw) } catch (_: Exception) { arrayListOf() }
    }
    fun save(context: Context, items: List<BasketVO>) {
        if(BuildConfig.DEMO_MODE) prefs(context).edit().putString("cart",encode(items)).apply()
    }
    /** 결제 승인 API가 저장소에 없으므로 데모에서만 로컬 영수증을 생성합니다. */
    fun checkout(context: Context): Boolean {
        if(!BuildConfig.DEMO_MODE) return false
        val items=load(context); if(items.isEmpty()) return false
        prefs(context).edit().putString("receipt",encode(items)).putString("cart","[]").apply()
        return true
    }
}
