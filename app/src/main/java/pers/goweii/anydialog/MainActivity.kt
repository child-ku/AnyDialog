package pers.goweii.anydialog

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.recyclerview.widget.LinearLayoutManager
import android.widget.Toast
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog

class MainActivity : AppCompatActivity() {

    private val memos = mutableListOf<Memo>()
    private lateinit var adapter: MemoAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        // 初始化列表
        rv_memos.layoutManager = LinearLayoutManager(this)
        adapter = MemoAdapter(this, memos)
        rv_memos.adapter = adapter
        
        // 设置删除监听
        adapter.onDeleteClickListener = { memo, position ->
            showDeleteDialog(memo, position)
        }
        
        // 设置添加按钮监听
        btn_add.setOnClickListener {
            val content = et_memo.text.toString().trim()
            if (content.isNotEmpty()) {
                val memo = Memo(System.currentTimeMillis(), content, System.currentTimeMillis())
                adapter.addMemo(memo)
                et_memo.text.clear()
                Toast.makeText(this, "添加成功", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "请输入备忘内容", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    /**
     * 显示删除确认对话框
     */
    private fun showDeleteDialog(memo: Memo, position: Int) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete
            clickDismiss(R.id.btn_cancel)
            click(R.id.btn_delete) {
                adapter.removeMemo(position)
                dismiss()
            }
        }.show()
    }
}
