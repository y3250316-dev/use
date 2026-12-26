package com.y3250316.todayfestival;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.Calendar;
import java.util.Date;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout root;
    private LinearLayout hero;
    private TextView cityName;
    private TextView weatherIcon;
    private TextView weatherCondition;
    private TextView currentTemperature;
    private TextView highLow;
    private LinearLayout searchResults;
    private LinearLayout favoritesContainer;
    private WeatherData.Weather currentWeather;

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

    private int blend(int from, int to, float amount) {
        float a = Math.max(0f, Math.min(1f, amount));
        return Color.rgb(
                Math.round(Color.red(from) * (1 - a) + Color.red(to) * a),
                Math.round(Color.green(from) * (1 - a) + Color.green(to) * a),
                Math.round(Color.blue(from) * (1 - a) + Color.blue(to) * a)
        );
    }

    private GradientDrawable weatherBackground() {
        int theme = WeatherData.themeColor(this);
        GradientDrawable drawable;
        if (WeatherData.backgroundMode(this) == 1) {
            drawable = new GradientDrawable();
            drawable.setColor(theme);
        } else {
            int[] colors = WeatherData.backgroundColors(currentWeather);
            float tint = WeatherData.themeAlpha(this) / 100f;
            drawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    new int[] { blend(colors[0], theme, tint), blend(colors[1], theme, tint) });
        }
        drawable.setCornerRadius(dp(25));
        drawable.setStroke(dp(1), Color.argb(50, 255, 255, 255));
        return drawable;
    }

    private LinearLayout.LayoutParams marginParams(int top) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.topMargin = dp(top);
        return params;
    }

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        currentWeather = WeatherData.getCachedWeather(this);
        buildScreen();
        WeatherData.fetchWeather(this, (weather, error) -> {
            if (weather != null) {
                currentWeather = weather;
                updateWeatherUi();
            } else if (error != null) {
                Toast.makeText(this, "天气暂时无法更新，将保留缓存数据", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void buildScreen() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setClipToPadding(false);
        scroll.setBackgroundColor(Color.rgb(242, 248, 255));

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(24), dp(20), dp(24));
        scroll.addView(root, new ScrollView.LayoutParams(-1, -2));

        TextView title = text("今日节日", 27, Color.rgb(22, 86, 164), true);
        root.addView(title);
        root.addView(text("天气日历 · 晴空蓝 · 深海蓝", 12, Color.rgb(91, 133, 177), false),
                marginParams(4));

        buildWeatherCard();
        buildCityManager();
        buildThemeSettings();

        TextView upcoming = text("未来14天节日", 18, Color.rgb(22, 86, 164), true);
        root.addView(upcoming, marginParams(22));

        Calendar dayCursor = Calendar.getInstance();
        for (int i = 0; i < 14; i++) {
            Date date = dayCursor.getTime();
            String event = FestivalData.festival(date);
            if (i == 0 || !event.equals(FestivalData.noFestivalLabel())) {
                TextView item = text(FestivalData.dateLine(date) + "   " + event,
                        13, Color.rgb(49, 78, 111), false);
                item.setSingleLine(true);
                item.setEllipsize(TextUtils.TruncateAt.END);
                item.setPadding(dp(13), dp(12), dp(13), dp(12));
                item.setBackground(rounded(Color.WHITE, 17, Color.rgb(226, 238, 250)));
                root.addView(item, marginParams(8));
            }
            dayCursor.add(Calendar.DAY_OF_YEAR, 1);
        }

        TextView note = text("天气数据：Open-Meteo · 无需定位权限", 11,
                Color.rgb(112, 143, 174), false);
        note.setGravity(Gravity.CENTER);
        root.addView(note, marginParams(22));

        if (Build.VERSION.SDK_INT >= 35) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().setStatusBarColor(Color.TRANSPARENT);
            getWindow().setNavigationBarColor(Color.TRANSPARENT);
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
            scroll.setOnApplyWindowInsetsListener((view, insets) -> {
                android.graphics.Insets bars = insets.getInsets(WindowInsets.Type.systemBars());
                view.setPadding(0, dp(20) + bars.top, 0, dp(20) + bars.bottom);
                return insets;
            });
        }
        setContentView(scroll);
    }

    private void buildWeatherCard() {
        hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setPadding(dp(18), dp(17), dp(18), dp(17));
        hero.setBackground(weatherBackground());
        root.addView(hero, marginParams(18));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        top.setOrientation(LinearLayout.HORIZONTAL);
        hero.addView(top, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        top.addView(left, new LinearLayout.LayoutParams(0, -2, 1));

        cityName = text(WeatherData.getCity(this).label(), 12, Color.WHITE, true);
        left.addView(cityName);
        left.addView(text(FestivalData.dateLine(new Date()), 11, Color.rgb(231, 244, 255), false),
                marginParams(5));

        weatherIcon = text("☀", 37, Color.WHITE, true);
        weatherIcon.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(64), dp(60));
        iconParams.leftMargin = dp(4);
        top.addView(weatherIcon, iconParams);

        weatherCondition = text("正在获取天气…", 16, Color.WHITE, true);
        hero.addView(weatherCondition, marginParams(6));

        LinearLayout bottom = new LinearLayout(this);
        bottom.setOrientation(LinearLayout.HORIZONTAL);
        bottom.setGravity(Gravity.CENTER_VERTICAL);
        hero.addView(bottom, marginParams(4));

        currentTemperature = text("--°", 29, Color.WHITE, true);
        bottom.addView(currentTemperature);
        highLow = text("最高 --° · 最低 --°", 12, Color.rgb(235, 246, 255), false);
        LinearLayout.LayoutParams highParams = new LinearLayout.LayoutParams(0, -2, 1);
        highParams.leftMargin = dp(12);
        bottom.addView(highLow, highParams);

        updateWeatherUi();
    }

    private void updateWeatherUi() {
        if (hero == null) return;
        WeatherData.City city = WeatherData.getCity(this);
        cityName.setText(city.label());
        hero.setBackground(weatherBackground());
        int foreground = WeatherData.backgroundMode(this) == 1
                ? contrastingText(WeatherData.themeColor(this)) : Color.WHITE;
        int secondary = WeatherData.backgroundMode(this) == 1
                ? (foreground == Color.WHITE ? Color.rgb(225, 235, 245) : Color.rgb(55, 70, 85))
                : Color.rgb(235, 246, 255);
        cityName.setTextColor(foreground);
        weatherIcon.setTextColor(foreground);
        weatherCondition.setTextColor(foreground);
        currentTemperature.setTextColor(foreground);
        highLow.setTextColor(secondary);
        if (currentWeather == null) {
            weatherIcon.setText("☁");
            weatherCondition.setText("天气数据待获取");
            currentTemperature.setText("--°");
            highLow.setText("最高 --° · 最低 --°");
        } else {
            weatherIcon.setText(WeatherData.icon(currentWeather.code, currentWeather.isDay));
            weatherCondition.setText(WeatherData.condition(currentWeather.code));
            currentTemperature.setText(WeatherData.temperature(currentWeather.temperature));
            highLow.setText(WeatherData.highLow(currentWeather));
        }
        FestivalWidgetProvider.updateAll(this);
    }

    private void buildCityManager() {
        TextView heading = text("天气城市", 18, Color.rgb(22, 86, 164), true);
        root.addView(heading, marginParams(22));
        root.addView(text("默认城市：旧金山。搜索并选择其他城市，应用会记住你的选择。",
                12, Color.rgb(91, 133, 177), false), marginParams(5));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        root.addView(row, marginParams(10));

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextSize(14);
        input.setHint("输入城市名称，例如：东京");
        input.setPadding(dp(12), 0, dp(12), 0);
        input.setBackground(rounded(Color.WHITE, 14, Color.rgb(220, 234, 249)));
        row.addView(input, new LinearLayout.LayoutParams(0, dp(48), 1));

        Button search = new Button(this);
        search.setText("搜索");
        LinearLayout.LayoutParams searchParams = new LinearLayout.LayoutParams(-2, dp(48));
        searchParams.leftMargin = dp(8);
        row.addView(search, searchParams);

        searchResults = new LinearLayout(this);
        searchResults.setOrientation(LinearLayout.VERTICAL);
        root.addView(searchResults, marginParams(4));

        search.setOnClickListener(v -> {
            String query = input.getText().toString().trim();
            if (query.isEmpty()) {
                Toast.makeText(this, "先输入城市名称", Toast.LENGTH_SHORT).show();
                return;
            }
            search.setEnabled(false);
            searchResults.removeAllViews();
            searchResults.addView(text("正在搜索…", 12, Color.GRAY, false));
            WeatherData.searchCities(this, query, (cities, error) -> {
                search.setEnabled(true);
                searchResults.removeAllViews();
                if (error != null) {
                    searchResults.addView(text("搜索失败，请检查网络后重试。", 12,
                            Color.rgb(160, 80, 80), false));
                    return;
                }
                if (cities.isEmpty()) {
                    searchResults.addView(text("没有找到匹配城市，请换个关键词。", 12,
                            Color.rgb(91, 133, 177), false));
                    return;
                }
                for (WeatherData.City city : cities) {
                    Button result = new Button(this);
                    result.setText(city.label() + "  ·  使用此城市");
                    result.setTextSize(12);
                    searchResults.addView(result, marginParams(4));
                    result.setOnClickListener(view -> chooseCity(city));
                }
            });
        });

        TextView favoritesTitle = text("已收藏城市（点击切换，长按移除）", 13,
                Color.rgb(67, 105, 145), true);
        root.addView(favoritesTitle, marginParams(12));
        favoritesContainer = new LinearLayout(this);
        favoritesContainer.setOrientation(LinearLayout.VERTICAL);
        root.addView(favoritesContainer, marginParams(5));
        refreshFavorites();
    }

    private void chooseCity(WeatherData.City city) {
        WeatherData.setCity(this, city);
        currentWeather = WeatherData.getCachedWeather(this);
        updateWeatherUi();
        refreshFavorites();
        WeatherData.fetchWeather(this, (weather, error) -> {
            if (weather != null) {
                currentWeather = weather;
                updateWeatherUi();
            } else {
                Toast.makeText(this, "城市已切换，天气稍后更新", Toast.LENGTH_SHORT).show();
            }
        });
        Toast.makeText(this, "天气城市已切换为 " + city.name, Toast.LENGTH_SHORT).show();
    }

    private void refreshFavorites() {
        if (favoritesContainer == null) return;
        favoritesContainer.removeAllViews();
        WeatherData.City active = WeatherData.getCity(this);
        for (WeatherData.City city : WeatherData.getFavorites(this)) {
            Button item = new Button(this);
            item.setText((city.key().equals(active.key()) ? "✓  " : "") + city.label());
            item.setTextSize(12);
            favoritesContainer.addView(item, marginParams(3));
            item.setOnClickListener(v -> chooseCity(city));
            item.setOnLongClickListener(v -> {
                if (!city.key().equals(active.key())) {
                    WeatherData.removeFavorite(this, city);
                    refreshFavorites();
                    Toast.makeText(this, "已移除收藏", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, "当前城市不能从收藏中移除", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
        }
    }

    private void buildThemeSettings() {
        TextView heading = text("外观设置", 18, Color.rgb(22, 86, 164), true);
        root.addView(heading, marginParams(22));
        TextView hint = text("天气渐变会随天气和昼夜变化；主题色可以叠加调整。",
                12, Color.rgb(91, 133, 177), false);
        root.addView(hint, marginParams(5));

        Button colorButton = new Button(this);
        colorButton.setText("自定义主题颜色与透明度");
        root.addView(colorButton, marginParams(8));
        colorButton.setOnClickListener(v -> showThemeDialog());
    }

    private int contrastingText(int color) {
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.58 ? Color.rgb(24, 42, 58) : Color.WHITE;
    }

    private void showThemeDialog() {
        int initial = WeatherData.themeColor(this);
        int[] mode = { WeatherData.backgroundMode(this) };
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(8), dp(18), dp(4));

        TextView preview = text("主题预览", 15, Color.WHITE, true);
        preview.setGravity(Gravity.CENTER);
        preview.setPadding(dp(12), dp(16), dp(12), dp(16));
        panel.addView(preview, new LinearLayout.LayoutParams(-1, -2));

        LinearLayout modes = new LinearLayout(this);
        modes.setOrientation(LinearLayout.HORIZONTAL);
        Button weatherMode = new Button(this);
        weatherMode.setText("天气渐变");
        Button solidMode = new Button(this);
        solidMode.setText("纯色背景");
        modes.addView(weatherMode, new LinearLayout.LayoutParams(0, -2, 1));
        modes.addView(solidMode, new LinearLayout.LayoutParams(0, -2, 1));
        panel.addView(modes, marginParams(8));

        int[] channels = { Color.red(initial), Color.green(initial), Color.blue(initial),
                WeatherData.themeAlpha(this) };
        String[] labels = { "红色", "绿色", "蓝色", "渐变叠加强度（纯色模式不适用）" };
        SeekBar[] bars = new SeekBar[4];
        TextView[] values = new TextView[4];
        for (int i = 0; i < 4; i++) {
            TextView label = text(labels[i] + "：" + channels[i], 12,
                    Color.rgb(65, 92, 122), false);
            panel.addView(label, marginParams(5));
            values[i] = label;
            SeekBar seek = new SeekBar(this);
            seek.setMax(i == 3 ? 100 : 255);
            seek.setProgress(channels[i]);
            panel.addView(seek, new LinearLayout.LayoutParams(-1, -2));
            bars[i] = seek;
        }

        Runnable updatePreview = () -> {
            int color = Color.rgb(bars[0].getProgress(), bars[1].getProgress(), bars[2].getProgress());
            for (int i = 0; i < 4; i++) values[i].setText(labels[i] + "：" + bars[i].getProgress());
            if (mode[0] == 1) {
                preview.setBackground(rounded(color, 18, Color.rgb(220, 230, 240)));
                preview.setTextColor(contrastingText(color));
            } else {
                int[] colors = WeatherData.backgroundColors(currentWeather);
                float amount = bars[3].getProgress() / 100f;
                preview.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[] { blend(colors[0], color, amount), blend(colors[1], color, amount) }));
                preview.setTextColor(Color.WHITE);
            }
        };
        for (SeekBar bar : bars) bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                updatePreview.run();
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        panel.addView(text("预设配色", 13, Color.rgb(65, 92, 122), true), marginParams(10));
        int[] palette = {
                Color.rgb(45, 126, 194), Color.rgb(91, 178, 235),
                Color.rgb(83, 170, 151), Color.rgb(151, 139, 201),
                Color.rgb(61, 82, 105), Color.rgb(205, 166, 125),
                Color.rgb(190, 202, 214), Color.rgb(30, 43, 65)
        };
        String[] paletteNames = { "海洋蓝", "晴空蓝", "薄荷绿", "雾紫",
                "深海灰", "暖沙色", "银灰", "夜幕黑" };
        for (int rowIndex = 0; rowIndex < 2; rowIndex++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            panel.addView(row, marginParams(2));
            for (int col = 0; col < 4; col++) {
                final int index = rowIndex * 4 + col;
                Button swatch = new Button(this);
                swatch.setText(paletteNames[index]);
                swatch.setTextSize(10);
                swatch.setPadding(dp(2), 0, dp(2), 0);
                swatch.setBackground(rounded(palette[index], 12, Color.rgb(220, 230, 240)));
                swatch.setTextColor(contrastingText(palette[index]));
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(42), 1);
                params.setMargins(dp(2), dp(2), dp(2), dp(2));
                row.addView(swatch, params);
                swatch.setOnClickListener(v -> {
                    bars[0].setProgress(Color.red(palette[index]));
                    bars[1].setProgress(Color.green(palette[index]));
                    bars[2].setProgress(Color.blue(palette[index]));
                    updatePreview.run();
                });
            }
        }
        weatherMode.setOnClickListener(v -> { mode[0] = 0; updatePreview.run(); });
        solidMode.setOnClickListener(v -> { mode[0] = 1; updatePreview.run(); });
        updatePreview.run();

        ScrollView dialogScroll = new ScrollView(this);
        dialogScroll.setFillViewport(false);
        dialogScroll.setClipToPadding(false);
        dialogScroll.addView(panel, new ScrollView.LayoutParams(-1, -2));

        new AlertDialog.Builder(this)
                .setTitle("自定义外观")
                .setView(dialogScroll)
                .setNeutralButton("恢复默认", (dialog, which) -> {
                    WeatherData.saveTheme(this, Color.rgb(45, 126, 194), 12, 0);
                    updateWeatherUi();
                })
                .setNegativeButton("取消", null)
                .setPositiveButton("应用", (dialog, which) -> {
                    int color = Color.rgb(bars[0].getProgress(), bars[1].getProgress(), bars[2].getProgress());
                    WeatherData.saveTheme(this, color, bars[3].getProgress(), mode[0]);
                    updateWeatherUi();
                })
                .show();
    }
}
