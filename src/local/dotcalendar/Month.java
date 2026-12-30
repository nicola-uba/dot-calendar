package local.dotcalendar;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.JulianFields;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Month grid, event placement and colour maths. No Android classes, so it is tested on the Mac. */
final class Month {
    /** Days are Julian days, both inclusive, as CalendarContract.Instances gives them. */
    record Event(String title, int color, int first, int last, long begin) {}

    record Chip(Event event, int col, int span) {}

    static int julian(LocalDate d) {
        return (int) d.getLong(JulianFields.JULIAN_DAY);
    }

    static LocalDate start(YearMonth m) {
        return m.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
    }

    static int weeks(YearMonth m) {
        return (julian(m.atEndOfMonth()) - julian(start(m))) / 7 + 1;
    }

    /** The single row of chips under a week's numbers: at each free day, the event that runs longest. */
    static List<Chip> chips(List<Event> events, int monday) {
        List<Chip> out = new ArrayList<>();
        for (int col = 0; col < 7; ) {
            int day = monday + col;
            Event e = events.stream().filter(x -> x.first <= day && x.last >= day)
                    .max(Comparator.comparingInt((Event x) -> Math.min(x.last, monday + 6))
                            .thenComparing(Event::begin, Comparator.reverseOrder())).orElse(null);
            int span = e == null ? 1 : Math.min(e.last, monday + 6) - day + 1;
            if (e != null) out.add(new Chip(e, col, span));
            col += span;
        }
        return out;
    }

    static boolean more(List<Event> events, int day) {
        return events.stream().filter(x -> x.first <= day && x.last >= day).count() > 1;
    }

    /** Black or white, whichever contrasts more with the background. */
    static int on(int bg) {
        double l = .2126 * linear(bg >> 16) + .7152 * linear(bg >> 8) + .0722 * linear(bg);
        return l > .179 ? 0xFF000000 : 0xFFFFFFFF;
    }

    private static double linear(int channel) {
        double v = (channel & 255) / 255.0;
        return v <= .04045 ? v / 12.92 : Math.pow((v + .055) / 1.055, 2.4);
    }

    static int mix(int a, int b, double t) {
        int out = 0xFF;
        for (int s = 16; s >= 0; s -= 8)
            out = out << 8 | (int) Math.round((a >> s & 255) * t + (b >> s & 255) * (1 - t));
        return out;
    }
}
