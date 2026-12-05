package dev.flexy.dynamicisland.island;

import android.app.ActivityManager;
import android.app.AlarmManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.TrafficStats;
import android.os.Handler;
import android.os.PowerManager;
import android.os.SystemClock;

import java.util.List;
import java.util.Locale;

import dev.flexy.dynamicisland.xposed.XLog;

/**
 * Wskaźniki pokazywane tylko wtedy, gdy wyspa jest pusta (pomysł z Droidtools, MIT):
 * prędkość sieci, zajęty RAM, najbliższy budzik, temperatura baterii. Wszystkie domyślnie wyłączone.
 */
final class IdleWidgets {
    private static final long FAST_MS = 2000;
    private static final long SLOW_MS = 30000;
    private static final long STALE_MS = 10000;
    private static final long ALARM_WINDOW_MS = 12 * 3600_000L;
    private static final int NET_COLOR = 0xFF30D158;
    private static final int RAM_COLOR = 0xFF64D2FF;
    private static final int ALARM_COLOR = 0xFFFF9F0A;
    private static final int TEMP_COLOR = 0xFFFFD60A;
    private static final int TEMP_HOT = 0xFFFF453A;

    private final Context ctx;
    private final Handler main;
    private final Runnable onChanged;
    private final GlyphDrawable netIcon = new GlyphDrawable(GlyphDrawable.SPEED, false);
    private final GlyphDrawable ramIcon = new GlyphDrawable(GlyphDrawable.CHIP, false);
    private final GlyphDrawable alarmIcon = new GlyphDrawable(GlyphDrawable.ALARM, false);
    private final GlyphDrawable tempIcon = new GlyphDrawable(GlyphDrawable.THERMO, false);
    private final Runnable tick = this::onTick;
    private boolean scheduled;
    private long lastBytes = -1;
    private long lastBytesAt;
    private long bytesPerSec;

    IdleWidgets(Context ctx, Handler main, Runnable onChanged) {
        this.ctx = ctx;
        this.main = main;
        this.onChanged = onChanged;
    }

    void start() {
        try {
            ctx.registerReceiver(new BroadcastReceiver() {
                @Override
                public void onReceive(Context c, Intent i) {
                    if (enabled()) onChanged.run();
                }
            }, new IntentFilter(Intent.ACTION_SCREEN_ON), Context.RECEIVER_EXPORTED);
        } catch (Throwable t) {
            XLog.e("idle widgets receiver failed", t);
        }
    }

    private static boolean enabled() {
        return IslandSettings.widgetNet() || IslandSettings.widgetRam() || IslandSettings.widgetAlarm()
                || IslandSettings.widgetTemp();
    }

    private void onTick() {
        scheduled = false;
        onChanged.run();
    }

    /** Wołane tylko przy pustej wyspie; samo planuje następne odświeżenie, dopóki ekran jest włączony. */
    void collect(List<IslandItem> out) {
        boolean net = IslandSettings.widgetNet();
        boolean ram = IslandSettings.widgetRam();
        boolean alarm = IslandSettings.widgetAlarm();
        boolean temp = IslandSettings.widgetTemp();
        if (!net && !ram && !alarm && !temp) return;
        try {
            if (net) addNet(out);
            if (ram) addRam(out);
            if (alarm) addAlarm(out);
            if (temp) addTemp(out);
        } catch (Throwable t) {
            XLog.e("idle widgets failed", t);
        }
        PowerManager pm = ctx.getSystemService(PowerManager.class);
        if (!scheduled && (pm == null || pm.isInteractive())) {
            scheduled = true;
            main.postDelayed(tick, net || ram ? FAST_MS : SLOW_MS);
        }
    }

    private IslandItem base(String key, GlyphDrawable icon, int color, String title, String text, long order) {
        IslandItem it = new IslandItem(key);
        it.kind = IslandItem.Kind.LIVE;
        it.packageName = ctx.getPackageName();
        it.icon = icon;
        it.iconColor = true;
        it.iconTint = color;
        it.accent = color;
        it.title = title;
        it.trailing = IslandItem.Trailing.TEXT;
        it.trailingText = text;
        it.trailingColor = color;
        it.noExpand = true;
        it.postTime = order;
        return it;
    }

    private void addNet(List<IslandItem> out) {
        long bytes = TrafficStats.getTotalRxBytes();
        if (bytes == TrafficStats.UNSUPPORTED) return;
        long now = SystemClock.elapsedRealtime();
        long dt = now - lastBytesAt;
        if (lastBytes < 0 || dt > STALE_MS || bytes < lastBytes) {
            lastBytes = bytes;
            lastBytesAt = now;
            bytesPerSec = 0;
        } else if (dt >= 900) {
            bytesPerSec = (bytes - lastBytes) * 1000 / dt;
            lastBytes = bytes;
            lastBytesAt = now;
        }
        out.add(base("widget:net", netIcon, NET_COLOR, "Network", speedText(bytesPerSec), 3));
    }

    private static String speedText(long bps) {
        if (bps >= 1024 * 1024) return String.format(Locale.US, "%.1f MB/s", bps / (1024f * 1024f));
        return (bps / 1024) + " KB/s";
    }

    private void addRam(List<IslandItem> out) {
        ActivityManager am = ctx.getSystemService(ActivityManager.class);
        if (am == null) return;
        ActivityManager.MemoryInfo mi = new ActivityManager.MemoryInfo();
        am.getMemoryInfo(mi);
        if (mi.totalMem <= 0) return;
        int used = Math.round((mi.totalMem - mi.availMem) * 100f / mi.totalMem);
        out.add(base("widget:ram", ramIcon, RAM_COLOR, "RAM", used + "%", 2));
    }

    /** Temperatura baterii z ostatniego ACTION_BATTERY_CHANGED (dziesiąte części °C); od 40 °C na czerwono. */
    private void addTemp(List<IslandItem> out) {
        Intent i = ctx.registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int raw = i == null ? Integer.MIN_VALUE : i.getIntExtra(android.os.BatteryManager.EXTRA_TEMPERATURE, Integer.MIN_VALUE);
        if (raw == Integer.MIN_VALUE) return;
        float celsius = raw / 10f;
        int color = celsius >= 40f ? TEMP_HOT : TEMP_COLOR;
        out.add(base("widget:temp", tempIcon, color, "Battery", String.format(Locale.US, "%.1f\u00b0C", celsius), 0));
    }

    private void addAlarm(List<IslandItem> out) {
        AlarmManager am = ctx.getSystemService(AlarmManager.class);
        AlarmManager.AlarmClockInfo info = am == null ? null : am.getNextAlarmClock();
        if (info == null) return;
        long left = info.getTriggerTime() - System.currentTimeMillis();
        if (left <= 0 || left > ALARM_WINDOW_MS) return;
        long minutes = Math.max(1, left / 60000);
        String text = minutes >= 60 ? "in " + (minutes / 60) + "h " + (minutes % 60) + "m" : "in " + minutes + "m";
        out.add(base("widget:alarm", alarmIcon, ALARM_COLOR, "Alarm", text, 1));
    }
}
