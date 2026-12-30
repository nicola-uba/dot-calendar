package local.dotcalendar;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.res.ColorStateList;
import android.widget.RemoteViews;

/** Dotted clock in the calendar's colours. The TextClocks tick by themselves in the launcher. */
public class Clock extends AppWidgetProvider {
    static void updateAll(Context c) {
        int panel = Colors.panel(c), text = Month.on(panel);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.clock);
        for (int id : new int[]{android.R.id.background, R.id.holes})
            v.setColorStateList(id, "setBackgroundTintList", ColorStateList.valueOf(panel));
        v.setTextColor(R.id.colon, Colors.accent(c));
        for (int id : new int[]{R.id.hours, R.id.minutes, R.id.date}) v.setTextColor(id, text);
        AppWidgetManager.getInstance(c).updateAppWidget(new ComponentName(c, Clock.class), v);
    }

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        updateAll(c);
    }
}
