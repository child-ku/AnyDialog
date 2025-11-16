package pers.goweii.linkgame

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import per.goweii.anydialog.AnyDialog
import pers.goweii.linkgame.databinding.ActivityRecordsBinding
import pers.goweii.linkgame.databinding.ItemRecordBinding
import java.util.ArrayList

class RecordsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRecordsBinding
    private lateinit var prefs: SharedPreferences
    private lateinit var records: ArrayList<GameRecord>
    private lateinit var adapter: RecordsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecordsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        prefs = getSharedPreferences("link_game", Context.MODE_PRIVATE)
        records = getGameRecords()

        binding.rvRecords.layoutManager = LinearLayoutManager(this)
        adapter = RecordsAdapter(records, this::onRecordDelete)
        binding.rvRecords.adapter = adapter

        binding.btnBack.setOnClickListener {
            finish()
        }
    }

    private fun onRecordDelete(position: Int) {
        // 使用AnyDialog库显示删除提示框
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            content = "确定要删除这条记录吗？"
            positiveText = "删除"
            negativeText = "取消"
            onPositive { dialog ->
                records.removeAt(position)
                adapter.notifyDataSetChanged()
                saveGameRecords(records)
                dialog.dismiss()
            }
            onNegative { dialog ->
                dialog.dismiss()
            }
        }.show()
    }

    private fun getGameRecords(): ArrayList<GameRecord> {
        val json = prefs.getString("records", "[]")
        val gson = com.google.gson.Gson()
        val type = object : com.google.gson.reflect.TypeToken<ArrayList<GameRecord>>() {}.type
        return gson.fromJson(json, type) ?: ArrayList()
    }

    private fun saveGameRecords(records: ArrayList<GameRecord>) {
        val editor = prefs.edit()
        val gson = com.google.gson.Gson()
        val json = gson.toJson(records)
        editor.putString("records", json)
        editor.apply()
    }
}

class RecordsAdapter(
    private val records: ArrayList<GameRecord>,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<RecordsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRecordBinding.inflate(parent.context.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater, parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        holder.binding.tvIndex.text = "${position + 1}"
        holder.binding.tvTime.text = record.getTimeString()
        holder.binding.tvTimeLeft.text = record.getTimeLeftString()
        holder.binding.tvScore.text = "${record.score}"
        holder.binding.btnDelete.setOnClickListener {
            onDelete(position)
        }
    }

    override fun getItemCount(): Int = records.size

    class ViewHolder(val binding: ItemRecordBinding) : RecyclerView.ViewHolder(binding.root)
}
