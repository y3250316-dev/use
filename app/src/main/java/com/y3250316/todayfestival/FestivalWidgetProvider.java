package com.y3250316.todayfestival;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.RemoteViews;

import java.util.Date;

public class FestivalWidgetProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) updateWidget(context, manager, id);
        WeatherData.refreshIfNeeded(context);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager,
                                          int appWidgetId, Bundle newOptions) {
        updateWidget(context, manager, appWidgetId);
    }

    public static void updateAll(Context context) {
        Context app = context.getApplicationContext();
        AppWidgetManager manager = AppWidgetManager.getInstance(app);
        int[] ids = manager.getAppWidgetIds(new ComponentName(app, FestivalWidgetProvider.class));
        for (int id : ids) updateWidget(app, manager, id);
    }

    private static int contrastingText(int color) {
        double luminance = (0.299 * Color.red(color) + 0.587 * Color.green(color)
                + 0.114 * Color.blue(color)) / 255.0;
        return luminance > 0.58 ? Color.rgb(24, 42, 58) : Color.WHITE;
    }

    private static void updateWidget(Context context, AppWidgetManager manager, int id) {
        Bundle options = manager.getAppWidgetOptions(id);
        int minHeight = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 70);
        boolean expanded = minHeight >= 105;
        int layout = expanded ? R.layout.festival_widget_expanded : R.layout.festival_widget_compact;
        RemoteViews views = new RemoteViews(context.getPackageName(), layout);

        Date now = new Date();
        views.setTextViewText(R.id.widget_date, FestivalData.dateLine(now));
        WeatherData.City city = WeatherData.getCity(context);
        WeatherData.Weather weather = WeatherData.getCachedWeather(context);

        views.setTextViewText(R.id.widget_city, city.name);
        views.setTextViewText(R.id.widget_weather_icon,
                WeatherData.icon(weather == null ? 0 : weather.code, weather == null || weather.isDay));
        views.setTextViewText(R.id.widget_weather_text,
                weather == null ? "等待天气数据" : WeatherData.condition(weather.code));
        views.setTextViewText(R.id.widget_temperature,
                weather == null ? "--°" : WeatherData.temperature(weather.temperature));
        views.setTextViewText(R.id.widget_high_low, WeatherData.highLow(weather));
        int theme = WeatherData.themeColor(context);
        int alpha = WeatherData.themeAlpha(context);
        boolean solid = WeatherData.backgroundMode(context) == 1;
        views.setImageViewResource(R.id.widget_background, WeatherData.backgroundResource(weather));
        views.setInt(R.id.widget_tint, "setBackgroundColor", solid ? theme
                : Color.argb(alpha * 255 / 100, Color.red(theme), Color.green(theme), Color.blue(theme)));
        int foreground = solid ? contrastingText(theme) : Color.WHITE;
        int secondary = solid
                ? (foreground == Color.WHITE ? Color.rgb(225, 235, 245) : Color.rgb(55, 70, 85))
                : Color.rgb(234, 245, 255);
        views.setTextColor(R.id.widget_date, foreground);
        views.setTextColor(R.id.widget_city, secondary);
        views.setTextColor(R.id.widget_temperature, foreground);
        views.setTextColor(R.id.widget_weather_icon, foreground);
        views.setTextColor(R.id.widget_weather_text, foreground);
        views.setTextColor(R.id.widget_high_low, secondary);

        if (expanded) {
            views.setTextColor(R.id.widget_lunar, secondary);
            views.setTextColor(R.id.widget_festival, foreground);
            views.setTextColor(R.id.widget_source, secondary);
            views.setTextViewText(R.id.widget_lunar, FestivalData.lunarLine(now));
            views.setTextViewText(R.id.widget_festival, FestivalData.festival(now));
            views.setTextViewText(R.id.widget_source, weather == null ? "天气数据待更新" : "天气来自 Open-Meteo");
        }

        Intent launchIntent = new Intent(context, MainActivity.class);
        PendingIntent clickIntent = PendingIntent.getActivity(
                context, 0, launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
        views.setOnClickPendingIntent(R.id.widget_root, clickIntent);
        manager.updateAppWidget(id, views);
    }

    @Override
    public void onReceive(Context context, Intent intent) {
        String action = intent == null ? null : intent.getAction();
        if (Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action)
                || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_LOCALE_CHANGED.equals(action)) {
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            int[] ids = manager.getAppWidgetIds(
                    new ComponentName(context, FestivalWidgetProvider.class)
            );
            for (int id : ids) updateWidget(context, manager, id);
            if (Intent.ACTION_DATE_CHANGED.equals(action)) WeatherData.refreshIfNeeded(context);
            return;
        }
        super.onReceive(context, intent);
    }
}
