package pers.goweii.anydialog

import java.util.*

object LunarCalendar {

    private val lunarInfo = intArrayOf(
        0x04bd8, 0x04ae0, 0x0a570, 0x054d5, 0x0d260, 0x0d950, 0x16554, 0x056a0, 0x09ad0, 0x055d2,
        0x04ae0, 0x0a5b6, 0x0a4d0, 0x0d250, 0x1d255, 0x0b540, 0x0d6a0, 0x0ada2, 0x095b0, 0x14977,
        0x04970, 0x0a4b0, 0x0b4b5, 0x06a50, 0x06d40, 0x1ab54, 0x02b60, 0x09570, 0x052f2, 0x04970,
        0x06566, 0x0d4a0, 0x0ea50, 0x06e95, 0x05ad0, 0x02b60, 0x186e3, 0x092e0, 0x1c8d7, 0x0c950,
        0x0d4a0, 0x1d8a6, 0x0b550, 0x056a0, 0x1a5b4, 0x025d0, 0x092d0, 0x0d2b2, 0x0a950, 0x0b557,
        0x06ca0, 0x0b550, 0x15355, 0x04da0, 0x0a5b0, 0x14573, 0x052b0, 0x0a9a8, 0x0e950, 0x06aa0,
        0x0aea6, 0x0ab50, 0x04b60, 0x0aae4, 0x0a570, 0x05260, 0x0f263, 0x0d950, 0x05b57, 0x056a0,
        0x096d0, 0x04dd5, 0x04ad0, 0x0a4d0, 0x0d4d4, 0x0d250, 0x0d558, 0x0b540, 0x0b6a0, 0x195a6,
        0x095b0, 0x049b0, 0x0a974, 0x0a4b0, 0x0b27a, 0x06a50, 0x06d40, 0x0af46, 0x0ab60, 0x09570,
        0x04af5, 0x04970, 0x064b0, 0x074a3, 0x0ea50, 0x06b58, 0x055c0, 0x0ab60, 0x096d5, 0x092e0,
        0x0c960, 0x0d954, 0x0d4a0, 0x0da50, 0x07552, 0x056a0, 0x0abb7, 0x025d0, 0x092d0, 0x0cab5,
        0x0a950, 0x0b4a0, 0x0baa4, 0x0ad50, 0x055d9, 0x04ba0, 0x0a5b0, 0x15176, 0x052b0, 0x0a930,
        0x07954, 0x06aa0, 0x0ad50, 0x05b52, 0x04b60, 0x0a6e6, 0x0a4e0, 0x0d260, 0x0ea65, 0x0d530,
        0x05aa0, 0x076a3, 0x096d0, 0x04bd7, 0x04ad0, 0x0a4d0, 0x1d0b6, 0x0d250, 0x0d520, 0x0dd45,
        0x0b5a0, 0x056d0, 0x055b2, 0x049b0, 0x0a577, 0x0a4b0, 0x0aa50, 0x1b255, 0x06d20, 0x0ada0
    )

    private val lunarMonthName = arrayOf(
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    )

    private val lunarDayName = arrayOf(
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九", "初十",
        "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九", "二十",
        "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    )

    fun getLunarDate(calendar: Calendar): String {
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH) + 1
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val lunar = solarToLunar(year, month, day)
        return "${lunarMonthName[lunar[1] - 1]}${lunarDayName[lunar[2] - 1]}"
    }

    private fun solarToLunar(solarYear: Int, solarMonth: Int, solarDay: Int): IntArray {
        val lunar = IntArray(3)
        val calcLunarYear: Int
        val leapMonth: Int

        val baseYear = 1900
        var days = daysBetween(baseYear, solarYear, solarMonth, solarDay)

        var i = baseYear
        while (i < 2101) {
            val yearDays = getLunarYearDays(i)
            if (days < yearDays) break
            days -= yearDays
            i++
        }
        calcLunarYear = i
        lunar[0] = calcLunarYear

        leapMonth = getLeapMonth(calcLunarYear)
        var isLeap = false

        i = 1
        while (i < 13) {
            var monthDays: Int
            if (leapMonth > 0 && i == leapMonth + 1 && !isLeap) {
                monthDays = getLunarMonthDays(calcLunarYear, i - 1)
                isLeap = true
            } else {
                monthDays = getLunarMonthDays(calcLunarYear, i)
                if (leapMonth > 0 && i == leapMonth) i++
            }

            if (days < monthDays) break
            days -= monthDays
            i++
        }
        lunar[1] = if (isLeap) i - 1 else i
        lunar[2] = days + 1

        return lunar
    }

    private fun getLunarYearDays(year: Int): Int {
        var sum = 348
        for (i in 0 until 12) {
            sum += getLunarMonthDays(year, i)
        }
        return sum + if (getLeapMonth(year) > 0) getLunarMonthDays(year, 12) else 0
    }

    private fun getLunarMonthDays(year: Int, month: Int): Int {
        return if ((lunarInfo[year - 1900] and (0x10000 shr month)) == 0) 29 else 30
    }

    private fun getLeapMonth(year: Int): Int {
        return lunarInfo[year - 1900] and 0xf
    }

    private fun daysBetween(baseYear: Int, year: Int, month: Int, day: Int): Int {
        val calendar = Calendar.getInstance()
        calendar.set(baseYear, 0, 0)
        val baseDate = calendar.time

        calendar.set(year, month - 1, day)
        val currentDate = calendar.time

        return ((currentDate.time - baseDate.time) / (1000 * 60 * 60 * 24)).toInt()
    }
}