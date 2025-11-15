package pers.goweii.anydialog

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import per.goweii.anydialog.AnyDialog
import pers.goweii.anydialog.db.DBManager
import pers.goweii.anydialog.db.entity.GameRecord

import java.text.SimpleDateFormat
import java.util.*

class GameRecordsActivity : AppCompatActivity() {
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: GameRecordAdapter
    private val gameRecords: MutableList<GameRecord> = mutableListOf()
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game_records)

        recyclerView = findViewById(R.id.rv_game_records)
        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = GameRecordAdapter(gameRecords)
        adapter.setOnItemClickListener(object : GameRecordAdapter.OnItemClickListener {
            override fun onItemClick(position: Int) {
                replayGame(gameRecords[position])
            }

            override fun onItemLongClick(position: Int) {
                deleteGameRecord(position)
            }
        })
        recyclerView.adapter = adapter

        findViewById<View>(R.id.btn_back).setOnClickListener { finish() }

        loadGameRecords()
    }

    private fun loadGameRecords() {
        val dao = DBManager.getDaoSession()?.gameRecordDao
        val records = dao?.loadAll() ?: return
        gameRecords.clear()
        gameRecords.addAll(records.reversed()) // 按时间倒序显示
        adapter.notifyDataSetChanged()
    }

    private fun replayGame(record: GameRecord) {
        val intent = Intent(this, ReplayActivity::class.java)
        intent.putExtra("record_id", record.id)
        startActivity(intent)
    }

    private fun deleteGameRecord(position: Int) {
        val record = gameRecords[position]
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_def
            dataBind = {
                // 可以在这里设置对话框内容
            }
            positiveClick { dialog ->
                val dao = DBManager.getDaoSession()?.gameRecordDao
                dao?.delete(record)
                gameRecords.removeAt(position)
                adapter.notifyItemRemoved(position)
                dialog.dismiss()
            }
            negativeClick { dialog ->
                dialog.dismiss()
            }
        }.show()
    }

    class GameRecordAdapter(private val records: List<GameRecord>) :
        RecyclerView.Adapter<GameRecordAdapter.ViewHolder>() {
        private var onItemClickListener: OnItemClickListener? = null

        fun setOnItemClickListener(listener: OnItemClickListener) {
            onItemClickListener = listener
        }

        interface OnItemClickListener {
            fun onItemClick(position: Int)
            fun onItemLongClick(position: Int)
        }

        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = android.view.LayoutInflater.from(parent.context)
                .inflate(R.layout.item_game_record, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val record = records[position]
            holder.tvIndex.text = "${position + 1}"
            holder.tvStartTime.text = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA).format(Date(record.startTime))
            holder.tvDuration.text = formatDuration(record.duration)
            holder.tvWinner.text = when (record.winner) {
                ChessBoard.RED -> "红方胜"
                ChessBoard.BLACK -> "黑方胜"
                else -> "平局"
            }
            holder.itemView.setOnClickListener { onItemClickListener?.onItemClick(position) }
            holder.itemView.setOnLongClickListener { onItemClickListener?.onItemLongClick(position); true }
        }

        private fun formatDuration(millis: Long): String {
            val seconds = millis / 1000
            val h = seconds / 3600
            val m = (seconds % 3600) / 60
            val s = seconds % 60
            return String.format(Locale.CHINA, "%02d:%02d:%02d", h, m, s)
        }

        override fun getItemCount(): Int { return records.size }

        class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvIndex: TextView = itemView.findViewById(R.id.tv_index)
            val tvStartTime: TextView = itemView.findViewById(R.id.tv_start_time)
            val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
            val tvWinner: TextView = itemView.findViewById(R.id.tv_winner)
        }
    }
}
