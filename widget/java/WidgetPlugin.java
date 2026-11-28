package com.firstmiles.app;

import android.content.Context;
import android.content.SharedPreferences;

import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;

/** Receives the latest stats from the app and refreshes the home-screen widget. */
@CapacitorPlugin(name = "FMWidget")
public class WidgetPlugin extends Plugin {
    @PluginMethod
    public void update(PluginCall call) {
        SharedPreferences.Editor e = getContext()
                .getSharedPreferences(FMWidgetProvider.PREFS, Context.MODE_PRIVATE).edit();
        e.putInt("streak", call.getInt("streak", 0));
        e.putString("week", call.getString("week", ""));
        e.putInt("wkN", call.getInt("wkN", 0));
        e.putInt("wkT", call.getInt("wkT", 3));
        e.putString("last", call.getString("last", ""));
        e.putString("nextDate", call.getString("nextDate", ""));
        e.putString("nextTitle", call.getString("nextTitle", ""));
        e.putInt("nextMin", call.getInt("nextMin", 0));
        e.putBoolean("hasPlan", Boolean.TRUE.equals(call.getBoolean("hasPlan", false)));
        e.putString("rank", call.getString("rank", ""));
        e.putInt("xp", call.getInt("xp", 0));
        e.putInt("xpPct", call.getInt("xpPct", 0));
        e.putString("toNext", call.getString("toNext", ""));
        e.putString("days", call.getString("days", "......."));
        e.putInt("lvl", call.getInt("lvl", 1));
        e.putBoolean("set", true);
        e.apply();
        FMWidgetProvider.refresh(getContext());
        call.resolve();
    }
}
