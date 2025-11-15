package com.goweii.linkgame.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.goweii.linkgame.R;
import com.goweii.linkgame.model.GameModel;

public class GameAdapter extends BaseAdapter {

    private Context context;
    private GameModel gameModel;
    private OnItemClickListener itemClickListener;

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    public GameAdapter(Context context, GameModel gameModel) {
        this.context = context;
        this.gameModel = gameModel;
    }

    public void setOnItemClickListener(OnItemClickListener itemClickListener) {
        this.itemClickListener = itemClickListener;
    }

    @Override
    public int getCount() {
        return gameModel.getTotalCount();
    }

    @Override
    public Object getItem(int position) {
        return gameModel.getItem(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(final int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = View.inflate(context, R.layout.item_game, null);
            holder = new ViewHolder();
            holder.ivIcon = convertView.findViewById(R.id.iv_icon);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        int item = gameModel.getItem(position);
        if (item == -1) {
            holder.ivIcon.setVisibility(View.INVISIBLE);
        } else {
            holder.ivIcon.setVisibility(View.VISIBLE);
            // 设置不同的图标，根据item值选择不同的drawable
            int resId = getIconResId(item);
            holder.ivIcon.setImageResource(resId);
        }

        convertView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (itemClickListener != null) {
                    itemClickListener.onItemClick(position);
                }
            }
        });

        return convertView;
    }

    private int getIconResId(int item) {
        // 根据item值返回不同的图标资源
        switch (item) {
            case 0:
                return R.drawable.icon_0;
            case 1:
                return R.drawable.icon_1;
            case 2:
                return R.drawable.icon_2;
            case 3:
                return R.drawable.icon_3;
            case 4:
                return R.drawable.icon_4;
            case 5:
                return R.drawable.icon_5;
            case 6:
                return R.drawable.icon_6;
            case 7:
                return R.drawable.icon_7;
            case 8:
                return R.drawable.icon_8;
            case 9:
                return R.drawable.icon_9;
            default:
                return R.drawable.icon_0;
        }
    }

    static class ViewHolder {
        ImageView ivIcon;
    }
}