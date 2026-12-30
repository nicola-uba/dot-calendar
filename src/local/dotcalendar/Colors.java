package local.dotcalendar;

import android.content.Context;
import android.content.SharedPreferences;

/** The user's colours. Events are recoloured by their original Google Calendar colour. */
final class Colors {
    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("colors", Context.MODE_PRIVATE);
    }

    static int panel(Context c) {
        return prefs(c).getInt("panel", 0xFF171717);
    }

    static int accent(Context c) {
        return prefs(c).getInt("accent", 0xFFFF7A1A);
    }

    static String key(int original) {
        return "event" + (original & 0xFFFFFF);
    }

    static int event(Context c, int original) {
        return prefs(c).getInt(key(original), original | 0xFF000000);
    }
}
