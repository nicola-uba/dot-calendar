package local.dotcalendar;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.provider.CalendarContract;
import android.util.TypedValue;
import android.widget.RemoteViews;
import java.time.YearMonth;
import java.time.ZoneId;

public class Widget extends AppWidgetProvider {
    private static final String GOOGLE = "com.google.android.calendar";

    private static SharedPreferences offsets(Context c) {
        return c.getSharedPreferences("offsets", Context.MODE_PRIVATE);
    }

    static void updateAll(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        for (int id : m.getAppWidgetIds(new ComponentName(c, Widget.class))) update(c, m, id);
    }

    @Override
    public void onReceive(Context c, Intent i) {
        String action = String.valueOf(i.getAction());
        int id = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        switch (action) {
            case "prev", "next", "today" -> {
                int step = action.equals("prev") ? -1 : 1;
                String key = String.valueOf(id);
                offsets(c).edit().putInt(key, action.equals("today") ? 0 : offsets(c).getInt(key, 0) + step).apply();
                update(c, AppWidgetManager.getInstance(c), id);
            }
            case Intent.ACTION_TIME_CHANGED, Intent.ACTION_TIMEZONE_CHANGED, Intent.ACTION_LOCALE_CHANGED -> updateAll(c);
            default -> super.onReceive(c, i);
        }
    }

    // shortcut: "today" can lag midnight by up to 30 minutes (updatePeriodMillis), use an alarm if that matters
    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) update(c, m, id);
        Refresh.schedule(c);
    }

    @Override
    public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) {
        update(c, m, id);
    }

    @Override
    public void onDeleted(Context c, int[] ids) {
        SharedPreferences.Editor e = offsets(c).edit();
        for (int id : ids) e.remove(String.valueOf(id));
        e.apply();
    }

    private static void update(Context c, AppWidgetManager m, int id) {
        Bundle o = m.getAppWidgetOptions(id);
        int wdp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH), hdp = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT);
        if (wdp <= 0) wdp = 320;
        if (hdp <= 0) hdp = 370;
        float density = c.getResources().getDisplayMetrics().density;
        YearMonth month = YearMonth.now().plusMonths(offsets(c).getInt(String.valueOf(id), 0));

        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setImageViewBitmap(R.id.image, Draw.month(c, month, Math.round(wdp * density), Math.round(hdp * density)));
        v.setViewLayoutHeight(R.id.header, wdp * Draw.HEADER / Draw.WIDTH, TypedValue.COMPLEX_UNIT_DIP);
        v.setOnClickPendingIntent(R.id.today, step(c, id, "today"));
        v.setOnClickPendingIntent(R.id.prev, step(c, id, "prev"));
        v.setOnClickPendingIntent(R.id.next, step(c, id, "next"));
        v.setOnClickPendingIntent(R.id.add, activity(c, id,
                new Intent(Intent.ACTION_INSERT, CalendarContract.Events.CONTENT_URI).setPackage(GOOGLE)));
        long at = (month.equals(YearMonth.now()) ? java.time.LocalDate.now() : month.atDay(1))
                .atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli();
        v.setOnClickPendingIntent(R.id.image, activity(c, id, Draw.allowed(c)
                ? new Intent(Intent.ACTION_VIEW, Uri.parse("content://com.android.calendar/time/" + at)).setPackage(GOOGLE)
                : new Intent(c, Settings.class)));
        m.updateAppWidget(id, v);
    }

    private static PendingIntent step(Context c, int id, String action) {
        Intent i = new Intent(c, Widget.class).setAction(action).putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
        return PendingIntent.getBroadcast(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent activity(Context c, int id, Intent i) {
        return PendingIntent.getActivity(c, id, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
