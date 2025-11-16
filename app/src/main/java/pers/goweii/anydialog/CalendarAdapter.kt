package pers.goweii.anydialog

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.*

class CalendarAdapter(private val context: Context, private val days: List<CalendarDay>) : BaseAdapter() {

    private val inflater: LayoutInflater = LayoutInflater.from(context)
    private val today = Calendar.getInstance().time
    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    override fun getCount(): Int = days.size

    override fun getItem(position: Int): CalendarDay = days[position]

    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup?): View {
        val view = convertView ?: inflater.inflate(R.layout.item_calendar_day, parent, false)
        val day = getItem(position)

        val tvSolarDay = view.findViewById<TextView>(R.id.tv_solar_day)
        val tvLunarDay = view.findViewById<TextView>(R.id.tv_lunar_day)

        if (day.date != null) {
            val calendar = Calendar.getInstance()
            calendar.time = day.date
            tvSolarDay.text = calendar.get(Calendar.DAY_OF_MONTH).toString()
            tvLunarDay.text = day.lunarDate ?: ""

            // 设置今天的样式
            if (sdf.format(day.date) == sdf.format(today)) {
                tvSolarDay.setBackgroundColor(context.getColor(R.color.colorAccent))
                tvSolarDay.setTextColor(context.getColor(android.R.color.white))
            } else {
                tvSolarDay.setBackgroundColor(context.getColor(android.R.color.transparent))
                tvSolarDay.setTextColor(context.getColor(android.R.color.black))
            }

            view.visibility = View.VISIBLE
        } else {
            // 空白日期
            tvSolarDay.text = ""
            tvLunarDay.text = ""
            view.visibility = View.INVISIBLE
        }

        return view
    }
}