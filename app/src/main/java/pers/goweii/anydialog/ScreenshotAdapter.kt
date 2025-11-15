package pers.goweii.anydialog

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import pers.goweii.anydialog.db.ScreenshotRecord
import java.text.SimpleDateFormat
import java.util.*

class ScreenshotAdapter(private val records: List<ScreenshotRecord>) : RecyclerView.Adapter<ScreenshotAdapter.ViewHolder>() {

    private var onDeleteClickListener: ((ScreenshotRecord) -> Unit)? = null

    fun setOnDeleteClickListener(listener: ((ScreenshotRecord) -> Unit)?) {
        onDeleteClickListener = listener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_screenshot_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        holder.bind(record)
    }

    override fun getItemCount(): Int = records.size

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.imageView)
        private val timestampText: TextView = itemView.findViewById(R.id.timestampText)
        private val pathText: TextView = itemView.findViewById(R.id.pathText)
        private val deleteBtn: Button = itemView.findViewById(R.id.deleteBtn)

        fun bind(record: ScreenshotRecord) {
            // 加载图片
            Glide.with(itemView.context).load(record.imagePath).into(imageView)

            // 格式化时间戳
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val date = Date(record.timestamp)
            timestampText.text = sdf.format(date)

            pathText.text = record.imagePath

            deleteBtn.setOnClickListener {
                onDeleteClickListener?.invoke(record)
            }
        }
    }
}