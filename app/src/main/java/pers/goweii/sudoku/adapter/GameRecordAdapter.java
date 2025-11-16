package pers.goweii.sudoku.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

import pers.goweii.anydialog.R;
import pers.goweii.sudoku.GameRecordActivity;
import pers.goweii.sudoku.model.GameRecord;

public class GameRecordAdapter extends BaseAdapter {
    private Context context;
    private List<GameRecord> gameRecords;
    private SimpleDateFormat dateFormat;

    public GameRecordAdapter(Context context, List<GameRecord> gameRecords) {
        this.context = context;
        this.gameRecords = gameRecords;
        this.dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault());
    }

    @Override
    public int getCount() {
        return gameRecords.size();
    }

    @Override
    public Object getItem(int position) {
        return gameRecords.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_game_record, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.tvTime = convertView.findViewById(R.id.tv_time);
            viewHolder.tvDifficulty = convertView.findViewById(R.id.tv_difficulty);
            viewHolder.tvDuration = convertView.findViewById(R.id.tv_duration);
            viewHolder.tvResult = convertView.findViewById(R.id.tv_result);
            viewHolder.btnReplay = convertView.findViewById(R.id.btn_replay);
            viewHolder.btnDelete = convertView.findViewById(R.id.btn_delete);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        final GameRecord record = gameRecords.get(position);

        viewHolder.tvTime.setText(dateFormat.format(record.getStartTime()));
        viewHolder.tvDifficulty.setText(getDifficultyText(record.getDifficulty()));
        viewHolder.tvDuration.setText(getDurationText(record.getElapsedTime()));
        viewHolder.tvResult.setText(record.isWon() ? "胜利" : "失败");
        viewHolder.tvResult.setTextColor(record.isWon() ? context.getResources().getColor(R.color.colorPrimary) : context.getResources().getColor(R.color.colorAccent));

        viewHolder.btnReplay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (context instanceof GameRecordActivity) {
                    ((GameRecordActivity) context).replayGame(record);
                }
            }
        });

        viewHolder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (context instanceof GameRecordActivity) {
                    ((GameRecordActivity) context).deleteRecord(record);
                }
            }
        });

        return convertView;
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

    private String getDurationText(long elapsedTime) {
        long minutes = (elapsedTime / 1000) / 60;
        long seconds = (elapsedTime / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }

    private static class ViewHolder {
        TextView tvTime;
        TextView tvDifficulty;
        TextView tvDuration;
        TextView tvResult;
        Button btnReplay;
        Button btnDelete;
    }
}
