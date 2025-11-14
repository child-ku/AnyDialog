package pers.goweii.anydialog

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.media.MediaPlayer
import android.os.Bundle
import android.os.IBinder
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog
import pers.goweii.anydialog.greendao.DaoMaster
import pers.goweii.anydialog.greendao.DaoSession
import pers.goweii.anydialog.greendao.RecordDao
import java.io.IOException

class MainActivity : AppCompatActivity() {

    private val REQUEST_PERMISSIONS = 1
    private val permissions = arrayOf(
        Manifest.permission.RECORD_AUDIO,
        Manifest.permission.WRITE_EXTERNAL_STORAGE,
        Manifest.permission.READ_EXTERNAL_STORAGE
    )

    private lateinit var recordAdapter: RecordAdapter
    private lateinit var daoSession: DaoSession
    private lateinit var recordDao: RecordDao

    private var recorderService: RecorderService? = null
    private var isBound = false

    private var mediaPlayer: MediaPlayer? = null
    private var currentPlayingRecord: Record? = null

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            val binder = service as RecorderService.RecorderBinder
            recorderService = binder.getService()
            isBound = true
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            isBound = false
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        initDatabase()
        initRecyclerView()
        bindService()
        fab_record.setOnClickListener {
            checkPermissions()
        }
    }

    private fun initDatabase() {
        val helper = DaoMaster.DevOpenHelper(this, "record-db")
        val db = helper.writableDatabase
        val daoMaster = DaoMaster(db)
        daoSession = daoMaster.newSession()
        recordDao = daoSession.recordDao
    }

    private fun initRecyclerView() {
        rv_records.layoutManager = LinearLayoutManager(this)
        recordAdapter = RecordAdapter(this, object : RecordAdapter.OnItemClickListener {
            override fun onPlayClick(record: Record) {
                playRecord(record)
            }

            override fun onDeleteClick(record: Record) {
                showDeleteDialog(record)
            }
        })
        rv_records.adapter = recordAdapter
        loadRecords()
    }

    private fun bindService() {
        val intent = Intent(this, RecorderService::class.java)
        bindService(intent, serviceConnection, BIND_AUTO_CREATE)
    }

    private fun checkPermissions() {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
            requestPermissions(permissions, REQUEST_PERMISSIONS)
        } else {
            startRecording()
        }
    }

    private fun startRecording() {
        try {
            recorderService?.startRecording()
            Toast.makeText(this, "开始录音", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "录音失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun playRecord(record: Record) {
        try {
            mediaPlayer?.release()
            mediaPlayer = MediaPlayer()
            mediaPlayer?.setDataSource(record.path)
            mediaPlayer?.prepare()
            mediaPlayer?.start()
            currentPlayingRecord = record
            Toast.makeText(this, "开始播放", Toast.LENGTH_SHORT).show()
        } catch (e: IOException) {
            e.printStackTrace()
            Toast.makeText(this, "播放失败: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showDeleteDialog(record: Record) {
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete
            bindData {
                find<android.widget.TextView>(R.id.tv_title)?.text = "删除录音"
                find<android.widget.TextView>(R.id.tv_content)?.text = "确定要删除这条录音吗？"
                find<android.widget.Button>(R.id.btn_confirm)?.setOnClickListener {
                    deleteRecord(record)
                    dismiss()
                }
                find<android.widget.Button>(R.id.btn_cancel)?.setOnClickListener {
                    dismiss()
                }
            }
        }.show()
    }

    private fun deleteRecord(record: Record) {
        recordDao.delete(record)
        loadRecords()
        Toast.makeText(this, "删除成功", Toast.LENGTH_SHORT).show()
    }

    private fun loadRecords() {
        val records = recordDao.loadAll()
        recordAdapter.setRecords(records)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_PERMISSIONS) {
            var allGranted = true
            for (result in grantResults) {
                if (result != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                    allGranted = false
                    break
                }
            }
            if (allGranted) {
                startRecording()
            } else {
                Toast.makeText(this, "需要录音和存储权限", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (isBound) {
            unbindService(serviceConnection)
        }
        mediaPlayer?.release()
    }
}
