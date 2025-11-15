package pers.goweii.anydialog.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import pers.goweii.anydialog.R
import pers.goweii.anydialog.entity.GameRecord

class HistoryAdapter : RecyclerView.Adapter<HistoryAdapter.ViewHolder>() {

    private var mData: List<GameRecord> = ArrayList()
    private var mOnItemClickListener: OnItemClickListener? = null
    private var mOnDeleteClickListener: OnDeleteClickListener? = null

    fun setData(data: List<GameRecord>) {
        mData = data
        notifyDataSetChanged()
    }

    fun setOnItemClickListener(listener: OnItemClickListener) {
        mOnItemClickListener = listener
    }

    fun setOnDeleteClickListener(listener: OnDeleteClickListener) {
        mOnDeleteClickListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = mData[position]
        holder.tvDate.text = record.date
        holder.tvBlack.text = record.blackName
        holder.tvWhite.text = record.whiteName
        holder.tvDuration.text = "用时：${formatDuration(record.duration)}"

        when (record.winner) {
            0 -> holder.tvWinner.text = "${record.blackName}胜"
            1 -> holder.tvWinner.text = "${record.whiteName}胜"
            2 -> holder.tvWinner.text = "和局"
        }

        holder.itemView.setOnClickListener {
            mOnItemClickListener?.onItemClick(record)
        }

        holder.ivDelete.setOnClickListener {
            mOnDeleteClickListener?.onDeleteClick(record)
        }
    }

    override fun getItemCount(): Int {
        return mData.size
    }

    private fun formatDuration(duration: Long): String {
        val minutes = (duration / 1000 / 60).toInt()
        val seconds = (duration / 1000 % 60).toInt()
        return String.format("%02d分%02d秒", minutes, seconds)
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvDate: TextView = itemView.findViewById(R.id.tv_date)
        val tvBlack: TextView = itemView.findViewById(R.id.tv_black)
        val tvWhite: TextView = itemView.findViewById(R.id.tv_white)
        val tvWinner: TextView = itemView.findViewById(R.id.tv_winner)
        val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
        val ivDelete: ImageView = itemView.findViewById(R.id.iv_delete)
    }

    interface OnItemClickListener {
        fun onItemClick(record: GameRecord)
    }

    interface OnDeleteClickListener {
        fun onDeleteClick(record: GameRecord)
    }
}