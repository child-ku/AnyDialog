package pers.goweii.anydialog

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog
import java.io.File
import java.util.*
import kotlin.collections.ArrayList

class MainActivity : AppCompatActivity() {

    private lateinit var drawingList: ArrayList<File>
    private lateinit var drawingAdapter: DrawingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        btn_draw.setOnClickListener {
            DrawingActivity.start(this)
        }

        btn_records.setOnClickListener {
            showDrawingRecords()
        }
    }

    override fun onResume() {
        super.onResume()
        // 更新绘画记录
    }

    private fun showDrawingRecords() {
        drawingList = ArrayList()
        val directory = getExternalFilesDir(null)
        directory?.listFiles()?.forEach { file ->
            if (file.extension == "png") {
                drawingList.add(file)
            }
        }
        // 按时间顺序排序
        drawingList.sortByDescending { it.lastModified() }

        AnyDialog(this) {
            style = AnyDialog.Style.BOTTOM
            fullscreen = true
            fitSystemWindow = true
            contentRes = R.layout.dialog_drawing_records
            clickDismiss(R.id.tv_close)
            bindData {
                val recyclerView = find<RecyclerView>(R.id.recyclerViewRecords)
                recyclerView?.layoutManager = LinearLayoutManager(context)
                drawingAdapter = DrawingAdapter(drawingList) {
                    // 点击删除
                    showDeleteDialog(it)
                }
                recyclerView?.adapter = drawingAdapter
            }
        }.show()
    }

    private fun showDeleteDialog(file: File) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete_confirm
            bindData {
                find<View>(R.id.btnConfirm)?.setOnClickListener {
                    file.delete()
                    showDrawingRecords()
                    dismiss()
                }
                find<View>(R.id.btnCancel)?.setOnClickListener {
                    dismiss()
                }
            }
        }.show()
    }

    private inner class DrawingAdapter(
        private val files: List<File>,
        private val onDelete: (File) -> Unit
    ) : RecyclerView.Adapter<DrawingAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_drawing_record, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val file = files[position]
            holder.itemView.setOnClickListener {
                // 可以添加预览功能
            }
            holder.btnDelete.setOnClickListener {
                onDelete(file)
            }
        }

        override fun getItemCount(): Int {
            return files.size
        }

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val btnDelete = itemView.findViewById<View>(R.id.btnDelete)
        }
    }
}
