package dev.flexy.dynamicisland.island;

import android.graphics.Canvas;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.os.SystemClock;

final class GlyphDrawable extends Drawable {
    static final int UNLOCK = 0;
    static final int HOTSPOT = 1;
    static final int WIFI = 2;
    static final int BLUETOOTH = 3;
    static final int CAMERA = 4;
    static final int MIC = 5;
    static final int LOCATION = 6;
    static final int KEY = 7;
    static final int PLANE = 8;
    static final int CHIP = 9;
    static final int SPEED = 10;
    static final int ALARM = 11;
    static final int CLIPBOARD = 12;
    static final int THERMO = 13;

    private final int type;
    private boolean pulse;
    private long born = SystemClock.uptimeMillis();
    private boolean frozen;
    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();
    private final RectF r = new RectF();
    private int tint = 0xFFFFFFFF;
    private int alpha = 255;

    GlyphDrawable(int type, boolean pulse) {
        this.type = type;
        this.pulse = pulse;
        p.setStrokeCap(Paint.Cap.ROUND);
        p.setStrokeJoin(Paint.Join.ROUND);
    }

    GlyphDrawable frozen() {
        frozen = true;
        return this;
    }

    void play() {
        frozen = false;
        born = SystemClock.uptimeMillis();
    }

    void setPulse(boolean v) {
        pulse = v;
    }

    @Override
    public void draw(Canvas c) {
        p.setColor(tint);
        p.setAlpha(alpha);
        if (type == UNLOCK) drawUnlock(c);
        else if (type == WIFI) drawWifi(c);
        else if (type == BLUETOOTH) drawBluetooth(c);
        else if (type == CAMERA) drawCamera(c);
        else if (type == MIC) drawMic(c);
        else if (type == LOCATION) drawLocation(c);
        else if (type == KEY) drawKey(c);
        else if (type == PLANE) drawPlane(c);
        else if (type == CHIP) drawChip(c);
        else if (type == SPEED) drawSpeed(c);
        else if (type == ALARM) drawAlarm(c);
        else if (type == CLIPBOARD) drawClipboard(c);
        else if (type == THERMO) drawThermo(c);
        else drawHotspot(c);
    }

    private static float ease(float t) {
        t = Math.max(0f, Math.min(1f, t));
        return 1f - (1f - t) * (1f - t) * (1f - t);
    }

    private void drawUnlock(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        long el = frozen ? 0 : SystemClock.uptimeMillis() - born;
        float x = el / 1300f;
        float cf = ease((el - 250) / 450f);
        int mixed = 0xFF000000
                | (Math.round(255 + (((tint >> 16) & 255) - 255) * cf) << 16)
                | (Math.round(255 + (((tint >> 8) & 255) - 255) * cf) << 8)
                | Math.round(255 + ((tint & 255) - 255) * cf);
        p.setColor(mixed);
        p.setAlpha(alpha);
        float lift = ease(x / 0.4f);
        float sw = Math.max(0f, Math.min(1f, (x - 0.3f) / 0.7f));
        float turn = sw * sw * (3f - 2f * sw);
        float sx = (float) Math.cos(Math.PI * turn);
        float bw = w * 0.56f, bh = w * 0.40f;
        float bodyTop = cy - bh * 0.15f;
        p.setStyle(Paint.Style.FILL);
        r.set(cx - bw / 2f, bodyTop, cx + bw / 2f, bodyTop + bh);
        c.drawRoundRect(r, w * 0.08f, w * 0.08f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.085f);
        float sr = bw * 0.30f;
        float lx = cx - sr;
        int save = c.save();
        c.translate(0, -lift * w * 0.045f);
        c.scale(sx, 1f, lx, 0f);
        path.rewind();
        path.moveTo(lx, bodyTop);
        path.lineTo(lx, bodyTop - sr);
        r.set(cx - sr, bodyTop - sr * 2f, cx + sr, bodyTop);
        path.arcTo(r, 180, 180);
        path.lineTo(cx + sr, bodyTop - sr * 0.55f * lift);
        c.drawPath(path, p);
        c.restoreToCount(save);
    }

    private void drawWifi(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float by = getBounds().exactCenterY() + w * 0.28f;
        float t = ease((SystemClock.uptimeMillis() - born) / 700f);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, by, w * 0.07f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        for (int k = 1; k <= 3; k++) {
            float rad = w * 0.19f * k;
            float lit = Math.max(0f, Math.min(1f, t * 3.2f - (k - 1)));
            p.setAlpha(Math.round(alpha * lit));
            r.set(cx - rad, by - rad, cx + rad, by + rad);
            c.drawArc(r, 225, 90, false, p);
        }
    }

    private void drawBluetooth(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        float t = ease((SystemClock.uptimeMillis() - born) / 500f);
        float u = w * 0.27f * (0.6f + 0.4f * t);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        p.setAlpha(Math.round(alpha * (0.4f + 0.6f * t)));
        path.rewind();
        path.moveTo(cx - u, cy - u * 0.9f);
        path.lineTo(cx + u, cy + u * 0.9f);
        path.lineTo(cx, cy + u * 1.8f);
        path.lineTo(cx, cy - u * 1.8f);
        path.lineTo(cx + u, cy - u * 0.9f);
        path.lineTo(cx - u, cy + u * 0.9f);
        c.drawPath(path, p);
    }

    private void drawHotspot(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        float ph = pulse ? (SystemClock.uptimeMillis() % 1300) / 1300f : -1f;
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy, w * 0.075f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        for (int k = 1; k <= 2; k++) {
            float rad = w * 0.20f * k;
            float lit = 1f;
            if (ph >= 0f) {
                float d = Math.abs(ph * 3f - k);
                d = Math.min(d, 3f - d);
                lit = 0.3f + 0.7f * Math.max(0f, 1f - d / 1.1f);
            }
            p.setAlpha(Math.round(alpha * lit));
            r.set(cx - rad, cy - rad, cx + rad, cy + rad);
            c.drawArc(r, -45, 90, false, p);
            c.drawArc(r, 135, 90, false, p);
        }
    }

    /** Puls 0..1 (sinus) dla trybu pulse, inaczej 1. */
    private float breath() {
        if (!pulse) return 1f;
        float ph = (SystemClock.uptimeMillis() % 1600) / 1600f;
        return 0.65f + 0.35f * (float) (0.5 + 0.5 * Math.sin(ph * Math.PI * 2));
    }

    private void drawCamera(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setAlpha(Math.round(alpha * breath()));
        p.setStyle(Paint.Style.FILL);
        r.set(cx - w * 0.42f, cy - w * 0.26f, cx + w * 0.42f, cy + w * 0.30f);
        c.drawRoundRect(r, w * 0.10f, w * 0.10f, p);
        r.set(cx - w * 0.16f, cy - w * 0.38f, cx + w * 0.16f, cy - w * 0.20f);
        c.drawRoundRect(r, w * 0.05f, w * 0.05f, p);
        p.setColor(0xFF000000);
        p.setAlpha(Math.round(alpha * 0.85f));
        c.drawCircle(cx, cy + w * 0.03f, w * 0.17f, p);
        p.setColor(tint);
        p.setAlpha(Math.round(alpha * breath()));
        c.drawCircle(cx, cy + w * 0.03f, w * 0.09f, p);
    }

    private void drawMic(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setAlpha(Math.round(alpha * breath()));
        p.setStyle(Paint.Style.FILL);
        r.set(cx - w * 0.16f, cy - w * 0.46f, cx + w * 0.16f, cy + w * 0.12f);
        c.drawRoundRect(r, w * 0.16f, w * 0.16f, p);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.085f);
        r.set(cx - w * 0.30f, cy - w * 0.24f, cx + w * 0.30f, cy + w * 0.27f);
        c.drawArc(r, 0f, 180f, false, p);
        c.drawLine(cx, cy + w * 0.27f, cx, cy + w * 0.42f, p);
        c.drawLine(cx - w * 0.15f, cy + w * 0.44f, cx + w * 0.15f, cy + w * 0.44f, p);
    }

    private void drawLocation(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setAlpha(Math.round(alpha * breath()));
        p.setStyle(Paint.Style.FILL);
        float rad = w * 0.30f;
        float top = cy - w * 0.42f;
        path.rewind();
        r.set(cx - rad, top, cx + rad, top + rad * 2f);
        path.arcTo(r, 150f, 240f);
        path.lineTo(cx, cy + w * 0.46f);
        path.close();
        c.drawPath(path, p);
        p.setColor(0xFF000000);
        p.setAlpha(Math.round(alpha * 0.85f));
        c.drawCircle(cx, top + rad, rad * 0.42f, p);
        p.setColor(tint);
    }

    private void drawKey(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.09f);
        float hr = w * 0.17f;
        float hx = cx - w * 0.22f;
        c.drawCircle(hx, cy, hr, p);
        float sx = hx + hr;
        float ex = cx + w * 0.44f;
        c.drawLine(sx, cy, ex, cy, p);
        c.drawLine(ex, cy, ex, cy + w * 0.18f, p);
        c.drawLine(ex - w * 0.16f, cy, ex - w * 0.16f, cy + w * 0.13f, p);
    }

    private void drawPlane(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        c.save();
        c.rotate(45f, cx, cy);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.11f);
        c.drawLine(cx, cy - w * 0.36f, cx, cy + w * 0.30f, p);
        p.setStrokeWidth(w * 0.09f);
        path.rewind();
        path.moveTo(cx - w * 0.38f, cy + w * 0.08f);
        path.lineTo(cx, cy - w * 0.12f);
        path.lineTo(cx + w * 0.38f, cy + w * 0.08f);
        path.moveTo(cx - w * 0.16f, cy + w * 0.36f);
        path.lineTo(cx, cy + w * 0.26f);
        path.lineTo(cx + w * 0.16f, cy + w * 0.36f);
        c.drawPath(path, p);
        c.restore();
    }

    private void drawChip(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        float half = w * 0.25f;
        r.set(cx - half, cy - half, cx + half, cy + half);
        c.drawRoundRect(r, w * 0.07f, w * 0.07f, p);
        float pin = w * 0.11f;
        for (int i = -1; i <= 1; i += 2) {
            float o = i * w * 0.11f;
            c.drawLine(cx + o, cy - half - pin, cx + o, cy - half, p);
            c.drawLine(cx + o, cy + half, cx + o, cy + half + pin, p);
            c.drawLine(cx - half - pin, cy + o, cx - half, cy + o, p);
            c.drawLine(cx + half, cy + o, cx + half + pin, cy + o, p);
        }
        p.setStyle(Paint.Style.FILL);
        float in = w * 0.09f;
        r.set(cx - in, cy - in, cx + in, cy + in);
        c.drawRoundRect(r, w * 0.03f, w * 0.03f, p);
    }

    private void drawSpeed(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.09f);
        float half = w * 0.30f;
        float head = w * 0.13f;
        float dx = w * 0.17f;
        path.rewind();
        // strzałka w dół (pobieranie) po lewej, w górę (wysyłanie) po prawej
        path.moveTo(cx - dx, cy - half);
        path.lineTo(cx - dx, cy + half);
        path.moveTo(cx - dx - head, cy + half - head);
        path.lineTo(cx - dx, cy + half);
        path.lineTo(cx - dx + head, cy + half - head);
        path.moveTo(cx + dx, cy + half);
        path.lineTo(cx + dx, cy - half);
        path.moveTo(cx + dx - head, cy - half + head);
        path.lineTo(cx + dx, cy - half);
        path.lineTo(cx + dx + head, cy - half + head);
        c.drawPath(path, p);
    }

    private void drawAlarm(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY() + w * 0.04f;
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        float rad = w * 0.28f;
        c.drawCircle(cx, cy, rad, p);
        c.drawLine(cx, cy - rad * 0.55f, cx, cy, p);
        c.drawLine(cx, cy, cx + rad * 0.42f, cy + rad * 0.25f, p);
        c.drawLine(cx - w * 0.36f, cy - w * 0.25f, cx - w * 0.22f, cy - w * 0.37f, p);
        c.drawLine(cx + w * 0.36f, cy - w * 0.25f, cx + w * 0.22f, cy - w * 0.37f, p);
    }

    private void drawThermo(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        r.set(cx - w * 0.09f, cy - w * 0.36f, cx + w * 0.09f, cy + w * 0.14f);
        c.drawRoundRect(r, w * 0.09f, w * 0.09f, p);
        c.drawLine(cx, cy - w * 0.10f, cx, cy + w * 0.18f, p);
        p.setStyle(Paint.Style.FILL);
        c.drawCircle(cx, cy + w * 0.22f, w * 0.15f, p);
    }

    private void drawClipboard(Canvas c) {
        float w = getBounds().width();
        float cx = getBounds().exactCenterX();
        float cy = getBounds().exactCenterY();
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(w * 0.08f);
        r.set(cx - w * 0.24f, cy - w * 0.28f, cx + w * 0.24f, cy + w * 0.36f);
        c.drawRoundRect(r, w * 0.08f, w * 0.08f, p);
        c.drawLine(cx - w * 0.10f, cy + w * 0.02f, cx + w * 0.10f, cy + w * 0.02f, p);
        c.drawLine(cx - w * 0.10f, cy + w * 0.18f, cx + w * 0.10f, cy + w * 0.18f, p);
        p.setStrokeWidth(w * 0.13f);
        c.drawLine(cx - w * 0.09f, cy - w * 0.30f, cx + w * 0.09f, cy - w * 0.30f, p);
    }

    @Override
    public void setTint(int color) {
        tint = color;
    }

    @Override
    public void setAlpha(int a) {
        alpha = a;
    }

    @Override
    public void setColorFilter(ColorFilter f) {
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}
