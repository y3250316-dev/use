package com.y3250316.todayfestival;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.Calendar;
import java.util.Date;

public class MainActivity extends Activity {
    private int dp(float n) { return (int)(n * getResources().getDisplayMetrics().density + 0.5f); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(20)); root.setBackgroundColor(Color.rgb(242,248,255));
        TextView title = text("今日节日", 28, Color.rgb(16,86,181), true);
        root.addView(title);
        TextView sub = text("晴空蓝 · 深海蓝 · 冰川白", 13, Color.rgb(80,130,180), false);
        root.addView(sub);
        Date now = new Date();
        LinearLayout hero = new LinearLayout(this); hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18),dp(18),dp(18),dp(18)); hero.setBackgroundColor(Color.rgb(23,105,210));
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-1,-2); hp.topMargin=dp(20); root.addView(hero,hp);
        hero.addView(text(FestivalData.dateLine(now),22,Color.WHITE,true));
        TextView lunar=text(FestivalData.lunarLine(now),14,Color.rgb(220,238,255),false);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,-2); lp.topMargin=dp(6); hero.addView(lunar,lp);
        TextView fest=text(FestivalData.festival(now),20,Color.WHITE,true);
        LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-2,-2); fp.topMargin=dp(18); hero.addView(fest,fp);
        TextView upcoming=text("未来14天节日预览",19,Color.rgb(16,86,181),true);
        LinearLayout.LayoutParams up=new LinearLayout.LayoutParams(-1,-2); up.topMargin=dp(24); root.addView(upcoming,up);
        for(int i=0;i<14;i++){
            Calendar c=Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR,i);
            String f=FestivalData.festival(c.getTime());
            if(i==0 || !f.equals("今天没有常见固定节日")){
                TextView item=text(FestivalData.dateLine(c.getTime())+"   "+f,14,Color.rgb(45,75,110),false);
                item.setPadding(dp(12),dp(10),dp(12),dp(10));
                item.setBackgroundColor(Color.WHITE);
                LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(-1,-2); ip.topMargin=dp(7); root.addView(item,ip);
            }
        }
        TextView note=text("离线运行 · 无广告 · 无需注册",12,Color.rgb(105,135,165),false);
        note.setGravity(Gravity.CENTER); LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(-1,-2); np.topMargin=dp(24); root.addView(note,np);
        setContentView(root);
    }
}
