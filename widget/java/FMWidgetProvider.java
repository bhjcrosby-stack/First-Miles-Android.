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

/** Home-screen widget: streak, next run, this week's sessions and rank progress. */
public class FMWidgetProvider extends AppWidgetProvider {
    static final String PREFS = "fm_widget";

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
        cal.add(Calendar.DATE, 1);
        String tomorrow = day(cal);
        Calendar mo = Calendar.getInstance();
        mo.add(Calendar.DATE, -((mo.get(Calendar.DAY_OF_WEEK) + 5) % 7));
        String week = day(mo);

        boolean set = p.getBoolean("set", false);
        int streak = p.getInt("streak", 0);
        int wkT = Math.max(1, p.getInt("wkT", 3));
        int wkN = week.equals(p.getString("week", "")) ? p.getInt("wkN", 0) : 0;
        String last = p.getString("last", "");
        String nd = p.getString("nextDate", "");
        String nt = p.getString("nextTitle", "");
        int nm = p.getInt("nextMin", 0);
        boolean done = today.equals(last);

        String head, sub, mascot;
        if (!set) {
            head = "Let's go running";
            sub = "Open First Miles to build your plan";
            mascot = "🏃";
        } else if (done) {
            head = "Done today ✓";
            sub = nd.isEmpty() ? "Nice work. Rest up." : "Next: " + nt + " · " + (nd.equals(tomorrow) ? "tomorrow" : pretty(nd));
            mascot = "🏅";
        } else if (nd.isEmpty()) {
            head = p.getBoolean("hasPlan", false) ? "Plan complete" : "Build your plan";
            sub = "Tap to open First Miles";
            mascot = "🏃";
        } else {
            head = nd.compareTo(today) < 0 ? "Catch up today" : nd.equals(today) ? "Run today"
                    : nd.equals(tomorrow) ? "Next run tomorrow" : "Next run " + pretty(nd);
            sub = nt + (nm > 0 ? " · " + nm + " min" : "");
            mascot = nd.compareTo(today) <= 0 ? "👟" : "🏃";
        }

        StringBuilder dots = new StringBuilder();
        for (int i = 0; i < wkT; i++) dots.append(i < wkN ? "●" : "○");
        String top = "🔥 " + streak + (streak == 1 ? "-week streak" : "-week streak") + "   " + dots + " " + wkN + "/" + wkT;

        v.setTextViewText(R.id.fm_top, top);
        v.setTextViewText(R.id.fm_head, head);
        v.setTextViewText(R.id.fm_sub, sub);
        v.setTextViewText(R.id.fm_mascot, mascot);
        String rank = p.getString("rank", "");
        String toNext = p.getString("toNext", "");
        v.setTextViewText(R.id.fm_rank, rank.isEmpty() ? "" : rank + " · " + p.getInt("xp", 0) + " XP" + (toNext.isEmpty() ? "" : " · " + toNext));
        v.setProgressBar(R.id.fm_xp, 100, Math.max(0, Math.min(100, p.getInt("xpPct", 0))), false);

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
