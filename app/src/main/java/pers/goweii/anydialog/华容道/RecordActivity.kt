package pers.goweii.anydialog.华容道

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import per.goweii.anydialog.AnyDialog
import pers.goweii.anydialog.R

class RecordActivity : AppCompatActivity() {

    private lateinit var rvRecords: RecyclerView
    private lateinit var adapter: RecordAdapter
    private var records: List<GameRecordEntity> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record)

        rvRecords = findViewById(R.id.rv_records)
        rvRecords.layoutManager = LinearLayoutManager(this)
        adapter = RecordAdapter(emptyList()) {
            showDeleteConfirm(it)
        }
        rvRecords.adapter = adapter

        loadRecords()
    }

    private fun loadRecords() {
        GlobalScope.launch(Dispatchers.IO) {
            records = GameDatabase.getInstance(applicationContext).recordDao().getAllRecords()
            withContext(Dispatchers.Main) {
                adapter.updateData(records)
            }
        }
    }

    private fun showDeleteConfirm(record: GameRecordEntity) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete_confirm
            clickDismiss(R.id.btn_cancel)
            bindData { 
                find<TextView>(R.id.tv_content)?.text = "确定要删除这条记录吗？"
                find<Button>(R.id.btn_confirm)?.setOnClickListener { 
                    deleteRecord(record)
                    dismiss()
                }
            }
        }.show()
    }

    private fun deleteRecord(record: GameRecordEntity) {
        GlobalScope.launch(Dispatchers.IO) {
            GameDatabase.getInstance(applicationContext).recordDao().deleteRecord(record.id)
            withContext(Dispatchers.Main) {
                records = records.filter { it.id != record.id }
                adapter.updateData(records)
                Toast.makeText(this@RecordActivity, "记录已删除", Toast.LENGTH_SHORT).show()
            }
        }
    }

    inner class RecordAdapter(
        private var data: List<GameRecordEntity>,
        private val onDeleteClick: (GameRecordEntity) -> Unit
    ) : RecyclerView.Adapter<RecordAdapter.ViewHolder>() {

        fun updateData(newData: List<GameRecordEntity>) {
            data = newData
            notifyDataSetChanged()
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_record, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val record = data[position]
            holder.bind(record)
        }

        override fun getItemCount() = data.size

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            fun bind(record: GameRecordEntity) {
                val tvIndex = itemView.findViewById<TextView>(R.id.tv_index)
                val tvTime = itemView.findViewById<TextView>(R.id.tv_time)
                val tvMoves = itemView.findViewById<TextView>(R.id.tv_moves)
                val tvDate = itemView.findViewById<TextView>(R.id.tv_date)
                val tvResult = itemView.findViewById<TextView>(R.id.tv_result)
                val btnDelete = itemView.findViewById<Button>(R.id.btn_delete)

                tvIndex.text = "#${adapterPosition + 1}"

                val minutes = (record.time / 1000) / 60
                val seconds = (record.time / 1000) % 60
                tvTime.text = String.format("时间: %02d:%02d", minutes, seconds)

                tvMoves.text = "步数: ${record.moves}"

                val date = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.CHINA)
                    .format(java.util.Date(record.timestamp))
                tvDate.text = date

                tvResult.text = if (record.isWin) "胜利" else "失败"
                tvResult.setTextColor(
                    if (record.isWin)
                        getColor(R.color.colorAccent)
                    else
                        getColor(R.color.colorRed)
                )

                btnDelete.setOnClickListener { onDeleteClick(record) }
            }
        }
    }
}
