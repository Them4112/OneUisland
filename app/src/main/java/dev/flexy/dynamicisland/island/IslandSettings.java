package dev.flexy.dynamicisland.island;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

import dev.flexy.dynamicisland.Settings;
import dev.flexy.dynamicisland.xposed.XLog;

final class IslandSettings {
    private static volatile Bundle values = new Bundle();

    private IslandSettings() {
    }

    static int maxChars() {
        int v = values.getInt(Settings.MAX_CHARS, Settings.DEF_MAX_CHARS);
        return Math.max(Settings.MIN_MAX_CHARS, Math.min(Settings.NO_MAX_CHARS, v));
    }

    static boolean previewLength() {
        return values.getBoolean(Settings.PREVIEW_LENGTH, false);
    }

    static boolean alertBattery() {
        return values.getBoolean(Settings.ALERT_BATTERY, Settings.DEF_ALERT_BATTERY);
    }

    static boolean alertHotspot() {
        return values.getBoolean(Settings.ALERT_HOTSPOT, Settings.DEF_ALERT_HOTSPOT);
    }

    static boolean alertDownload() {
        return values.getBoolean(Settings.ALERT_DOWNLOAD, Settings.DEF_ALERT_DOWNLOAD);
    }

    private static String orderCache;
    private static java.util.List<String> orderList = java.util.Collections.emptyList();

    static int priorityOf(IslandItem.Kind kind) {
        String s = values.getString(Settings.PRIORITY_ORDER, Settings.DEF_PRIORITY_ORDER);
        if (!s.equals(orderCache)) {
            orderList = java.util.Arrays.asList(s.split(","));
            orderCache = s;
        }
        int i = orderList.indexOf(kind.name());
        return i < 0 ? kind.priority : 100 - i * 10;
    }

    static boolean alertRide() {
        return values.getBoolean(Settings.ALERT_RIDE, Settings.DEF_ALERT_RIDE);
    }

    static boolean lyrics() {
        return values.getBoolean(Settings.LYRICS, Settings.DEF_LYRICS);
    }

    static boolean chargeWatts() {
        return values.getBoolean(Settings.CHARGE_WATTS, Settings.DEF_CHARGE_WATTS);
    }

    static boolean nowBarMirror() {
        return values.getBoolean(Settings.NOW_BAR_MIRROR, Settings.DEF_NOW_BAR_MIRROR);
    }

    static boolean lockScreenItems() {
        return values.getBoolean(Settings.LOCK_SCREEN_ITEMS, Settings.DEF_LOCK_SCREEN_ITEMS);
    }

    static boolean brackets() {
        return values.getBoolean(Settings.BRACKETS, Settings.DEF_BRACKETS);
    }

    static boolean outlineTint() {
        return values.getBoolean(Settings.OUTLINE_TINT, Settings.DEF_OUTLINE_TINT);
    }

    static boolean wavySeek() {
        return values.getBoolean(Settings.WAVY_SEEK, Settings.DEF_WAVY_SEEK);
    }

    static boolean alertAirplane() {
        return values.getBoolean(Settings.ALERT_AIRPLANE, Settings.DEF_ALERT_AIRPLANE);
    }

    static boolean alertClipboard() {
        return values.getBoolean(Settings.ALERT_CLIPBOARD, Settings.DEF_ALERT_CLIPBOARD);
    }

    static boolean widgetNet() {
        return values.getBoolean(Settings.WIDGET_NET, Settings.DEF_WIDGET_NET);
    }

    static boolean widgetRam() {
        return values.getBoolean(Settings.WIDGET_RAM, Settings.DEF_WIDGET_RAM);
    }

    static boolean widgetAlarm() {
        return values.getBoolean(Settings.WIDGET_ALARM, Settings.DEF_WIDGET_ALARM);
    }

    static boolean visualizerReal() {
        return values.getBoolean(Settings.VISUALIZER_REAL, Settings.DEF_VISUALIZER_REAL);
    }

    static boolean bracketCurve() {
        return values.getBoolean(Settings.BRACKET_CURVE, Settings.DEF_BRACKET_CURVE);
    }

    static boolean bracketShoot() {
        return values.getBoolean(Settings.BRACKET_SHOOT, Settings.DEF_BRACKET_SHOOT);
    }

    static boolean haptics() {
        return values.getBoolean(Settings.HAPTICS, Settings.DEF_HAPTICS);
    }

    static boolean spinArt() {
        return values.getBoolean(Settings.SPIN_ART, Settings.DEF_SPIN_ART);
    }

    static boolean hidePausedMedia() {
        return values.getBoolean(Settings.HIDE_PAUSED_MEDIA, Settings.DEF_HIDE_PAUSED_MEDIA);
    }

    static boolean persistentCharging() {
        return values.getBoolean(Settings.PERSISTENT_CHARGING, Settings.DEF_PERSISTENT_CHARGING);
    }

    static boolean hideInLandscape() {
        return values.getBoolean(Settings.HIDE_LANDSCAPE, Settings.DEF_HIDE_LANDSCAPE);
    }

    static boolean widgetTemp() {
        return values.getBoolean(Settings.WIDGET_TEMP, Settings.DEF_WIDGET_TEMP);
    }

    static boolean alertPowerSaving() {
        return values.getBoolean(Settings.ALERT_POWER_SAVING, Settings.DEF_ALERT_POWER_SAVING);
    }

    static boolean alertNotifications() {
        return values.getBoolean(Settings.ALERT_NOTIFICATIONS, Settings.DEF_ALERT_NOTIFICATIONS);
    }

    static String restartToken() {
        String s = values.getString(Settings.RESTART_TOKEN);
        return s == null ? "" : s;
    }

    static boolean outline() {
        return values.getBoolean(Settings.OUTLINE, Settings.DEF_OUTLINE);
    }

    static boolean alertUnlock() {
        return values.getBoolean(Settings.ALERT_UNLOCK, Settings.DEF_ALERT_UNLOCK);
    }

    static boolean alertNfcPay() {
        return values.getBoolean(Settings.ALERT_NFC_PAY, Settings.DEF_ALERT_NFC_PAY);
    }

    static boolean alertOtp() {
        return values.getBoolean(Settings.ALERT_OTP, Settings.DEF_ALERT_OTP);
    }

    static boolean alertPrivacy() {
        return values.getBoolean(Settings.ALERT_PRIVACY, Settings.DEF_ALERT_PRIVACY);
    }

    static boolean privacyLocation() {
        return values.getBoolean(Settings.PRIVACY_LOCATION, Settings.DEF_PRIVACY_LOCATION);
    }

    static boolean alertPods() {
        return values.getBoolean(Settings.ALERT_PODS, Settings.DEF_ALERT_PODS);
    }

    static boolean podsEveryUnlock() {
        return values.getBoolean(Settings.PODS_EVERY_UNLOCK, Settings.DEF_PODS_EVERY_UNLOCK);
    }

    static boolean alertDnd() {
        return values.getBoolean(Settings.ALERT_DND, Settings.DEF_ALERT_DND);
    }

    static boolean alertRinger() {
        return values.getBoolean(Settings.ALERT_RINGER, Settings.DEF_ALERT_RINGER);
    }

    static int position(boolean large) {
        int v = values.getInt(large ? Settings.POSITION : Settings.POSITION_PHONE, Settings.DEF_POSITION);
        int max = large ? Settings.POS_CAMERA : Settings.POS_LEFT;
        return v >= Settings.POS_CENTER && v <= max ? v : Settings.DEF_POSITION;
    }

    static boolean glassPill(boolean large) {
        return values.getBoolean(large ? Settings.GLASS_PILL : Settings.GLASS_PILL_PHONE, Settings.DEF_GLASS_PILL);
    }

    static boolean detailedBubble() {
        return values.getBoolean(Settings.DETAILED_BUBBLE, Settings.DEF_DETAILED_BUBBLE);
    }

    static boolean frostedCards() {
        return values.getBoolean(Settings.FROSTED_CARDS, Settings.DEF_FROSTED_CARDS);
    }

    static boolean spotifyRecents() {
        return values.getBoolean(Settings.SPOTIFY_RECENTS, Settings.DEF_SPOTIFY_RECENTS);
    }

    static void watch(Context ctx, Runnable onChanged) {
        try {
            HandlerThread thread = new HandlerThread("IslandSettings");
            thread.start();
            Handler bg = new Handler(thread.getLooper());
            Handler main = new Handler(Looper.getMainLooper());
            ContentResolver resolver = ctx.getContentResolver();
            Runnable fetch = () -> {
                try {
                    Bundle b = resolver.call(Settings.URI, Settings.METHOD_GET, null, null);
                    values = b != null ? b : new Bundle();
                    main.post(onChanged);
                } catch (Throwable t) {
                    XLog.e("island settings unavailable", t);
                }
            };
            resolver.registerContentObserver(Settings.URI, false, new android.database.ContentObserver(bg) {
                @Override
                public void onChange(boolean selfChange) {
                    fetch.run();
                }
            });
            bg.post(fetch);
        } catch (Throwable t) {
            XLog.e("island settings watch", t);
        }
    }
}
