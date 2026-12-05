package dev.flexy.dynamicisland.island;

import android.app.Notification;
import android.app.NotificationManager;
import android.content.Context;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.service.notification.StatusBarNotification;

import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import dev.flexy.dynamicisland.xposed.XLog;

/**
 * Podgląd nowego powiadomienia na wyspie (pomysł z Droidtools, MIT): ikona aplikacji i nadawca
 * w kapsule przez 4 s, po rozwinięciu tytuł z treścią; dotknięcie otwiera powiadomienie.
 * Pomija trwałe, grupowe, multimedialne, połączenia, paski postępu, systemowe, kody (ma je OtpSource),
 * aplikację na wierzchu i wszystko podczas Nie przeszkadzać. Domyślnie wyłączone.
 */
final class NotifySource {
    private static final long SHOW_MS = 4000;
    private static final long FRESH_MS = 10_000;
    private static final int REMEMBER = 128;

    private final Context ctx;
    private final Runnable onChanged;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final Runnable expire = this::onExpire;
    private final Set<String> seen = new HashSet<>();
    private final ArrayDeque<String> seenOrder = new ArrayDeque<>();
    private boolean primed;

    private IslandItem current;
    private long until;

    NotifySource(Context ctx, Runnable onChanged) {
        this.ctx = ctx;
        this.onChanged = onChanged;
    }

    void onNotifications(List<StatusBarNotification> all) {
        // pierwsza lista to to, co już wisi: nic z niej nie wyskakuje po restarcie SystemUI
        if (!primed) {
            for (StatusBarNotification sbn : all) remember(signature(sbn));
            primed = true;
            return;
        }
        boolean on = IslandSettings.alertNotifications();
        long now = System.currentTimeMillis();
        StatusBarNotification pick = null;
        for (StatusBarNotification sbn : all) {
            String sig = signature(sbn);
            if (seen.contains(sig)) continue;
            remember(sig);
            try {
                if (!on || !eligible(sbn, now)) continue;
            } catch (Throwable t) {
                XLog.e("notification preview check failed", t);
                continue;
            }
            if (pick == null || sbn.getPostTime() > pick.getPostTime()) pick = sbn;
        }
        if (pick == null) return;
        current = build(pick);
        until = SystemClock.uptimeMillis() + SHOW_MS;
        main.removeCallbacks(expire);
        main.postDelayed(expire, SHOW_MS + 20);
        onChanged.run();
    }

    void collect(List<IslandItem> out, String foreground, boolean expanded) {
        if (current == null) return;
        long now = SystemClock.uptimeMillis();
        if (expanded && now >= until - 500) {
            // rozwinięta wyspa: karta nie znika spod palca
            until = now + 500;
            main.removeCallbacks(expire);
            main.postDelayed(expire, 520);
        }
        if (now >= until || !IslandSettings.alertNotifications()) {
            current = null;
            return;
        }
        if (current.packageName != null && current.packageName.equals(foreground)) return;
        for (IslandItem it : out) if (it.kind == IslandItem.Kind.CALL) return;
        out.add(current);
    }

    private void onExpire() {
        if (current != null) onChanged.run();
    }

    private boolean eligible(StatusBarNotification sbn, long now) {
        Notification n = sbn.getNotification();
        if ((n.flags & (Notification.FLAG_GROUP_SUMMARY | Notification.FLAG_ONGOING_EVENT
                | Notification.FLAG_FOREGROUND_SERVICE)) != 0) return false;
        if (now - sbn.getPostTime() > FRESH_MS) return false;
        String pkg = sbn.getPackageName();
        if (pkg == null || pkg.equals(ctx.getPackageName()) || "android".equals(pkg)
                || "dev.flexy.dynamicisland".equals(pkg)) return false;
        String cat = n.category;
        if (Notification.CATEGORY_CALL.equals(cat) || Notification.CATEGORY_TRANSPORT.equals(cat)
                || Notification.CATEGORY_PROGRESS.equals(cat) || Notification.CATEGORY_SERVICE.equals(cat)
                || Notification.CATEGORY_ALARM.equals(cat)) return false;
        Bundle e = n.extras;
        if (e.getInt(Notification.EXTRA_PROGRESS_MAX, 0) > 0
                || e.getBoolean(Notification.EXTRA_PROGRESS_INDETERMINATE, false)) return false;
        if (e.containsKey(Notification.EXTRA_MEDIA_SESSION)) return false;
        if (text(e, Notification.EXTRA_TITLE) == null && text(e, Notification.EXTRA_TEXT) == null) return false;
        NotificationManager nm = ctx.getSystemService(NotificationManager.class);
        if (nm != null && nm.getCurrentInterruptionFilter() > NotificationManager.INTERRUPTION_FILTER_ALL) return false;
        if (IslandSettings.alertOtp() && OtpDetector.detect(TextProgress.joined(n)) != null) return false;
        return true;
    }

    private IslandItem build(StatusBarNotification sbn) {
        Notification n = sbn.getNotification();
        String pkg = sbn.getPackageName();
        IslandItem it = new IslandItem("notif:" + sbn.getKey());
        it.packageName = pkg;
        it.kind = IslandItem.Kind.LIVE;
        it.postTime = Long.MAX_VALUE - 1;
        it.contentIntent = n.contentIntent;
        Drawable appIcon = null;
        try {
            android.content.pm.PackageManager pm = ctx.getPackageManager();
            it.appName = pm.getApplicationLabel(pm.getApplicationInfo(pkg, 0)).toString();
            appIcon = pm.getApplicationIcon(pkg);
        } catch (Throwable ignored) {
        }
        String title = text(n.extras, Notification.EXTRA_TITLE);
        String body = text(n.extras, Notification.EXTRA_TEXT);
        if (body == null) body = text(n.extras, Notification.EXTRA_BIG_TEXT);
        String from = title != null ? title : it.appName != null ? it.appName.toString() : pkg;
        if (appIcon != null) {
            it.icon = appIcon;
            it.iconIsImage = true;
            it.cardIcon = appIcon;
        }
        it.accent = 0xFFFFFFFF;
        it.title = from;
        it.subtitle = body;
        it.trailing = IslandItem.Trailing.TEXT;
        it.trailingText = from;
        XLog.i("notification preview from " + pkg);
        return it;
    }

    private static String text(Bundle e, String key) {
        CharSequence cs = e.getCharSequence(key);
        if (cs == null) return null;
        String s = cs.toString().replaceAll("\\s+", " ").trim();
        return s.isEmpty() ? null : s;
    }

    /** Ten sam klucz z nową treścią (kolejna wiadomość w rozmowie) liczy się jako nowe powiadomienie. */
    private static String signature(StatusBarNotification sbn) {
        Bundle e = sbn.getNotification().extras;
        return sbn.getKey() + "|" + java.util.Objects.hash(text(e, Notification.EXTRA_TITLE), text(e, Notification.EXTRA_TEXT));
    }

    private void remember(String sig) {
        if (!seen.add(sig)) return;
        seenOrder.addLast(sig);
        while (seenOrder.size() > REMEMBER) seen.remove(seenOrder.pollFirst());
    }
}
