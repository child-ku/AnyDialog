package pers.goweii.sudoku;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ListView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

import pers.goweii.sudoku.adapter.GameRecordAdapter;
import pers.goweii.sudoku.db.DaoManager;
import pers.goweii.sudoku.model.GameRecord;

public class GameRecordActivity extends AppCompatActivity {

    private ListView lvGameRecords;
    private Button btnBack;
    private Button btnDeleteAll;

    private GameRecordAdapter gameRecordAdapter;
    private List<GameRecord> gameRecords;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_record);

        initViews();
        initData();
        initListeners();
    }

    private void initViews() {
        lvGameRecords = findViewById(R.id.lv_game_records);
        btnBack = findViewById(R.id.btn_back);
        btnDeleteAll = findViewById(R.id.btn_delete_all);
    }

    private void initData() {
        // 初始化数据库
        DaoManager.getInstance(this).initDatabase();
        // 获取所有游戏记录
        gameRecords = DaoManager.getInstance(this).getGameRecordDao().loadAll();
        // 创建适配器
        gameRecordAdapter = new GameRecordAdapter(this, gameRecords);
        lvGameRecords.setAdapter(gameRecordAdapter);
    }

    private void initListeners() {
        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        btnDeleteAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 使用AnyDialog显示删除提示
                showDeleteAllDialog();
            }
        });
    }

    private void showDeleteAllDialog() {
        // TODO: 使用AnyDialog实现删除提示框
    }

    public void deleteRecord(GameRecord record) {
        // 使用AnyDialog显示删除提示
        showDeleteDialog(record);
    }

    private void showDeleteDialog(final GameRecord record) {
        // TODO: 使用AnyDialog实现删除提示框
    }

    public void replayGame(GameRecord record) {
        // TODO: 实现游戏回放功能
    }
}
