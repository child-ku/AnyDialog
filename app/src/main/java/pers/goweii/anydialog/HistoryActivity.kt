package pers.goweii.anydialog

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import per.goweii.anydialog.AnyDialog
import pers.goweii.anydialog.adapter.HistoryAdapter
import pers.goweii.anydialog.db.DbManager
import pers.goweii.anydialog.entity.GameRecord
// import pers.goweii.anydialog.db.gen.GameRecordDao

class HistoryActivity : AppCompatActivity() {

    private lateinit var rvHistory: RecyclerView
    private lateinit var btnBack: Button
    private lateinit var btnClear: Button
    private lateinit var adapter: HistoryAdapter
    // private lateinit var dao: GameRecordDao

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        initView()
        initData()
        initListener()
    }

    private fun initView() {
        rvHistory = findViewById(R.id.rv_history)
        btnBack = findViewById(R.id.btn_back)
        btnClear = findViewById(R.id.btn_clear)

        adapter = HistoryAdapter()
        rvHistory.layoutManager = LinearLayoutManager(this)
        rvHistory.adapter = adapter
    }

    private fun initData() {
        // GameRecordDao相关代码暂时注释
        /*
        dao = DbManager.get().getDaoSession().gameRecordDao
        val records = dao.queryBuilder()
            .orderDesc(GameRecordDao.Properties.StartTime)
            .list()
        adapter.setData(records)
        */
        adapter.setData(ArrayList())
    }

    private fun initListener() {
        btnBack.setOnClickListener {
            finish()
        }

        btnClear.setOnClickListener {
            showClearDialog()
        }

        adapter.setOnDeleteClickListener(object : HistoryAdapter.OnDeleteClickListener {
            override fun onDeleteClick(record: GameRecord) {
                showDeleteDialog(record)
            }
        })
    }

    private fun showDeleteDialog(record: GameRecord) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete
            clickDismiss(R.id.btn_cancel)
            bindData {
                find<Button>(R.id.btn_confirm)?.setOnClickListener {
                    // dao.delete(record)
                    initData()
                    dismiss()
                }
            }
        }.show()
    }

    private fun showClearDialog() {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete
            bindData {
                find<Button>(R.id.btn_confirm)?.setOnClickListener {
                    // dao.deleteAll()
                    initData()
                    dismiss()
                }
                find<Button>(R.id.btn_cancel)?.setOnClickListener {
                    dismiss()
                }
                find<android.widget.TextView>(R.id.tv_title)?.text = "清空确认"
                find<android.widget.TextView>(R.id.tv_content)?.text = "确定要清空所有游戏记录吗？"
            }
        }.show()
    }
}
