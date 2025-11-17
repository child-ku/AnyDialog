package com.example.autoscreenshot;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;
import tech.rzp.api.dialog.AnyDialog;
import tech.rzp.api.dialog.AnyDialogListener;

public class ScreenshotAdapter extends ArrayAdapter<ScreenshotRecord> {

    private Context context;
    private List<ScreenshotRecord> records;
    private DBHelper dbHelper;

    public ScreenshotAdapter(Context context, List<ScreenshotRecord> records, DBHelper dbHelper) {
        super(context, 0, records);
        this.context = context;
        this.records = records;
        this.dbHelper = dbHelper;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        final ScreenshotRecord record = getItem(position);

        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_screenshot, parent, false);
        }

        TextView tvTime = convertView.findViewById(R.id.tv_screenshot_time);
        Button btnDelete = convertView.findViewById(R.id.btn_delete_screenshot);

        tvTime.setText(record.getTimestamp());

        btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // 使用AnyDialog库显示删除确认对话框
                AnyDialog.with(context)
                        .setTitle("删除确认")
                        .setMessage(R.string.msg_delete_confirm)
                        .setPositiveButton("确定", new AnyDialogListener() {
                            @Override
                            public void onClick(AnyDialog dialog) {
                                // 删除记录
                                dbHelper.deleteScreenshot(record.getId());
                                // 更新列表
                                if (context instanceof MainActivity) {
                                    ((MainActivity) context).updateScreenshotList();
                                }
                                Toast.makeText(context, R.string.msg_delete_success, Toast.LENGTH_SHORT).show();
                                dialog.dismiss();
                            }
                        })
                        .setNegativeButton("取消", new AnyDialogListener() {
                            @Override
                            public void onClick(AnyDialog dialog) {
                                dialog.dismiss();
                            }
                        })
                        .show();
            }
        });

        return convertView;
    }
}
