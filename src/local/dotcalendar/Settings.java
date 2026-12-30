package local.dotcalendar;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.appwidget.AppWidgetManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;
import java.time.YearMonth;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntConsumer;

/** Calendar permission, live preview and colour choices. */
public class Settings extends Activity {
    private static final double[] SHADES = {1, .75, .55, .35, .2};
    private LinearLayout list;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        int id = getIntent().getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
        if (id != 0) setResult(RESULT_OK, new Intent().putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id));
        list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(dp(16), dp(16), dp(16), dp(32));
        ScrollView scroll = new ScrollView(this);
        scroll.setFitsSystemWindows(true);
        scroll.addView(list);
        setContentView(scroll);
        if (!Draw.allowed(this)) requestPermissions(new String[]{Manifest.permission.READ_CALENDAR}, 1);
    }

    @Override
    protected void onResume() {
        super.onResume();
        show();
    }

    private void show() {
        Widget.updateAll(this);
        Clock.updateAll(this);
        list.removeAllViews();
        ImageView preview = new ImageView(this);
        int w = getResources().getDisplayMetrics().widthPixels - dp(32);
        preview.setImageBitmap(Draw.month(this, YearMonth.now(), w, w * 352 / 300));
        preview.setContentDescription(getString(R.string.preview));
        list.addView(preview);
        if (!Draw.allowed(this)) {
            // After two refusals Android no longer shows the dialog, so open the app's page.
            button(R.string.allow, () -> startActivity(new Intent(
                    android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    android.net.Uri.fromParts("package", getPackageName(), null))));
            return;
        }

        title(R.string.calendar);
        color(getString(R.string.panel), "panel", Colors.panel(this));
        color(getString(R.string.accent), "accent", Colors.accent(this));
        button(R.string.grey_orange, () -> theme(0xFF171717, 0xFFFF7A1A));
        button(R.string.grey_yellow, () -> theme(0xFF1A1A1A, 0xFFFFD21F));
        button(R.string.black_red, () -> theme(0xFF0D0D0D, 0xFFD71921));

        title(R.string.events);
        Map<Integer, String> seen = new LinkedHashMap<>();
        for (int i = 0; i < 3; i++)
            for (Month.Event e : Draw.events(this, YearMonth.now().plusMonths(i))) seen.putIfAbsent(e.color(), e.title());
        seen.forEach((original, sample) -> color(sample, Colors.key(original), Colors.event(this, original)));
        button(R.string.match_accent, () -> {
            SharedPreferences.Editor e = Colors.prefs(this).edit();
            List<Integer> all = List.copyOf(seen.keySet());
            for (int i = 0; i < all.size(); i++)
                e.putInt(Colors.key(all.get(i)), Month.mix(Colors.accent(this), 0xFF777777, SHADES[i % SHADES.length]));
            e.apply();
        });
        button(R.string.original_colours, () -> {
            SharedPreferences.Editor e = Colors.prefs(this).edit();
            for (String k : Colors.prefs(this).getAll().keySet()) if (k.startsWith("event")) e.remove(k);
            e.apply();
        });
    }

    private void theme(int panel, int accent) {
        Colors.prefs(this).edit().putInt("panel", panel).putInt("accent", accent).apply();
    }

    private void title(int s) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(18);
        t.setPadding(0, dp(20), 0, dp(4));
        t.setAccessibilityHeading(true);
        list.addView(t);
    }

    private void button(int s, Runnable run) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setOnClickListener(v -> {
            run.run();
            show();
        });
        list.addView(b);
    }

    private void color(String label, String key, int now) {
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextSize(16);
        t.setMinHeight(dp(48));
        t.setGravity(android.view.Gravity.CENTER_VERTICAL);
        GradientDrawable dot = new GradientDrawable();
        dot.setShape(GradientDrawable.OVAL);
        dot.setColor(now);
        dot.setStroke(dp(1), 0xFF888888);
        dot.setSize(dp(28), dp(28));
        t.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, dot, null);
        t.setOnClickListener(v -> pick(label, now, c -> {
            Colors.prefs(this).edit().putInt(key, c).apply();
            show();
        }));
        list.addView(t);
    }

    /** Android has no built-in colour picker: hue, saturation and brightness bars, plus the hex code. */
    private void pick(String label, int now, IntConsumer done) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(24), dp(12), dp(24), 0);
        View swatch = new View(this);
        swatch.setBackgroundColor(now);
        box.addView(swatch, new LinearLayout.LayoutParams(-1, dp(56)));
        EditText hex = new EditText(this);
        hex.setSingleLine();
        hex.setContentDescription(getString(R.string.colour_code));
        hex.setText(String.format("#%06X", now & 0xFFFFFF));
        float[] hsv = new float[3];
        Color.colorToHSV(now, hsv);
        int[] names = {R.string.hue, R.string.saturation, R.string.brightness};
        int[] max = {360, 100, 100};
        for (int i = 0; i < 3; i++) {
            int n = i;
            TextView t = new TextView(this);
            t.setText(names[i]);
            box.addView(t);
            SeekBar bar = new SeekBar(this);
            bar.setContentDescription(getString(names[i]));
            bar.setMax(max[i]);
            bar.setProgress(Math.round(i == 0 ? hsv[0] : hsv[i] * 100));
            bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar s, int v, boolean user) {
                    hsv[n] = n == 0 ? v : v / 100f;
                    int c = Color.HSVToColor(hsv);
                    swatch.setBackgroundColor(c);
                    hex.setText(String.format("#%06X", c & 0xFFFFFF));
                }

                @Override
                public void onStartTrackingTouch(SeekBar s) {}

                @Override
                public void onStopTrackingTouch(SeekBar s) {}
            });
            box.addView(bar, new LinearLayout.LayoutParams(-1, dp(40)));
        }
        box.addView(hex);
        AlertDialog d = new AlertDialog.Builder(this).setTitle(label).setView(box).setPositiveButton(R.string.use, null)
                .setNegativeButton(R.string.cancel, null).show();
        d.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String s = hex.getText().toString().trim();
            if (!s.matches("#?[0-9a-fA-F]{6}")) {
                hex.setError(getString(R.string.bad_code));
                return;
            }
            done.accept(0xFF000000 | Integer.parseInt(s.replace("#", ""), 16));
            d.dismiss();
        });
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
