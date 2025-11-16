package pers.goweii.anydialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class HistoryAdapter(
    private val context: Context,
    private val historyList: MutableList<CalculationHistory>,
    private val onDeleteListener: (Int) -> Unit,
    private val onCopyListener: (String) -> Unit
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvExpression: TextView = itemView.findViewById(R.id.tv_expression)
        val tvResult: TextView = itemView.findViewById(R.id.tv_result)
        val ivCopy: ImageView = itemView.findViewById(R.id.iv_copy)
        val ivDelete: ImageView = itemView.findViewById(R.id.iv_delete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val itemView = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(itemView)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val history = historyList[position]
        holder.tvExpression.text = history.expression
        holder.tvResult.text = history.result

        holder.ivCopy.setOnClickListener {
            onCopyListener(history.result)
        }

        holder.ivDelete.setOnClickListener {
            onDeleteListener(position)
        }
    }

    override fun getItemCount(): Int {
        return historyList.size
    }

    fun removeItem(position: Int) {
        historyList.removeAt(position)
        notifyItemRemoved(position)
        notifyItemRangeChanged(position, historyList.size)
    }

    fun clearAll() {
        historyList.clear()
        notifyDataSetChanged()
    }
}
