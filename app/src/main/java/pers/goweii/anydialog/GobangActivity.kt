package pers.goweii.anydialog

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import pers.goweii.anydialog.view.GobangView
import pers.goweii.anydialog.db.DbManager
import pers.goweii.anydialog.entity.GameRecord
// import pers.goweii.anydialog.db.gen.GameRecordDao
import java.text.SimpleDateFormat
import java.util.*

class GobangActivity : AppCompatActivity() {

    private lateinit var gobangView: GobangView
    private lateinit var tvStatus: TextView
    private lateinit var btnBack: Button
    private lateinit var btnHistory: Button
    private lateinit var btnRestart: Button
    private lateinit var btnUndo: Button
    private lateinit var btnDraw: Button

    private var startTime: Long = 0
    private var endTime: Long = 0
    private val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_gobang)

        initView()
        initListener()
        startTime = System.currentTimeMillis()
    }

    private fun initView() {
        gobangView = findViewById(R.id.gobang_view)
        tvStatus = findViewById(R.id.tv_status)
        btnBack = findViewById(R.id.btn_back)
        btnHistory = findViewById(R.id.btn_history)
        btnRestart = findViewById(R.id.btn_restart)
        btnUndo = findViewById(R.id.btn_undo)
        btnDraw = findViewById(R.id.btn_draw)
    }

    private fun initListener() {
        btnBack.setOnClickListener {
            finish()
        }

        btnHistory.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }

        btnRestart.setOnClickListener {
            restartGame()
        }

        btnUndo.setOnClickListener {
            gobangView.undo()
        }

        btnDraw.setOnClickListener {
            endGame(2)
        }

        gobangView.setOnGameOverListener(object : GobangView.OnGameOverListener {
            override fun onGameOver(winner: Int) {
                endTime = System.currentTimeMillis()
                when (winner) {
                    1 -> tvStatus.text = "黑方获胜"
                    2 -> tvStatus.text = "白方获胜"
                    else -> tvStatus.text = "和局"
                }
                // 保存游戏记录暂时注释
                /*
                val record = GameRecord()
                record.startTime = startTime
                record.endTime = endTime
                record.duration = endTime - startTime
                record.winner = winner
                record.date = sdf.format(Date(endTime))
                DbManager.get().gameRecordDao.insert(record)
                */
            }
        })

        gobangView.setOnPlayerChangedListener(object : GobangView.OnPlayerChangedListener {
            override fun onPlayerChanged(player: Int) {
                tvStatus.text = "当前：${if (player == 1) "黑方" else "白方"}下棋"
            }
        })
    }

    private fun restartGame() {
        gobangView.restart()
        startTime = System.currentTimeMillis()
    }

    private fun endGame(winner: Int) {
        endTime = System.currentTimeMillis()
        val duration = endTime - startTime

        val record = GameRecord()
        record.startTime = startTime
        record.endTime = endTime
        record.duration = duration
        record.winner = winner
        // 保存游戏记录暂时注释
        /*
        record.blackName = "黑方"
        record.whiteName = "白方"
        record.date = sdf.format(Date(startTime))

        val dao = DbManager.get().getDaoSession().gameRecordDao
        dao.insert(record)
        */
    }
}