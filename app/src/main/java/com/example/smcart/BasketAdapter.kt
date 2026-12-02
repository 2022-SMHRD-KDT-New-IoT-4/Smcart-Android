package com.example.smcart

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.recyclerview.widget.RecyclerView

/** 수량·삭제를 모델에 먼저 반영해 스크롤과 재바인딩 후에도 같은 값을 보여 줍니다. */
class BasketAdapter(context: Context, private val data: ArrayList<BasketVO>,
    private val changed: () -> Unit = {}) : RecyclerView.Adapter<BasketAdapter.ViewHolder>() {
    inner class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvProdName)
        val count: TextView = view.findViewById(R.id.tvProdCnt)
        val price: TextView = view.findViewById(R.id.tvProdPrice)
        val image: ImageView = view.findViewById(R.id.imgProd)
        val plus: ImageView = view.findViewById(R.id.imgPlus)
        val minus: ImageView = view.findViewById(R.id.imgMinus)
        val trash: ImageButton = view.findViewById(R.id.btnTrashcan)
        val heart: ImageButton = view.findViewById(R.id.btnHeart)
        val check: CheckBox = view.findViewById(R.id.btnProdCheck)
        init {
            plus.contentDescription="수량 증가"; minus.contentDescription="수량 감소"; trash.contentDescription="상품 삭제"
            plus.setOnClickListener { changeQuantity(1) }; minus.setOnClickListener { changeQuantity(-1) }
            trash.setOnClickListener {
                val index=bindingAdapterPosition
                if(index!=RecyclerView.NO_POSITION && BuildConfig.DEMO_MODE) {
                    data.removeAt(index);notifyItemRemoved(index);changed()
                }
            }
        }
        private fun changeQuantity(delta: Int) {
            val index=bindingAdapterPosition
            if(index==RecyclerView.NO_POSITION || !BuildConfig.DEMO_MODE) return
            data[index]=data[index].copy(cnt=CartRules.quantity(data[index].cnt,delta))
            notifyItemChanged(index);changed()
        }
    }
    override fun onCreateViewHolder(parent: ViewGroup, type: Int)=ViewHolder(LayoutInflater.from(parent.context).inflate(R.layout.basket_list,parent,false))
    override fun getItemCount()=data.size
    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item=data[position]
        holder.name.text=item.name;holder.count.text=item.cnt.toString()
        holder.price.text=(item.price.toLong()*item.cnt).toString();bindProductImage(holder.image,item.img)
        holder.plus.setImageResource(R.drawable.icon_plus);holder.minus.setImageResource(R.drawable.icon_minus)
        holder.trash.setImageResource(R.drawable.trash_gray);holder.heart.setImageResource(R.drawable.heart_gray)
        // 서버 수정 API의 계약이 없으므로 실제 모드에서 로컬 변경을 서버 반영처럼 표시하지 않습니다.
        holder.plus.isEnabled=BuildConfig.DEMO_MODE;holder.minus.isEnabled=BuildConfig.DEMO_MODE;holder.trash.isEnabled=BuildConfig.DEMO_MODE
        holder.heart.isEnabled=false;holder.check.isEnabled=false;holder.check.isChecked=false
    }
}
