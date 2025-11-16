package pers.goweii.sudoku;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.GridView;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Timer;
import java.util.TimerTask;

import pers.goweii.sudoku.adapter.SudokuAdapter;
import pers.goweii.sudoku.model.SudokuGame;

public class SudokuActivity extends AppCompatActivity implements View.OnClickListener {

    private static final int MSG_UPDATE_TIME = 1;
    private static final int MSG_GAME_WON = 2;

    private ImageButton btnBack;
    private ImageButton btnMusic;
    private ImageButton btnSettings;
    private TextView tvTime;
    private TextView tvDifficulty;
    private TextView tvStatus;
    private GridView gvSudoku;
    private Button btnNum1;
    private Button btnNum2;
    private Button btnNum3;
    private Button btnNum4;
    private Button btnNum5;
    private Button btnNum6;
    private Button btnNum7;
    private Button btnNum8;
    private Button btnNum9;
    private Button btnDelete;

    private SudokuGame sudokuGame;
    private SudokuAdapter sudokuAdapter;
    private MediaPlayer mediaPlayer;
    private boolean isMusicPlaying = true;
    private Timer timer;
    private Handler handler;
    private int selectedRow = -1;
    private int selectedCol = -1;
    private int difficulty = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sudoku);

        initViews();
        initData();
        initListeners();
        startTimer();
        startBackgroundMusic();
    }

    private void initViews() {
        btnBack = findViewById(R.id.btn_back);
        btnMusic = findViewById(R.id.btn_music);
        btnSettings = findViewById(R.id.btn_settings);
        tvTime = findViewById(R.id.tv_time);
        tvDifficulty = findViewById(R.id.tv_difficulty);
        tvStatus = findViewById(R.id.tv_status);
        gvSudoku = findViewById(R.id.gv_sudoku);
        btnNum1 = findViewById(R.id.btn_num_1);
        btnNum2 = findViewById(R.id.btn_num_2);
        btnNum3 = findViewById(R.id.btn_num_3);
        btnNum4 = findViewById(R.id.btn_num_4);
        btnNum5 = findViewById(R.id.btn_num_5);
        btnNum6 = findViewById(R.id.btn_num_6);
        btnNum7 = findViewById(R.id.btn_num_7);
        btnNum8 = findViewById(R.id.btn_num_8);
        btnNum9 = findViewById(R.id.btn_num_9);
        btnDelete = findViewById(R.id.btn_delete);
    }

    private void initData() {
        handler = new Handler(new Handler.Callback() {
            @Override
            public boolean handleMessage(Message msg) {
                switch (msg.what) {
                    case MSG_UPDATE_TIME:
                        updateTime();
                        break;
                    case MSG_GAME_WON:
                        gameWon();
                        break;
                }
                return true;
            }
        });

        sudokuGame = new SudokuGame();
        sudokuGame.generateGame(difficulty);
        sudokuAdapter = new SudokuAdapter(this, sudokuGame);
        gvSudoku.setAdapter(sudokuAdapter);

        tvDifficulty.setText("难度: " + getDifficultyText(difficulty));
    }

    private void initListeners() {
        btnBack.setOnClickListener(this);
        btnMusic.setOnClickListener(this);
        btnSettings.setOnClickListener(this);
        btnNum1.setOnClickListener(this);
        btnNum2.setOnClickListener(this);
        btnNum3.setOnClickListener(this);
        btnNum4.setOnClickListener(this);
        btnNum5.setOnClickListener(this);
        btnNum6.setOnClickListener(this);
        btnNum7.setOnClickListener(this);
        btnNum8.setOnClickListener(this);
        btnNum9.setOnClickListener(this);
        btnDelete.setOnClickListener(this);

        gvSudoku.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedRow = position / 9;
                selectedCol = position % 9;
                sudokuAdapter.setSelectedPosition(position);
                sudokuAdapter.notifyDataSetChanged();
            }
        });
    }

    private void startTimer() {
        timer = new Timer();
        timer.schedule(new TimerTask() {
            @Override
            public void run() {
                handler.sendEmptyMessage(MSG_UPDATE_TIME);
                if (sudokuGame.isWin()) {
                    handler.sendEmptyMessage(MSG_GAME_WON);
                }
            }
        }, 0, 1000);
    }

    private void updateTime() {
        long elapsedTime = sudokuGame.getElapsedTime();
        long minutes = (elapsedTime / 1000) / 60;
        long seconds = (elapsedTime / 1000) % 60;
        tvTime.setText(String.format("时间: %02d:%02d", minutes, seconds));
    }

    private void gameWon() {
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        tvStatus.setText("状态: 胜利!");
        Toast.makeText(this, "恭喜你完成数独!", Toast.LENGTH_LONG).show();
        // 保存游戏记录
        saveGameRecord();
    }

    private void saveGameRecord() {
        // TODO: 实现游戏记录保存功能
    }

    private void startBackgroundMusic() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.background_music);
            mediaPlayer.setLooping(true);
            mediaPlayer.start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void toggleMusic() {
        if (mediaPlayer != null) {
            if (isMusicPlaying) {
                mediaPlayer.pause();
                btnMusic.setImageResource(R.drawable.ic_music_off);
            } else {
                mediaPlayer.start();
                btnMusic.setImageResource(R.drawable.ic_music_on);
            }
            isMusicPlaying = !isMusicPlaying;
        }
    }

    private String getDifficultyText(int difficulty) {
        switch (difficulty) {
            case 1:
                return "简单";
            case 2:
                return "中等";
            case 3:
                return "困难";
            default:
                return "简单";
        }
    }

    @Override
    public void onClick(View v) {
        if (selectedRow == -1 || selectedCol == -1) {
            Toast.makeText(this, "请先选择一个格子", Toast.LENGTH_SHORT).show();
            return;
        }

        int num = 0;
        switch (v.getId()) {
            case R.id.btn_back:
                finish();
                return;
            case R.id.btn_music:
                toggleMusic();
                return;
            case R.id.btn_settings:
                // TODO: 打开设置界面
                return;
            case R.id.btn_num_1:
                num = 1;
                break;
            case R.id.btn_num_2:
                num = 2;
                break;
            case R.id.btn_num_3:
                num = 3;
                break;
            case R.id.btn_num_4:
                num = 4;
                break;
            case R.id.btn_num_5:
                num = 5;
                break;
            case R.id.btn_num_6:
                num = 6;
                break;
            case R.id.btn_num_7:
                num = 7;
                break;
            case R.id.btn_num_8:
                num = 8;
                break;
            case R.id.btn_num_9:
                num = 9;
                break;
            case R.id.btn_delete:
                num = 0;
                break;
        }

        if (num != 0) {
            sudokuGame.makeMove(selectedRow, selectedCol, num);
        } else {
            sudokuGame.undoMove();
        }
        sudokuAdapter.notifyDataSetChanged();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
            timer = null;
        }
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer = null;
        }
    }
}
