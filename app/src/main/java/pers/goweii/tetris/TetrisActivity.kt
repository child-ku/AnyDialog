package pers.goweii.tetris

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.SurfaceHolder
import android.view.SurfaceView
import androidx.appcompat.app.AppCompatActivity
import kotlinx.android.synthetic.main.activity_tetris.*
import pers.goweii.tetris.game.TetrisGame

class TetrisActivity : AppCompatActivity(), SurfaceHolder.Callback {

    private lateinit var game: TetrisGame
    private var gameThread: GameThread? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_tetris)
        
        // 创建游戏视图
        val gameView = SurfaceView(this)
        gameView.holder.addCallback(this)
        gameView.layoutParams = game_board.layoutParams
        val parent = game_board.parent as ViewGroup
        parent.removeView(game_board)
        parent.addView(gameView)
        
        // 初始化游戏
        game = TetrisGame(gameView)
        
        // 设置按钮事件
        btn_left.setOnClickListener { game.moveLeft() }
        btn_right.setOnClickListener { game.moveRight() }
        btn_down.setOnClickListener { game.moveDown() }
        btn_drop.setOnClickListener { game.drop() }
        btn_rotate.setOnClickListener { game.rotate() }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_tetris, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_records -> {
                startActivity(Intent(this, RecordListActivity::class.java))
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    override fun surfaceCreated(holder: SurfaceHolder) {
        gameThread = GameThread(holder, game)
        gameThread?.start()
    }

    override fun surfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
        // 表面变化时的处理
    }

    override fun surfaceDestroyed(holder: SurfaceHolder) {
        gameThread?.running = false
        try {
            gameThread?.join()
        } catch (e: InterruptedException) {
            e.printStackTrace()
        }
    }

    private class GameThread(
        private val surfaceHolder: SurfaceHolder,
        private val game: TetrisGame
    ) : Thread() {
        var running = true
        
        override fun run() {
            while (running) {
                var canvas: android.graphics.Canvas? = null
                try {
                    canvas = surfaceHolder.lockCanvas()
                    if (canvas != null) {
                        canvas.drawColor(android.graphics.Color.DKGRAY)
                        game.draw(canvas)
                    }
                } finally {
                    if (canvas != null) {
                        surfaceHolder.unlockCanvasAndPost(canvas)
                    }
                }
                // 控制游戏速度
                try {
                    sleep(500)
                } catch (e: InterruptedException) {
                    e.printStackTrace()
                }
            }
        }
    }
}