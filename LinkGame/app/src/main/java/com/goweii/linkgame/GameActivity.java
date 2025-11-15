package com.goweii.linkgame;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import com.goweii.linkgame.adapter.GameAdapter;
import com.goweii.linkgame.db.DBManager;
import com.goweii.linkgame.entity.GameRecord;
import com.goweii.linkgame.model.GameModel;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class GameActivity extends AppCompatActivity {

    private ImageView ivBack;
    private TextView tvScore;
    private TextView tvTime;
    private GridView gvGame;
    private GameAdapter adapter;
    private GameModel gameModel;
    private CountDownTimer timer;
    private long startTime;
    private int score;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        ivBack = findViewById(R.id.iv_back);
        tvScore = findViewById(R.id.tv_score);
        tvTime = findViewById(R.id.tv_time);
        gvGame = findViewById(R.id.gv_game);

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        gameModel = new GameModel();
        adapter = new GameAdapter(this, gameModel);
        gvGame.setAdapter(adapter);

        adapter.setOnItemClickListener(new GameAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                handleItemClick(position);
            }
        });

        startTime = System.currentTimeMillis();
        startTimer();
        updateScore();
    }

    private void handleItemClick(int position) {
        // 处理游戏逻辑，点击方块的事件
        boolean success = gameModel.select(position);
        if (success) {
            score += 10;
            updateScore();
            if (gameModel.isGameOver()) {
                endGame();
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void startTimer() {
        timer = new CountDownTimer(Long.MAX_VALUE, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long useTime = System.currentTimeMillis() - startTime;
                updateTime(useTime);
            }

            @Override
            public void onFinish() {
                // 游戏时间结束，根据需求处理
            }
        };
        timer.start();
    }

    private void updateTime(long milliseconds) {
        long seconds = milliseconds / 1000;
        long minutes = seconds / 60;
        seconds = seconds % 60;
        tvTime.setText(String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds));
    }

    private void updateScore() {
        tvScore.setText(String.valueOf(score));
    }

    private void endGame() {
        timer.cancel();
        long endTime = System.currentTimeMillis();
        long useTime = endTime - startTime;

        // 保存游戏记录
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
        String date = sdf.format(new Date(endTime));

        GameRecord record = new GameRecord();
        record.setStartTime(startTime);
        record.setEndTime(endTime);
        record.setUseTime(useTime);
        record.setScore(score);
        record.setDate(date);

        DBManager.getInstance(this).insertGameRecord(record);

        // 游戏结束，根据需求处理，比如弹出提示
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}