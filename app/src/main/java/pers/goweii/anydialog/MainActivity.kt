package pers.goweii.anydialog

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Bundle
import android.os.Environment
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog
import java.io.File
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val REQUEST_PERMISSIONS = 1
    private val PERMISSIONS = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.READ_EXTERNAL_STORAGE
    )

    private var mediaRecorder: MediaRecorder? = null
    private var mediaPlayer: MediaPlayer? = null
    private var isRecording = false
    private var isPlaying = false
    private var currentRecording: File? = null
    private var timerHandler = Handler(Looper.getMainLooper())
    private var startTime = 0L

    private lateinit var recordingsAdapter: RecordingsAdapter
    private val recordingsList = mutableListOf<RecordingItem>()

    // 录音数据类
    data class RecordingItem(
        var name: String,
        val date: Long,
        val duration: Long,
        var filePath: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (checkPermissions()) {
            initViews()
            loadRecordings()
        } else {
            requestPermissions()
        }
    }

    private fun checkPermissions(): Boolean {
        for (permission in PERMISSIONS) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false
            }
        }
        return true
    }

    private fun requestPermissions() {
        ActivityCompat.requestPermissions(this, PERMISSIONS, REQUEST_PERMISSIONS)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            if (checkPermissions()) {
                initViews()
                loadRecordings()
            }
        }
    }

    private fun initViews() {
        recordingsAdapter = RecordingsAdapter(recordingsList)
        rv_recordings.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = recordingsAdapter
        }

        btn_record.setOnClickListener {
            startRecording()
        }

        btn_stop.setOnClickListener {
            stopRecording()
        }
    }

    private fun startRecording() {
        if (checkPermissions()) {
            try {
                currentRecording = createRecordingFile()
                mediaRecorder = MediaRecorder().apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setOutputFile(currentRecording?.absolutePath)
                    prepare()
                    start()
                }

                isRecording = true
                btn_record.visibility = View.GONE
                btn_stop.visibility = View.VISIBLE
                startTime = System.currentTimeMillis()
                startTimer()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null

            isRecording = false
            btn_record.visibility = View.VISIBLE
            btn_stop.visibility = View.GONE
            stopTimer()

            // 保存录音到列表
            currentRecording?.let { file ->
                val duration = getFileDuration(file.absolutePath)
                recordingsList.add(0, RecordingItem(file.name, file.lastModified(), duration, file.absolutePath))
                recordingsAdapter.notifyItemInserted(0)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun createRecordingFile(): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val fileName = "REC_$timeStamp.mp4"
        val recordingsDir = File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Recordings")
        if (!recordingsDir.exists()) {
            recordingsDir.mkdirs()
        }
        return File(recordingsDir, fileName)
    }

    private fun startTimer() {
        timerHandler.post(object : Runnable {
            override fun run() {
                val elapsed = (System.currentTimeMillis() - startTime) / 1000
                val hh = elapsed / 3600
                val mm = (elapsed % 3600) / 60
                val ss = elapsed % 60
                tv_timer.text = String.format("%02d:%02d:%02d", hh, mm, ss)
                timerHandler.postDelayed(this, 1000)
            }
        })
    }

    private fun stopTimer() {
        timerHandler.removeCallbacksAndMessages(null)
        tv_timer.text = "00:00:00"
    }

    private fun loadRecordings() {
        recordingsList.clear()
        val recordingsDir = File(getExternalFilesDir(Environment.DIRECTORY_MUSIC), "Recordings")
        if (recordingsDir.exists()) {
            val files = recordingsDir.listFiles()?.sortedByDescending { it.lastModified() }
            files?.forEach { file ->
                val duration = getFileDuration(file.absolutePath)
                recordingsList.add(RecordingItem(file.name, file.lastModified(), duration, file.absolutePath))
            }
            recordingsAdapter.notifyDataSetChanged()
        }
    }

    private fun getFileDuration(filePath: String): Long {
        val mediaPlayer = MediaPlayer()
        try {
            mediaPlayer.setDataSource(filePath)
            mediaPlayer.prepare()
            return (mediaPlayer.duration / 1000).toLong()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            mediaPlayer.release()
        }
        return 0L
    }

    private inner class RecordingsAdapter(private val recordings: List<RecordingItem>) : RecyclerView.Adapter<RecordingsAdapter.ViewHolder>() {

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_recording, parent, false)
            return ViewHolder(view)
        }

        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val recording = recordings[position]
            holder.tvName.text = recording.name.replace(".mp4", "")
            holder.tvDate.text = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(recording.date))
            holder.tvDuration.text = formatDuration(recording.duration)

            holder.ivPlay.setOnClickListener {
                playRecording(recording, holder)
            }

            holder.btnMore.setOnClickListener {
                showMoreOptions(recording, position)
            }
        }

        override fun getItemCount(): Int {
            return recordings.size
        }

        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val ivPlay: ImageView = itemView.findViewById(R.id.iv_play)
            val tvName: TextView = itemView.findViewById(R.id.tv_name)
            val tvDate: TextView = itemView.findViewById(R.id.tv_date)
            val tvDuration: TextView = itemView.findViewById(R.id.tv_duration)
            val btnMore: ImageButton = itemView.findViewById(R.id.btn_more)
        }
    }

    private fun playRecording(recording: RecordingItem, holder: RecordingsAdapter.ViewHolder) {
        if (isPlaying) {
            stopPlaying()
            holder.ivPlay.setImageResource(android.R.drawable.ic_media_play)
        } else {
            try {
                mediaPlayer = MediaPlayer().apply {
                    setDataSource(recording.filePath)
                    prepare()
                    start()
                    setOnCompletionListener {
                        stopPlaying()
                        holder.ivPlay.setImageResource(android.R.drawable.ic_media_play)
                    }
                }
                isPlaying = true
                holder.ivPlay.setImageResource(android.R.drawable.ic_media_pause)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun stopPlaying() {
        mediaPlayer?.apply {
            stop()
            release()
        }
        mediaPlayer = null
        isPlaying = false
    }

    private fun showMoreOptions(recording: RecordingItem, position: Int) {
        val options = arrayOf("重命名", "删除")
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_list
            bindData {
                val rv = find<RecyclerView>(R.id.rvv)
                rv?.layoutManager = LinearLayoutManager(context)
                rv?.adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
                    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
                        val view = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
                        return object : RecyclerView.ViewHolder(view) {}
                    }

                    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                        (holder.itemView as TextView).text = options[position]
                        holder.itemView.setOnClickListener {
                            when (position) {
                                0 -> showRenameDialog(recording, this@MainActivity.recordingsList.indexOf(recording))
                                1 -> showDeleteDialog(recording, this@MainActivity.recordingsList.indexOf(recording))
                            }
                            dismiss()
                        }
                    }

                    override fun getItemCount(): Int {
                        return options.size
                    }
                }
            }
        }.show()
    }

    private fun showRenameDialog(recording: RecordingItem, position: Int) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_rename
            bindData {
                val etName = find<EditText>(R.id.et_name)
                etName?.setText(recording.name.replace(".mp4", ""))

                find<View>(R.id.btn_cancel)?.setOnClickListener {
                    dismiss()
                }

                find<View>(R.id.btn_save)?.setOnClickListener {
                    val newName = etName?.text.toString().trim()
                    if (newName.isNotEmpty()) {
                        renameRecording(recording, newName, position)
                    }
                    dismiss()
                }
            }
        }.show()
    }

    private fun renameRecording(recording: RecordingItem, newName: String, position: Int) {
        val oldFile = File(recording.filePath)
        val newFileName = "$newName.mp4"
        val newFile = File(oldFile.parent, newFileName)
        if (oldFile.renameTo(newFile)) {
            recording.name = newFileName
            recording.filePath = newFile.absolutePath
            recordingsAdapter.notifyItemChanged(position)
        }
    }

    private fun showDeleteDialog(recording: RecordingItem, position: Int) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete
            bindData {
                find<View>(R.id.tv_cancel)?.setOnClickListener {
                    dismiss()
                }
                find<View>(R.id.tv_confirm)?.setOnClickListener {
                    deleteRecording(recording, position)
                    dismiss()
                }
            }
        }.show()
    }

    private fun deleteRecording(recording: RecordingItem, position: Int) {
        val file = File(recording.filePath)
        if (file.delete()) {
            recordingsList.removeAt(position)
            recordingsAdapter.notifyItemRemoved(position)
        }
    }

    private fun formatDuration(seconds: Long): String {
        val hh = seconds / 3600
        val mm = (seconds % 3600) / 60
        val ss = seconds % 60
        return if (hh > 0) {
            String.format("%02d:%02d:%02d", hh, mm, ss)
        } else {
            String.format("%02d:%02d", mm, ss)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaRecorder?.release()
        mediaPlayer?.release()
        stopTimer()
    }
}