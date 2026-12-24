package com.y3250316.todayfestival;

import android.icu.util.ChineseCalendar;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class FestivalData {
    private static final String NO_FESTIVAL = "今天没有常见固定节日";

    private static final String[] LUNAR_MONTHS = {
        "正月", "二月", "三月", "四月", "五月", "六月",
        "七月", "八月", "九月", "十月", "冬月", "腊月"
    };

    private static final String[] LUNAR_DAYS = {
        "初一", "初二", "初三", "初四", "初五", "初六", "初七", "初八", "初九",
        "初十", "十一", "十二", "十三", "十四", "十五", "十六", "十七", "十八", "十九",
        "二十", "廿一", "廿二", "廿三", "廿四", "廿五", "廿六", "廿七", "廿八", "廿九", "三十"
    };

    private FestivalData() {}

    public static String dateLine(Date date) {
        SimpleDateFormat format = new SimpleDateFormat("M月d日  EEEE", Locale.CHINA);
        return format.format(date);
    }

    public static String lunarLine(Date date) {
        ChineseCalendar lunar = new ChineseCalendar();
        lunar.setTime(date);

        int monthIndex = lunar.get(ChineseCalendar.MONTH);
        int day = lunar.get(ChineseCalendar.DAY_OF_MONTH);
        boolean leapMonth = lunar.get(ChineseCalendar.IS_LEAP_MONTH) == 1;

        if (monthIndex < 0 || monthIndex >= LUNAR_MONTHS.length
                || day < 1 || day > LUNAR_DAYS.length) {
            return "农历日期暂不可用";
        }

        String monthName = (leapMonth ? "闰" : "") + LUNAR_MONTHS[monthIndex];
        return "农历" + monthName + LUNAR_DAYS[day - 1];
    }

    public static String festival(Date date) {
        StringBuilder names = new StringBuilder();

        Calendar solar = Calendar.getInstance();
        solar.setTime(date);
        int month = solar.get(Calendar.MONTH) + 1;
        int day = solar.get(Calendar.DAY_OF_MONTH);

        if (month == 1 && day == 1) append(names, "元旦");
        if (month == 2 && day == 14) append(names, "情人节");
        if (month == 3 && day == 8) append(names, "国际妇女节");
        if (month == 3 && day == 12) append(names, "植树节");
        if (month == 4 && day == 1) append(names, "愚人节");
        if (month == 4 && day == 22) append(names, "世界地球日");
        if (month == 5 && day == 1) append(names, "劳动节");
        if (month == 5 && day == 4) append(names, "五四青年节");
        if (month == 6 && day == 1) append(names, "国际儿童节");
        if (month == 7 && day == 1) append(names, "建党节");
        if (month == 8 && day == 1) append(names, "建军节");
        if (month == 9 && day == 10) append(names, "教师节");
        if (month == 10 && day == 1) append(names, "国庆节");
        if (month == 10 && day == 31) append(names, "万圣夜");
        if (month == 12 && day == 24) append(names, "平安夜");
        if (month == 12 && day == 25) append(names, "圣诞节");

        ChineseCalendar lunar = new ChineseCalendar();
        lunar.setTime(date);
        int lunarMonth = lunar.get(ChineseCalendar.MONTH) + 1;
        int lunarDay = lunar.get(ChineseCalendar.DAY_OF_MONTH);
        boolean leapMonth = lunar.get(ChineseCalendar.IS_LEAP_MONTH) == 1;

        // Traditional lunar festivals are observed in the regular month, not its leap repeat.
        if (!leapMonth) {
            if (lunarMonth == 1 && lunarDay == 1) append(names, "春节");
            if (lunarMonth == 1 && lunarDay == 15) append(names, "元宵节");
            if (lunarMonth == 5 && lunarDay == 5) append(names, "端午节");
            if (lunarMonth == 7 && lunarDay == 7) append(names, "七夕节");
            if (lunarMonth == 7 && lunarDay == 15) append(names, "中元节");
            if (lunarMonth == 8 && lunarDay == 15) append(names, "中秋节");
            if (lunarMonth == 9 && lunarDay == 9) append(names, "重阳节");
            if (lunarMonth == 12 && lunarDay == 8) append(names, "腊八节");
            if (lunarMonth == 12
                    && lunarDay == lunar.getActualMaximum(ChineseCalendar.DAY_OF_MONTH)) {
                append(names, "除夕");
            }
        }

        return names.length() == 0 ? NO_FESTIVAL : names.toString();
    }

    private static void append(StringBuilder target, String name) {
        if (target.length() > 0) target.append(" · ");
        target.append(name);
    }

    public static String noFestivalLabel() {
        return NO_FESTIVAL;
    }
}
