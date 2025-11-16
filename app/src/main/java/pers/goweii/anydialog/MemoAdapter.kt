package pers.goweii.anydialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MemoAdapter(private val context: Context, private val memos: MutableList<Memo>) :
    RecyclerView.Adapter<MemoAdapter.MemoViewHolder>() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
    var onDeleteClickListener: ((Memo, Int) -> Unit)? = null

    class MemoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvContent: TextView = itemView.findViewById(R.id.tv_content)
        val tvTime: TextView = itemView.findViewById(R.id.tv_time)
        val btnDelete: View = itemView.findViewById(R.id.btn_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemoViewHolder {
        val view = LayoutInflater.from(context).inflate(R.layout.item_memo, parent, false)
        return MemoViewHolder(view)
    }

    override fun onBindViewHolder(holder: MemoViewHolder, position: Int) {
        val memo = memos[position]
        holder.tvContent.text = memo.content
        holder.tvTime.text = dateFormat.format(Date(memo.time))
        holder.btnDelete.setOnClickListener {
            onDeleteClickListener?.invoke(memo, position)
        }
    }

    override fun getItemCount(): Int {
        return memos.size
    }

    fun addMemo(memo: Memo) {
        memos.add(0, memo)
        notifyItemInserted(0)
    }

    fun removeMemo(position: Int) {
        memos.removeAt(position)
        notifyItemRemoved(position)
    }
}