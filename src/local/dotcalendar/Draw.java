package local.dotcalendar;

import android.Manifest;
import android.content.ContentUris;
import android.content.Context;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.net.Uri;
import android.provider.CalendarContract.Attendees;
import android.provider.CalendarContract.Instances;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Reads the events and paints the whole widget into one bitmap; RemoteViews cannot use a bundled font. */
final class Draw {
    /** The layout is designed on a 300-unit wide panel. */
    static final float WIDTH = 300, HEADER = 56, TOP = 78;

    static boolean allowed(Context c) {
        return c.checkSelfPermission(Manifest.permission.READ_CALENDAR) == PackageManager.PERMISSION_GRANTED;
    }

    static List<Month.Event> events(Context c, YearMonth m) {
        List<Month.Event> out = new ArrayList<>();
        if (!allowed(c)) return out;
        int first = Month.julian(Month.start(m)), last = first + Month.weeks(m) * 7 - 1;
        Uri.Builder uri = Instances.CONTENT_BY_DAY_URI.buildUpon();
        ContentUris.appendId(uri, first);
        ContentUris.appendId(uri, last);
        String[] cols = {Instances.TITLE, Instances.DISPLAY_COLOR, Instances.START_DAY, Instances.END_DAY, Instances.BEGIN};
        try (Cursor q = c.getContentResolver().query(uri.build(), cols, Instances.VISIBLE + "=1 AND IFNULL("
                + Instances.SELF_ATTENDEE_STATUS + ",0)!=" + Attendees.ATTENDEE_STATUS_DECLINED, null, null)) {
            while (q != null && q.moveToNext())
                out.add(new Month.Event(q.isNull(0) ? c.getString(R.string.untitled) : q.getString(0), q.getInt(1), q.getInt(2),
                        q.getInt(3), q.getLong(4)));
        }
        return out;
    }

    static Bitmap month(Context c, YearMonth m, int w, int h) {
        Bitmap bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas g = new Canvas(bmp);
        float s = w / WIDTH, height = h / s;
        g.scale(s, s);
        int panel = Colors.panel(c), accent = Colors.accent(c), text = Month.on(panel);
        int line = Month.mix(text, panel, .2), muted = Month.mix(text, panel, .72);
        Typeface dots = new Typeface.Builder(c.getAssets(), "Doto.ttf").setFontVariationSettings("'wght' 900").build();
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        Path clip = new Path();
        clip.addRoundRect(0, 0, WIDTH, height, 28, 28, Path.Direction.CW);
        g.clipPath(clip);
        g.drawColor(panel);

        LocalDate today = LocalDate.now();
        Locale lang = Locale.forLanguageTag(c.getString(R.string.lang));
        String name = m.format(DateTimeFormatter.ofPattern(m.getYear() == today.getYear() ? "LLLL" : "LLL yy", lang));
        p.setTypeface(dots);
        p.setTextSize(24);
        p.setColor(text);
        g.drawText(name.substring(0, 1).toUpperCase(lang) + name.substring(1), 18, 37, p);
        p.setColor(accent);
        g.drawRoundRect(242, 13, 289, 43, 15, 15, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(2);
        p.setColor(text);
        g.drawLines(new float[]{160, 22, 154, 28, 154, 28, 160, 34, 204, 22, 210, 28, 210, 28, 204, 34}, p);
        p.setColor(Month.on(accent));
        g.drawLines(new float[]{258.5f, 28, 272.5f, 28, 265.5f, 21, 265.5f, 35}, p);
        p.setStyle(Paint.Style.FILL);
        p.setTypeface(Typeface.DEFAULT);
        p.setTextAlign(Paint.Align.CENTER);

        if (!allowed(c)) {
            p.setTextSize(14);
            p.setColor(text);
            g.drawText(c.getString(R.string.tap_to_allow), WIDTH / 2, height / 2, p);
            return bmp;
        }

        float cell = WIDTH / 7;
        p.setTextSize(12);
        p.setColor(muted);
        String days = c.getString(R.string.weekdays);
        for (int i = 0; i < 7; i++) g.drawText(days.substring(i, i + 1), cell * (i + .5f), 71, p);

        List<Month.Event> events = events(c, m);
        LocalDate start = Month.start(m);
        int weeks = Month.weeks(m);
        float row = (height - TOP) / weeks;
        // A six-week month in a short widget squeezes the rows instead of overlapping them.
        float k = Math.min(1, row / 50);
        for (int r = 0; r < weeks; r++) {
            float y = TOP + r * row;
            int monday = Month.julian(start) + r * 7;
            p.setColor(line);
            p.setStrokeWidth(1);
            g.drawLine(0, y, WIDTH, y, p);
            for (int i = 1; i < 7; i++) g.drawLine(cell * i, r == 0 ? y - 8 : y, cell * i, y + row, p);
            for (int i = 0; i < 7; i++) {
                LocalDate d = start.plusDays(r * 7 + i);
                float x = cell * (i + .5f);
                boolean now = d.equals(today);
                if (now) {
                    p.setColor(accent);
                    g.drawCircle(x, y + 11 * k, 10 * k, p);
                }
                p.setTypeface(dots);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(16 * k);
                p.setColor(now ? Month.on(accent) : YearMonth.from(d).equals(m) ? text : Month.mix(text, panel, .5));
                g.drawText(String.valueOf(d.getDayOfMonth()), x, y + 16.5f * k, p);
                if (Month.more(events, monday + i)) {
                    p.setColor(muted);
                    for (int n = 0; n < 3; n++) g.drawCircle(cell * i + 7 + n * 4.5f, y + 43 * k, 1.4f * k, p);
                }
            }
            p.setTypeface(Typeface.DEFAULT);
            p.setTextAlign(Paint.Align.LEFT);
            p.setTextSize(9 * k);
            for (Month.Chip chip : Month.chips(events, monday)) {
                int bg = Colors.event(c, chip.event().color());
                float x = cell * chip.col() + 3, end = cell * (chip.col() + chip.span()) - 2;
                p.setColor(bg);
                g.drawRoundRect(x, y + 22 * k, end, y + 37 * k, 4, 4, p);
                g.save();
                g.clipRect(x, y, end - 1, y + row);
                p.setColor(Month.on(bg));
                g.drawText(chip.event().title(), x + 2.5f, y + 33 * k, p);
                g.restore();
            }
        }
        return bmp;
    }
}
