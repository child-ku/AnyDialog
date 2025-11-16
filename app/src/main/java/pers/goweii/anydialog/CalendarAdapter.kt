package pers.goweii.anydialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.util.*

class CalendarAdapter(private val context: Context, private val days: List<CalendarActivity.Day>) : BaseAdapter() {

    override fun getCount(): Int {
        return days.size
    }

    override fun getItem(position: Int): Any {
        return days[position]
    }

    override fun getItemId(position: Int): Long {
        return position.toLong()
    }

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view: View
        val holder: ViewHolder

        if (convertView == null) {
            view = LayoutInflater.from(context).inflate(R.layout.item_calendar_day, parent, false)
            holder = ViewHolder()
            holder.tvSolar = view.findViewById(R.id.tv_solar)
            holder.tvLunar = view.findViewById(R.id.tv_lunar)
            view.tag = holder
        } else {
            view = convertView
            holder = view.tag as ViewHolder
        }

        val day = days[position]

        holder.tvSolar.text = day.solar.toString()
        holder.tvLunar.text = day.lunar

        if (day.isValid) {
            holder.tvSolar.setTextColor(context.resources.getColor(R.color.colorAccent))
            holder.tvLunar.setTextColor(context.resources.getColor(R.color.colorPrimaryDark))
        } else {
            holder.tvSolar.setTextColor(context.resources.getColor(R.color.colorLightGray))
            holder.tvLunar.setTextColor(context.resources.getColor(R.color.colorLightGray))
        }

        // 标记今天
        val today = Calendar.getInstance()
        val calendar = Calendar.getInstance()
        calendar.time = day.date!!
        if (today.get(Calendar.YEAR) == calendar.get(Calendar.YEAR) &&
            today.get(Calendar.MONTH) == calendar.get(Calendar.MONTH) &&
            today.get(Calendar.DAY_OF_MONTH) == day.solar) {
            view.setBackgroundResource(R.drawable.bg_today)
        } else {
            view.setBackgroundResource(0)
        }

        return view
    }

    private class ViewHolder {
        lateinit var tvSolar: TextView
        lateinit var tvLunar: TextView
    }
}