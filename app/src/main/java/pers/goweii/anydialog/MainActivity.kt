package pers.goweii.anydialog

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.Point
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.view.ViewTreeObserver
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.android.synthetic.main.activity_main.*
import per.goweii.anydialog.AnyDialog
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private val GRID_SIZE = 20
    private val CELL_SIZE = 20
    private val INITIAL_SPEED = 200L

    private val snake = mutableListOf<Point>()
    private var food = Point()
    private var direction = Direction.RIGHT
    private var isGameRunning = false
    private var score = 0
    private var startTime = 0L
    private var timer = Handler(Looper.getMainLooper())
    private var speed = INITIAL_SPEED

    private lateinit var sharedPreferences: SharedPreferences
    private val gameRecords = mutableListOf<GameRecord>()

    private enum class Direction {
        UP, DOWN, LEFT, RIGHT
    }

    private data class GameRecord(
        val time: Long,
        val duration: Long,
        val score: Int
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        
        sharedPreferences = getSharedPreferences("SnakeGame", Context.MODE_PRIVATE)
        
        // 初始化游戏界面
        initGameUI()
        
        // 加载游戏记录
        loadGameRecords()
        
        // 设置按钮点击事件
        btn_start.setOnClickListener {
            startGame()
        }
        
        btn_records.setOnClickListener {
            showGameRecords()
        }
        
        btn_pause.setOnClickListener {
            pauseGame()
        }
        
        btn_reset.setOnClickListener {
            resetGame()
        }
    }
    
    private fun initGameUI() {
        // 初始化游戏画布
        game_canvas.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                game_canvas.viewTreeObserver.removeOnGlobalLayoutListener(this)
                
                // 创建游戏网格
                val width = game_canvas.width / CELL_SIZE
                val height = game_canvas.height / CELL_SIZE
                
                // 初始化蛇的位置
                val centerX = width / 2
                val centerY = height / 2
                snake.clear()
                snake.add(Point(centerX, centerY))
                snake.add(Point(centerX - 1, centerY))
                snake.add(Point(centerX - 2, centerY))
                
                // 生成初始食物
                generateFood(width, height)
                
                // 绘制初始状态
                drawGame()
            }
        })
    }
    
    private fun generateFood(width: Int, height: Int) {
        var randomX: Int
        var randomY: Int
        do {
            randomX = (0 until width).random()
            randomY = (0 until height).random()
        } while (snake.contains(Point(randomX, randomY)))
        food.set(randomX, randomY)
    }
    
    private fun drawGame() {
        // 清空画布
        game_canvas.background = null
        
        // 创建网格布局
        val gridLayout = game_canvas
        gridLayout.removeAllViews()
        
        val width = game_canvas.width / CELL_SIZE
        val height = game_canvas.height / CELL_SIZE
        
        for (y in 0 until height) {
            for (x in 0 until width) {
                val cell = View(this)
                val params = android.widget.LinearLayout.LayoutParams(CELL_SIZE, CELL_SIZE)
                
                // 绘制蛇身
                if (snake.contains(Point(x, y))) {
                    cell.setBackgroundColor(Color.GREEN)
                }
                // 绘制食物
                else if (x == food.x && y == food.y) {
                    cell.setBackgroundColor(Color.RED)
                }
                // 绘制空白格
                else {
                    cell.setBackgroundColor(Color.GRAY)
                }
                
                gridLayout.addView(cell, params)
            }
        }
    }
    
    private fun startGame() {
        if (!isGameRunning) {
            isGameRunning = true
            startTime = System.currentTimeMillis()
            timer.postDelayed(gameloop, speed)
        }
    }
    
    private val gameloop = object : Runnable {
        override fun run() {
            if (isGameRunning) {
                updateSnake()
                drawGame()
                timer.postDelayed(this, speed)
            }
        }
    }
    
    private fun updateSnake() {
        // 计算新的头部位置
        val head = snake.first()
        val newHead = Point(head)
        when (direction) {
            Direction.UP -> newHead.y--
            Direction.DOWN -> newHead.y++
            Direction.LEFT -> newHead.x--
            Direction.RIGHT -> newHead.x++
        }
        
        // 检查碰撞
        val width = game_canvas.width / CELL_SIZE
        val height = game_canvas.height / CELL_SIZE
        
        // 边界碰撞
        if (newHead.x < 0 || newHead.x >= width || newHead.y < 0 || newHead.y >= height) {
            gameOver()
            return
        }
        
        // 自身碰撞
        if (snake.contains(newHead)) {
            gameOver()
            return
        }
        
        // 移动蛇身
        snake.add(0, newHead)
        
        // 检查是否吃到食物
        if (newHead.x == food.x && newHead.y == food.y) {
            score += 10
            tv_score.text = "Score: $score"
            generateFood(width, height)
            // 提高速度
            speed = maxOf(50L, speed - 10L)
        } else {
            // 移除尾部
            snake.removeAt(snake.size - 1)
        }
    }
    
    private fun pauseGame() {
        isGameRunning = false
        timer.removeCallbacks(gameloop)
    }
    
    private fun resetGame() {
        isGameRunning = false
        timer.removeCallbacks(gameloop)
        score = 0
        tv_score.text = "Score: 0"
        direction = Direction.RIGHT
        speed = INITIAL_SPEED
        initGameUI()
    }
    
    private fun gameOver() {
        isGameRunning = false
        timer.removeCallbacks(gameloop)
        
        // 保存游戏记录
        val duration = System.currentTimeMillis() - startTime
        val record = GameRecord(System.currentTimeMillis(), duration, score)
        saveGameRecord(record)
        
        // 显示游戏结束信息
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        val durationStr = sdf.format(Date(duration))
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_game_over
            bindData {
                find<TextView>(R.id.tv_game_over_score)?.text = "Score: $score"
                find<TextView>(R.id.tv_game_over_duration)?.text = "Duration: $durationStr"
            }
            clickDismiss(R.id.btn_restart) {
                resetGame()
                startGame()
            }
            clickDismiss(R.id.btn_exit) {
                finish()
            }
        }.show()
    }
    
    private fun saveGameRecord(record: GameRecord) {
        val records = sharedPreferences.getStringSet("gameRecords", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
        val recordStr = "${record.time},${record.duration},${record.score},${sdf.format(Date(record.time))}"
        records.add(recordStr)
        sharedPreferences.edit().putStringSet("gameRecords", records).apply()
    }
    
    private fun loadGameRecords() {
        gameRecords.clear()
        val records = sharedPreferences.getStringSet("gameRecords", mutableSetOf()) ?: mutableSetOf()
        for (recordStr in records) {
            val parts = recordStr.split(",")
            if (parts.size == 4) {
                val time = parts[0].toLong()
                val duration = parts[1].toLong()
                val score = parts[2].toInt()
                gameRecords.add(GameRecord(time, duration, score))
            }
        }
        // 按时间倒序排列
        gameRecords.sortByDescending { it.time }
    }
    
    private fun showGameRecords() {
        loadGameRecords()
        
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_game_records
            bindData {
                val recyclerView = find<RecyclerView>(R.id.rv_game_records)
                recyclerView?.layoutManager = LinearLayoutManager(this@MainActivity)
                recyclerView?.adapter = GameRecordsAdapter(gameRecords) {
                    deleteGameRecord(it)
                }
            }
            clickDismiss(R.id.btn_close_records)
        }.show()
    }
    
    private fun deleteGameRecord(record: GameRecord) {
        // 弹出确认对话框
        AnyDialog(this) {
            style = AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_confirm_delete
            click(R.id.btn_cancel) {
                dismiss()
            }
            click(R.id.btn_delete) {
                // 实际删除记录
                val records = sharedPreferences.getStringSet("gameRecords", mutableSetOf())?.toMutableSet() ?: mutableSetOf()
                val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                val recordStrToDelete = "${record.time},${record.duration},${record.score},${sdf.format(Date(record.time))}"
                records.remove(recordStrToDelete)
                sharedPreferences.edit().putStringSet("gameRecords", records).apply()
                
                // 更新列表
                showGameRecords()
                dismiss()
            }
        }.show()
    }
    
    private inner class GameRecordsAdapter(
        private val records: List<GameRecord>,
        private val onDeleteClick: (GameRecord) -> Unit
    ) : RecyclerView.Adapter<GameRecordsAdapter.ViewHolder>() {
        
        override fun onCreateViewHolder(parent: android.view.ViewGroup, viewType: Int): ViewHolder {
            val view = layoutInflater.inflate(R.layout.item_game_record, parent, false)
            return ViewHolder(view)
        }
        
        override fun onBindViewHolder(holder: ViewHolder, position: Int) {
            val record = records[position]
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val timeStr = sdf.format(Date(record.time))
            
            val durationSdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            val durationStr = durationSdf.format(Date(record.duration))
            
            holder.tvTime.text = timeStr
            holder.tvDuration.text = durationStr
            holder.tvScore.text = record.score.toString()
            holder.btnDelete.setOnClickListener {
                onDeleteClick(record)
            }
        }
        
        override fun getItemCount(): Int {
            return records.size
        }
        
        inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val tvTime: TextView = itemView.findViewById(R.id.tv_record_time)
            val tvDuration: TextView = itemView.findViewById(R.id.tv_record_duration)
            val tvScore: TextView = itemView.findViewById(R.id.tv_record_score)
            val btnDelete: View = itemView.findViewById(R.id.btn_delete_record)
        }
    }
    
    // 处理方向键输入
    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> if (direction != Direction.DOWN) direction = Direction.UP
            KeyEvent.KEYCODE_DPAD_DOWN -> if (direction != Direction.UP) direction = Direction.DOWN
            KeyEvent.KEYCODE_DPAD_LEFT -> if (direction != Direction.RIGHT) direction = Direction.LEFT
            KeyEvent.KEYCODE_DPAD_RIGHT -> if (direction != Direction.LEFT) direction = Direction.RIGHT
            else -> return super.onKeyDown(keyCode, event)
        }
        return true
    }
}
