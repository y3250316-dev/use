package com.y3250316.todayfestival;

import android.icu.util.ChineseCalendar;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public final class FestivalData {
    private FestivalData() {}
    public static String dateLine(Date date) {
        SimpleDateFormat f = new SimpleDateFormat("M月d日  EEEE", Locale.CHINA);
        return f.format(date);
    }
    public static String lunarLine(Date date) {
        ChineseCalendar c = new ChineseCalendar();
        c.setTime(date);
        int month = c.get(ChineseCalendar.MONTH) + 1;
        int day = c.get(ChineseCalendar.DAY_OF_MONTH);
        String[] nums = {"初十","十一","十二","十三","十四","十五","十六","十七","十八","十九","二十","廿一","廿二","廿三","廿四","廿五","廿六","廿七","廿八","廿九","三十"};
        String dayText;
        if (day == 1) dayText = "初一";
        else if (day < 10) dayText = "初" + new String[]{"","一","二","三","四","五","六","七","八","九"}[day];
        else if (day <= 30) dayText = nums[day - 10];
        else dayText = "三十";
        String[] months = {"正月","二月","三月","四月","五月","六月","七月","八月","九月","十月","冬月","腊月"};
        return "农历" + months[Math.max(0, Math.min(11, month - 1))] + dayText;
    }
    public static String festival(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        int m = c.get(Calendar.MONTH) + 1, d = c.get(Calendar.DAY_OF_MONTH);
        if (m==1 && d==1) return "元旦";
        if (m==2 && d==14) return "情人节";
        if (m==3 && d==8) return "国际妇女节";
        if (m==3 && d==12) return "植树节";
        if (m==4 && d==1) return "愚人节";
        if (m==4 && d==22) return "世界地球日";
        if (m==5 && d==1) return "劳动节";
        if (m==5 && d==4) return "五四青年节";
        if (m==6 && d==1) return "国际儿童节";
        if (m==7 && d==1) return "建党节";
        if (m==8 && d==1) return "建军节";
        if (m==9 && d==10) return "教师节";
        if (m==10 && d==1) return "国庆节";
        if (m==10 && d==31) return "万圣夜";
        if (m==12 && d==24) return "平安夜";
        if (m==12 && d==25) return "圣诞节";
        return "今天没有常见固定节日";
    }
}
