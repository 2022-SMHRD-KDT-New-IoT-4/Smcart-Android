package com.example.smcart

import android.widget.ImageView
import com.bumptech.glide.Glide

/** 이미지 문자열을 정수로 강제 변환하지 않고 drawable·HTTPS URL로 나누어 처리합니다. */
fun bindProductImage(view: ImageView, path: String) {
    val local = path.removePrefix("R.drawable.")
    val name = local.substringBeforeLast('.',local)
    val id = if(Regex("[a-z][a-z0-9_]*").matches(name)) view.resources.getIdentifier(name,"drawable",view.context.packageName) else 0
    val source: Any = if(path.startsWith("https://")) path else if(id!=0) id else R.drawable.carrot
    Glide.with(view).load(source).error(R.drawable.carrot).into(view)
}
