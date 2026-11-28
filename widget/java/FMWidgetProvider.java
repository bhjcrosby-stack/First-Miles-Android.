package com.firstmiles.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.widget.RemoteViews;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Home-screen widget: flame streak, this week's days, next run and level bar. */
public class FMWidgetProvider extends AppWidgetProvider {
    static final String PREFS = "fm_widget";
    private static final int WHITE = 0xFFF2F7F4, MUTED = 0xFF9FB5AC, LIME = 0xFFC6F26B, ORANGE = 0xFFFF9F1C;
    private static final int[] DOT = {R.id.fm_d0, R.id.fm_d1, R.id.fm_d2, R.id.fm_d3, R.id.fm_d4, R.id.fm_d5, R.id.fm_d6};
    private static final int[] LET = {R.id.fm_l0, R.id.fm_l1, R.id.fm_l2, R.id.fm_l3, R.id.fm_l4, R.id.fm_l5, R.id.fm_l6};

    @Override
    public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        for (int id : ids) m.updateAppWidget(id, build(c));
    }

    public static void refresh(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        int[] ids = m.getAppWidgetIds(new ComponentName(c, FMWidgetProvider.class));
        for (int id : ids) m.updateAppWidget(id, build(c));
    }

    private static String day(Calendar cal) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.getTime());
    }

    private static String pretty(String iso) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(iso);
            return new SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(d);
        } catch (Exception e) {
            return iso;
        }
    }

    static RemoteViews build(Context c) {
        SharedPreferences p = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.fm_widget);

        Calendar cal = Calendar.getInstance();
        String today = day(cal);
        int dayIdx = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7;   // Monday = 0
        cal.add(Calendar.DATE, 1);
        String tomorrow = day(cal);
        Calendar mo = Calendar.getInstance();
        mo.add(Calendar.DATE, -dayIdx);
        String week = day(mo);

        boolean set = p.getBoolean("set", false);
        boolean sameWeek = week.equals(p.getString("week", ""));
        int streak = p.getInt("streak", 0);
        int wkT = Math.max(1, p.getInt("wkT", 3));
        int wkN = sameWeek ? p.getInt("wkN", 0) : 0;
        String days = sameWeek ? p.getString("days", ".......") : ".......";
        String last = p.getString("last", "");
        String nd = p.getString("nextDate", "");
        String nt = p.getString("nextTitle", "");
        int nm = p.getInt("nextMin", 0);
        boolean done = today.equals(last);
        int left = wkT - wkN, daysLeft = 7 - dayIdx;
        boolean risk = set && !done && streak > 0 && left > 0 && left >= daysLeft;

        String head, sub;
        int headColor = WHITE;
        if (!set) {
            head = "Let's go running";
            sub = "Open First Miles to build your plan";
        } else if (done) {
            head = "Done today ✓";
            headColor = LIME;
            sub = nd.isEmpty() ? "Nice work. Rest up." : "Next: " + nt + " · " + (nd.equals(tomorrow) ? "tomorrow" : pretty(nd));
        } else if (risk) {
            head = "Streak at risk";
            headColor = ORANGE;
            sub = left + (left == 1 ? " session" : " sessions") + " left this week";
        } else if (nd.isEmpty()) {
            head = p.getBoolean("hasPlan", false) ? "Plan complete" : "Build your plan";
            sub = "Tap to open First Miles";
        } else {
            head = nd.compareTo(today) < 0 ? "Catch up today" : nd.equals(today) ? "Run today"
                    : nd.equals(tomorrow) ? "Next run tomorrow" : "Next run " + pretty(nd);
            sub = nt + (nm > 0 ? " · " + nm + " min" : "");
        }

        v.setImageViewResource(R.id.fm_flame, (done || wkN >= wkT) ? R.drawable.fm_flame_on : R.drawable.fm_flame_off);
        v.setTextViewText(R.id.fm_streak, String.valueOf(streak));
        v.setTextViewText(R.id.fm_head, head);
        v.setTextColor(R.id.fm_head, headColor);
        v.setTextViewText(R.id.fm_sub, sub);

        for (int i = 0; i < 7; i++) {
            char ch = i < days.length() ? days.charAt(i) : '.';
            int res = ch == 'x' ? R.drawable.fm_day_done
                    : ch == 'p' ? (i < dayIdx ? R.drawable.fm_day_miss : R.drawable.fm_day_plan)
                    : R.drawable.fm_day_none;
            v.setImageViewResource(DOT[i], res);
            v.setTextColor(LET[i], i == dayIdx ? WHITE : MUTED);
        }

        v.setProgressBar(R.id.fm_xp, 100, Math.max(0, Math.min(100, p.getInt("xpPct", 0))), false);
        v.setTextViewText(R.id.fm_lv, "Lv " + p.getInt("lvl", 1));

        Intent open = c.getPackageManager().getLaunchIntentForPackage(c.getPackageName());
        if (open != null) {
            open.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
            PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(R.id.fm_root, pi);
        }
        return v;
    }
}
