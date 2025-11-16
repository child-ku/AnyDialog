package pers.goweii.anydialog

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.*
import java.text.SimpleDateFormat
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var tvCurrentDate: TextView
    private lateinit var btnPrev: ImageView
    private lateinit var btnNext: ImageView
    private lateinit var btnWeek: Button
    private lateinit var btnMonth: Button
    private lateinit var gridView: GridView
    private lateinit var btnAddEvent: Button
    private lateinit var lvEvents: ListView

    private val calendar = Calendar.getInstance()
    private var displayMode = DisplayMode.MONTH
    private val events = mutableListOf<Event>()

    enum class DisplayMode {
        WEEK, MONTH
    }

    data class Event(
        val date: Date,
        val title: String,
        val description: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        initViews()
        initListeners()
        updateCalendar()
        updateEvents()
    }

    private fun initViews() {
        tvCurrentDate = findViewById(R.id.tv_current_date)
        btnPrev = findViewById(R.id.btn_prev)
        btnNext = findViewById(R.id.btn_next)
        btnWeek = findViewById(R.id.btn_week)
        btnMonth = findViewById(R.id.btn_month)
        gridView = findViewById(R.id.grid_view)
        btnAddEvent = findViewById(R.id.btn_add_event)
        lvEvents = findViewById(R.id.lv_events)
    }

    private fun initListeners() {
        btnPrev.setOnClickListener { navigate(-1) }
        btnNext.setOnClickListener { navigate(1) }
        btnWeek.setOnClickListener { switchMode(DisplayMode.WEEK) }
        btnMonth.setOnClickListener { switchMode(DisplayMode.MONTH) }
        btnAddEvent.setOnClickListener { addEvent() }
        gridView.onItemClickListener = AdapterView.OnItemClickListener {
            parent, view, position, id ->
            val item = parent.getItemAtPosition(position) as? CalendarDay
            item?.let { day ->
                Log.d("Calendar", "Selected day: ${day.date}")
                // 可以在这里处理日期点击事件
            }
        }
        lvEvents.onItemLongClickListener = AdapterView.OnItemLongClickListener {
            parent, view, position, id ->
            val event = parent.getItemAtPosition(position) as Event
            showDeleteConfirmDialog(event)
            true
        }
    }

    private fun navigate(direction: Int) {
        when (displayMode) {
            DisplayMode.WEEK -> calendar.add(Calendar.WEEK_OF_YEAR, direction)
            DisplayMode.MONTH -> calendar.add(Calendar.MONTH, direction)
        }
        updateCalendar()
    }

    private fun switchMode(mode: DisplayMode) {
        displayMode = mode
        btnWeek.isSelected = (mode == DisplayMode.WEEK)
        btnMonth.isSelected = (mode == DisplayMode.MONTH)
        updateCalendar()
    }

    private fun updateCalendar() {
        val sdf = SimpleDateFormat("yyyy年MM月", Locale.getDefault())
        tvCurrentDate.text = sdf.format(calendar.time)

        val days = getDays()
        val adapter = CalendarAdapter(this, days)
        gridView.adapter = adapter
    }

    private fun getDays(): List<CalendarDay> {
        val days = mutableListOf<CalendarDay>()
        val tempCalendar = Calendar.getInstance()
        tempCalendar.time = calendar.time

        when (displayMode) {
            DisplayMode.MONTH -> {
                // 显示整个月的日期
                tempCalendar.set(Calendar.DAY_OF_MONTH, 1)
                val firstDayOfMonth = tempCalendar.get(Calendar.DAY_OF_WEEK)
                val daysInMonth = tempCalendar.getActualMaximum(Calendar.DAY_OF_MONTH)

                // 添加月初的空白
                for (i in 1 until firstDayOfMonth) {
                    days.add(CalendarDay())
                }

                // 添加当月的日期
                for (day in 1..daysInMonth) {
                    tempCalendar.set(Calendar.DAY_OF_MONTH, day)
                    val lunarDate = LunarCalendarConverter.solarToLunar(tempCalendar.time)
                    days.add(CalendarDay(tempCalendar.time, lunarDate))
                }
            }
            DisplayMode.WEEK -> {
                // 显示当前周的日期
                tempCalendar.set(Calendar.DAY_OF_WEEK, tempCalendar.firstDayOfWeek)
                for (i in 0 until 7) {
                    val lunarDate = LunarCalendarConverter.solarToLunar(tempCalendar.time)
                    days.add(CalendarDay(tempCalendar.time, lunarDate))
                    tempCalendar.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
        }
        return days
    }

    private fun addEvent() {
        // 简单的事件添加逻辑，实际应用中应该使用对话框或新的Activity
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val event = Event(
            date = calendar.time,
            title = "测试事件 ${events.size + 1}",
            description = "这是一个测试事件 ${events.size + 1}"
        )
        events.add(event)
        updateEvents()
        Toast.makeText(this, "事件已添加", Toast.LENGTH_SHORT).show()
    }

    private fun updateEvents() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val currentDateStr = sdf.format(calendar.time)
        val adapter = object : ArrayAdapter<Event>(this, android.R.layout.simple_list_item_2, events) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val event = getItem(position) ?: return view
                val tvText1 = view.findViewById<TextView>(android.R.id.text1)
                val tvText2 = view.findViewById<TextView>(android.R.id.text2)
                val dateStr = sdf.format(event.date)
                tvText1.text = dateStr
                tvText2.text = event.title
                return view
            }
        }
        lvEvents.adapter = adapter
    }

    private fun showDeleteConfirmDialog(event: Event) {
        per.goweii.anydialog.AnyDialog(this) {
            style = per.goweii.anydialog.AnyDialog.Style.CENTER
            contentRes = R.layout.dialog_delete_confirm
            bindData {
                find<TextView>(R.id.tv_content)?.text = "确定要删除这个事件吗？"
            }
            click(R.id.btn_cancel) { dismiss() }
            click(R.id.btn_delete) { 
                events.remove(event)
                updateEvents()
                Toast.makeText(this@CalendarActivity, "事件已删除", Toast.LENGTH_SHORT).show()
                dismiss()
            }
        }.show()
    }
}

class CalendarDay(
    val date: Date? = null,
    val lunarDate: String? = null
)

object LunarCalendarConverter {
    // 简单的阴历转换实现，实际应用中应该使用更完整的库
    fun solarToLunar(date: Date): String {
        val calendar = Calendar.getInstance()
        calendar.time = date
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        return "农历${day}日"
    }
}