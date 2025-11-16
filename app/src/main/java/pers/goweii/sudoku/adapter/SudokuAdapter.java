package pers.goweii.sudoku.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import pers.goweii.anydialog.R;
import pers.goweii.sudoku.model.SudokuGame;

public class SudokuAdapter extends BaseAdapter {
    private Context context;
    private SudokuGame sudokuGame;
    private int selectedPosition = -1;

    public SudokuAdapter(Context context, SudokuGame sudokuGame) {
        this.context = context;
        this.sudokuGame = sudokuGame;
    }

    @Override
    public int getCount() {
        return 81;
    }

    @Override
    public Object getItem(int position) {
        return null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    public void setSelectedPosition(int selectedPosition) {
        this.selectedPosition = selectedPosition;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder viewHolder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_sudoku_cell, parent, false);
            viewHolder = new ViewHolder();
            viewHolder.tvCell = convertView.findViewById(R.id.tv_cell);
            convertView.setTag(viewHolder);
        } else {
            viewHolder = (ViewHolder) convertView.getTag();
        }

        int row = position / 9;
        int col = position % 9;
        int value = sudokuGame.getUserGrid()[row][col];
        int originalValue = sudokuGame.getGrid()[row][col];

        if (value == 0) {
            viewHolder.tvCell.setText("");
        } else {
            viewHolder.tvCell.setText(String.valueOf(value));
        }

        // 设置样式
        if (originalValue != 0) {
            // 原始数字（不可修改）
            viewHolder.tvCell.setTextColor(context.getResources().getColor(R.color.colorOriginalNumber));
            viewHolder.tvCell.setBackgroundColor(context.getResources().getColor(R.color.colorOriginalCell));
        } else {
            // 用户输入的数字
            viewHolder.tvCell.setTextColor(context.getResources().getColor(R.color.colorUserNumber));
            viewHolder.tvCell.setBackgroundColor(context.getResources().getColor(R.color.colorUserCell));
        }

        // 设置选中状态
        if (position == selectedPosition) {
            viewHolder.tvCell.setBackgroundColor(context.getResources().getColor(R.color.colorSelectedCell));
        }

        // 设置3x3宫格的边框
        int bgResId = getCellBackgroundResource(position);
        viewHolder.tvCell.setBackgroundResource(bgResId);

        return convertView;
    }

    private int getCellBackgroundResource(int position) {
        int row = position / 9;
        int col = position % 9;
        boolean isRightBorder = (col + 1) % 3 == 0 && col != 8;
        boolean isBottomBorder = (row + 1) % 3 == 0 && row != 8;

        if (isRightBorder && isBottomBorder) {
            return R.drawable.cell_border_bottom_right;
        } else if (isRightBorder) {
            return R.drawable.cell_border_right;
        } else if (isBottomBorder) {
            return R.drawable.cell_border_bottom;
        } else {
            return R.drawable.cell_border_normal;
        }
    }

    private static class ViewHolder {
        TextView tvCell;
    }
}
