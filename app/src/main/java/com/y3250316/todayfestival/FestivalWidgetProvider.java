package com.y3250316.todayfestival;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;
import java.util.Date;

public class FestivalWidgetProvider extends AppWidgetProvider {
    @Override public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        Date now = new Date();
        for (int id : ids) {
            RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.festival_widget);
            v.setTextViewText(R.id.widget_date, FestivalData.dateLine(now));
            v.setTextViewText(R.id.widget_lunar, FestivalData.lunarLine(now));
            v.setTextViewText(R.id.widget_festival, FestivalData.festival(now));
            v.setTextViewText(R.id.widget_hint, "点按应用图标，查看未来14天节日");
            manager.updateAppWidget(id, v);
        }
    }
}
