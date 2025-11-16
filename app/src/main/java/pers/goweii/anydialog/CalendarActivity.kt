package pers.goweii.anydialog

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.GridView
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import java.util.*

class CalendarActivity : AppCompatActivity() {

    private lateinit var toolbar: Toolbar
    private lateinit var tvMonthYear: TextView
    private lateinit var gvCalendar: GridView
    private lateinit var btnPrev: View
    private lateinit var btnNext: View
    private lateinit var btnWeek: View
    private lateinit var btnMonth: View

    private var currentCalendar = Calendar.getInstance()
    private var viewMode = ViewMode.MONTH

    enum class ViewMode {
        WEEK, MONTH
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calendar)

        initViews()
        setupToolbar()
        updateCalendar()
    }

    private fun initViews() {
        toolbar = findViewById(R.id.toolbar)
        tvMonthYear = findViewById(R.id.tv_month_year)
        gvCalendar = findViewById(R.id.gv_calendar)
        btnPrev = findViewById(R.id.btn_prev)
        btnNext = findViewById(R.id.btn_next)
        btnWeek = findViewById(R.id.btn_week)
        btnMonth = findViewById(R.id.btn_month)

        btnPrev.setOnClickListener { onPrevClick() }
        btnNext.setOnClickListener { onNextClick() }
        btnWeek.setOnClickListener { onWeekClick() }
        btnMonth.setOnClickListener { onMonthClick() }
    }

    private fun setupToolbar() {
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
    }

    private fun onPrevClick() {
        if (viewMode == ViewMode.WEEK) {
            currentCalendar.add(Calendar.DAY_OF_MONTH, -7)
        } else {
            currentCalendar.add(Calendar.MONTH, -1)
        }
        updateCalendar()
    }

    private fun onNextClick() {
        if (viewMode == ViewMode.WEEK) {
            currentCalendar.add(Calendar.DAY_OF_MONTH, 7)
        } else {
            currentCalendar.add(Calendar.MONTH, 1)
        }
        updateCalendar()
    }

    private fun onWeekClick() {
        viewMode = ViewMode.WEEK
        btnWeek.isEnabled = false
        btnMonth.isEnabled = true
        updateCalendar()
    }

    private fun onMonthClick() {
        viewMode = ViewMode.MONTH
        btnMonth.isEnabled = false
        btnWeek.isEnabled = true
        updateCalendar()
    }

    private fun updateCalendar() {
        tvMonthYear.text = String.format(Locale.getDefault(), "%d年%d月",
            currentCalendar.get(Calendar.YEAR), currentCalendar.get(Calendar.MONTH) + 1)

        val days = getDaysInView()
        val adapter = CalendarAdapter(this, days)
        gvCalendar.adapter = adapter

        gvCalendar.onItemClickListener = AdapterView.OnItemClickListener {
            parent, view, position, id ->
            val day = days[position]
            if (day.isValid) {
                // TODO: 处理日期点击
            }
        }
    }

    private fun getDaysInView(): List<Day> {
        val days = mutableListOf<Day>()

        val calendar = currentCalendar.clone() as Calendar
        calendar.firstDayOfWeek = Calendar.MONDAY

        if (viewMode == ViewMode.MONTH) {
            calendar.set(Calendar.DAY_OF_MONTH, 1)
        } else {
            calendar.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        }

        val firstDayOfMonth = calendar.clone() as Calendar
        if (viewMode == ViewMode.MONTH) {
            firstDayOfMonth.add(Calendar.DAY_OF_WEEK, -calendar.get(Calendar.DAY_OF_WEEK) + 1)
        }

        for (i in 0 until 42) {
            val day = Day()
            day.date = calendar.time
            day.isValid = (viewMode == ViewMode.WEEK && i < 7) ||
                    (viewMode == ViewMode.MONTH && calendar.get(Calendar.MONTH) == currentCalendar.get(Calendar.MONTH))
            day.solar = calendar.get(Calendar.DAY_OF_MONTH)
            day.lunar = getLunarDate(calendar)
            days.add(day)
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return days
    }

    private fun getLunarDate(calendar: Calendar): String {
        return LunarCalendar.getLunarDate(calendar)
    }

    data class Day(
        var date: Date? = null,
        var isValid: Boolean = false,
        var solar: Int = 0,
        var lunar: String = ""
    )
}