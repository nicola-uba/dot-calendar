package local.dotcalendar;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class MonthTest {
    static void eq(Object want, Object got) {
        if (!want.equals(got)) throw new AssertionError("want " + want + ", got " + got);
    }

    public static void main(String[] a) {
        YearMonth dec = YearMonth.of(2026, 12);
        eq(LocalDate.of(2026, 11, 30), Month.start(dec));
        eq(5, Month.weeks(dec));
        eq(4, Month.weeks(YearMonth.of(2027, 2)));
        eq(6, Month.weeks(YearMonth.of(2027, 5)));
        eq(2440588, Month.julian(LocalDate.of(1970, 1, 1)));

        int mon = Month.julian(LocalDate.of(2026, 12, 21));
        var trip = new Month.Event("Ferie", 1, mon - 3, mon + 9, 0);
        var one = new Month.Event("Uno", 2, mon + 1, mon + 1, 5);
        eq(List.of(new Month.Chip(trip, 0, 7)), Month.chips(List.of(one, trip), mon));
        eq(true, Month.more(List.of(one, trip), mon + 1));
        eq(false, Month.more(List.of(one, trip), mon + 2));
        eq(List.of(new Month.Chip(one, 1, 1)), Month.chips(List.of(one), mon));
        eq(List.of(new Month.Chip(trip, 0, 3)), Month.chips(List.of(trip), mon + 7));
        var early = new Month.Event("Presto", 3, mon + 1, mon + 1, 1);
        eq(List.of(new Month.Chip(early, 1, 1)), Month.chips(List.of(one, early), mon));

        eq(0xFF000000, Month.on(0xFFFFD21F));
        eq(0xFFFFFFFF, Month.on(0xFF171717));
        eq(0xFF808080, Month.mix(0xFFFFFFFF, 0xFF000000, .5));
        System.out.println("ok");
    }
}
