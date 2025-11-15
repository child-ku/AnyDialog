package com.goweii.linkgame;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.goweii.linkgame.adapter.RecordAdapter;
import com.goweii.linkgame.db.DBManager;
import com.goweii.linkgame.entity.GameRecord;
import com.goweii.linkgame.listener.OnItemClickListener;
import com.goweii.linkgame.listener.OnItemLongClickListener;
import per.goweii.anydialog.AnyDialog;
import per.goweii.anydialog.AnyDialog.BindDataListener;
import per.goweii.anydialog.AnyDialog.Dialog;
import per.goweii.anydialog.AnyDialog.OnClickLister;
import per.goweii.anydialog.AnyDialog.Style;

import java.util.List;

public class RecordActivity extends AppCompatActivity {

    private ImageView ivBack;
    private RecyclerView rvRecord;
    private TextView tvEmpty;
    private RecordAdapter adapter;
    private List<GameRecord> recordList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_record);

        ivBack = findViewById(R.id.iv_back);
        rvRecord = findViewById(R.id.rv_record);
        tvEmpty = findViewById(R.id.tv_empty);

        ivBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        rvRecord.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RecordAdapter(this);
        rvRecord.setAdapter(adapter);

        adapter.setOnItemClickListener(new OnItemClickListener() {
            @Override
            public void onItemClick(int position) {
                // 点击事件，可根据需求添加
            }
        });

        adapter.setOnItemLongClickListener(new OnItemLongClickListener() {
            @Override
            public void onItemLongClick(final int position) {
                new AnyDialog(RecordActivity.this) {
                    {
                        setStyle(Style.CENTER);
                        setContentRes(R.layout.dialog_confirm);
                        setBindDataListener(new BindDataListener() {
                            @Override
                            public void onBind(View view) {
                                TextView tvContent = view.findViewById(R.id.tv_content);
                                tvContent.setText("确定要删除这条记录吗？");
                            }
                        });
                        addClickDismiss(R.id.tv_cancel);
                        addClickLister(R.id.tv_confirm, new OnClickLister() {
                            @Override
                            public void onClick(View view, Dialog dialog) {
                                GameRecord record = recordList.get(position);
                                DBManager.getInstance(RecordActivity.this).deleteGameRecord(record);
                                recordList.remove(position);
                                adapter.notifyItemRemoved(position);
                                updateEmptyView();
                                dialog.dismiss();
                            }
                        });
                    }
                }.show();
            }
        });

        loadData();
    }

    private void loadData() {
        recordList = DBManager.getInstance(this).getAllGameRecords();
        adapter.setData(recordList);
        updateEmptyView();
    }

    private void updateEmptyView() {
        if (recordList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvRecord.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvRecord.setVisibility(View.VISIBLE);
        }
    }
}