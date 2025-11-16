package pers.goweii.anydialog

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.android.synthetic.main.activity_history.*
import per.goweii.anydialog.AnyDialog

class HistoryActivity : AppCompatActivity() {

    private lateinit var historyList: MutableList<CalculationHistory>
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        // 初始化历史记录列表
        historyList = intent.getParcelableArrayListExtra<CalculationHistory>("historyList")?.toMutableList() ?: mutableListOf()

        // 初始化适配器
        adapter = HistoryAdapter(this, historyList, 
            onDeleteListener = { position ->
                // 显示删除提示框
                showDeleteDialog(position)
            },
            onCopyListener = { result ->
                // 复制结果到剪贴板
                CalculatorActivity.copyToClipboard(this, result)
            }
        )

        rv_history.layoutManager = LinearLayoutManager(this)
        rv_history.adapter = adapter

        // 设置清空按钮点击事件
        btn_clear_all.setOnClickListener {
            showClearAllDialog()
        }
    }

    private fun showDeleteDialog(position: Int) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete_confirm
            clickDismiss(R.id.tv_cancel)
            bindData {
                // 设置提示内容
                find<androidx.appcompat.widget.AppCompatTextView>(R.id.tv_message)?.text = "确定要删除这条记录吗？"
                // 设置确认按钮点击事件
                find<androidx.appcompat.widget.AppCompatButton>(R.id.btn_confirm)?.setOnClickListener {
                    // 删除记录
                    adapter.removeItem(position)
                    dismiss()
                    Toast.makeText(this@HistoryActivity, "删除成功", Toast.LENGTH_SHORT).show()
                }
            }
        }.show()
    }

    private fun showClearAllDialog() {
        if (historyList.isEmpty()) {
            Toast.makeText(this, "历史记录为空", Toast.LENGTH_SHORT).show()
            return
        }

        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete_confirm
            clickDismiss(R.id.tv_cancel)
            bindData {
                // 设置提示内容
                find<androidx.appcompat.widget.AppCompatTextView>(R.id.tv_message)?.text = "确定要清空所有历史记录吗？"
                // 设置确认按钮点击事件
                find<androidx.appcompat.widget.AppCompatButton>(R.id.btn_confirm)?.setOnClickListener {
                    // 清空所有记录
                    adapter.clearAll()
                    dismiss()
                    Toast.makeText(this@HistoryActivity, "清空成功", Toast.LENGTH_SHORT).show()
                }
            }
        }.show()
    }

    override fun onBackPressed() {
        // 返回时将更新后的历史记录传递回去
        val intent = Intent()
        intent.putParcelableArrayListExtra("historyList", ArrayList(historyList))
        setResult(RESULT_OK, intent)
        super.onBackPressed()
    }
}
