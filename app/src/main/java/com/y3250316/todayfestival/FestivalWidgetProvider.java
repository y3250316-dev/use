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
        views.setImageViewResource(R.id.widget_background, WeatherData.backgroundResource(weather));

        int theme = WeatherData.themeColor(context);
        int alpha = WeatherData.themeAlpha(context);
        views.setInt(R.id.widget_tint, "setBackgroundColor",
                Color.argb(alpha * 255 / 100, Color.red(theme), Color.green(theme), Color.blue(theme)));

        if (expanded) {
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
