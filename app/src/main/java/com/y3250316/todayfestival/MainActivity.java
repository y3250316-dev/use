package com.y3250316.todayfestival;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Calendar;
import java.util.Date;

public class MainActivity extends Activity {
    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private GradientDrawable rounded(int color, int radiusDp, int borderColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setStroke(dp(1), borderColor);
        return drawable;
    }

    private GradientDrawable heroBackground() {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[] { Color.rgb(35, 112, 197), Color.rgb(81, 157, 220) }
        );
        drawable.setCornerRadius(dp(26));
        drawable.setStroke(dp(1), Color.argb(55, 255, 255, 255));
        return drawable;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Color.rgb(242, 248, 255));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.WRAP_CONTENT
        ));

        TextView title = text("今日节日", 27, Color.rgb(22, 86, 164), true);
        root.addView(title);

        TextView subtitle = text("晴空蓝 · 深海蓝 · 冰川白", 12, Color.rgb(91, 133, 177), false);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(4);
        root.addView(subtitle, subtitleParams);

        Date now = new Date();
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18), dp(18), dp(18), dp(18));
        hero.setBackground(heroBackground());
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(-1, -2);
        heroParams.topMargin = dp(18);
        root.addView(hero, heroParams);

        hero.addView(text(FestivalData.dateLine(now), 21, Color.WHITE, true));

        TextView lunar = text(FestivalData.lunarLine(now), 13, Color.rgb(229, 242, 255), false);
        LinearLayout.LayoutParams lunarParams = new LinearLayout.LayoutParams(-1, -2);
        lunarParams.topMargin = dp(6);
        hero.addView(lunar, lunarParams);

        View divider = new View(this);
        divider.setBackgroundColor(Color.argb(75, 255, 255, 255));
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(-1, dp(1));
        dividerParams.topMargin = dp(14);
        dividerParams.bottomMargin = dp(12);
        hero.addView(divider, dividerParams);

        TextView festival = text(FestivalData.festival(now), 19, Color.WHITE, true);
        hero.addView(festival);

        TextView heroHint = text("本地日期 · 离线显示", 11, Color.rgb(229, 242, 255), false);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(-1, -2);
        hintParams.topMargin = dp(6);
        hero.addView(heroHint, hintParams);

        TextView upcoming = text("未来14天节日", 18, Color.rgb(22, 86, 164), true);
        LinearLayout.LayoutParams upcomingParams = new LinearLayout.LayoutParams(-1, -2);
        upcomingParams.topMargin = dp(22);
        root.addView(upcoming, upcomingParams);

        Calendar dayCursor = Calendar.getInstance();
        for (int i = 0; i < 14; i++) {
            Date date = dayCursor.getTime();
            String event = FestivalData.festival(date);
            if (i == 0 || !event.equals(FestivalData.noFestivalLabel())) {
                TextView item = text(
                        FestivalData.dateLine(date) + "   " + event,
                        13,
                        Color.rgb(49, 78, 111),
                        false
                );
                item.setSingleLine(true);
                item.setEllipsize(TextUtils.TruncateAt.END);
                item.setPadding(dp(13), dp(12), dp(13), dp(12));
                item.setBackground(rounded(
                        Color.WHITE,
                        17,
                        Color.rgb(226, 238, 250)
                ));

                LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(-1, -2);
                itemParams.topMargin = dp(8);
                root.addView(item, itemParams);
            }
            dayCursor.add(Calendar.DAY_OF_YEAR, 1);
        }

        TextView note = text("离线运行 · 无广告 · 无需注册", 11, Color.rgb(112, 143, 174), false);
        note.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.topMargin = dp(22);
        noteParams.bottomMargin = dp(8);
        root.addView(note, noteParams);

        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                            | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
            );
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(dp(20), dp(20) + bars.top, dp(20), dp(20) + bars.bottom);
                return insets;
            });
        }

        setContentView(scroll);
    }
}
