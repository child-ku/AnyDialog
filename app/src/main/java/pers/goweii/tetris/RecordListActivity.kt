package pers.goweii.tetris

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.android.synthetic.main.activity_record_list.*
import pers.goweii.tetris.db.GameRecordDbHelper
import pers.goweii.tetris.model.GameRecord

class RecordListActivity : AppCompatActivity() {

    private lateinit var dbHelper: GameRecordDbHelper
    private lateinit var adapter: RecordAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record_list)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        
        dbHelper = GameRecordDbHelper(this)
        val records = dbHelper.getAllRecords()
        
        adapter = RecordAdapter(records) {
            // TODO: 实现记录点击事件
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}

class RecordAdapter(
    private val records: List<GameRecord>,
    private val onItemClick: (GameRecord) -> Unit
) : androidx.recyclerview.widget.RecyclerView.Adapter<RecordAdapter.ViewHolder>() {

    inner class ViewHolder(itemView: android.view.View) : androidx.recyclerview.widget.RecyclerView.ViewHolder(itemView) {
        fun bind(record: GameRecord) {
            itemView.findViewById<android.widget.TextView>(R.id.tv_time).text = 
                java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault())
                    .format(java.util.Date(record.time))
            itemView.findViewById<android.widget.TextView>(R.id.tv_score).text = "Score: ${record.score}"
            itemView.findViewById<android.widget.TextView>(R.id.tv_level).text = "Level: ${record.level}"
            itemView.findViewById<android.widget.TextView>(R.id.tv_lines).text = "Lines: ${record.lines}"
            itemView.findViewById<android.widget.Button>(R.id.btn_playback).setOnClickListener {
                // TODO: 实现回放功能
            }
            itemView.findViewById<android.widget.Button>(R.id.btn_delete).setOnClickListener {
                pers.goweii.anydialog.AnyDialog(itemView.context) {
                    contentRes = R.layout.dialog_confirm
                    dataBind = {
                        findViewById<android.widget.TextView>(R.id.tv_message).text = "确定要删除这条记录吗？"
                        findViewById<android.widget.Button>(R.id.btn_cancel).setOnClickListener {
                            dismiss()
                        }
                        findViewById<android.widget.Button>(R.id.btn_confirm).setOnClickListener {
                            // 更新列表
                            dismiss()
                        }
                    }
                }.show()
            }
        }
    }

    override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
        val view = android.view.LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount() = records.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(records[position])
    }
}