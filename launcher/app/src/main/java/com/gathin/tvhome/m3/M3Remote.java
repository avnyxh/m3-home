package com.gathin.tvhome.m3;

import android.animation.ArgbEvaluator;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;

/**
 * A small remote lying across the corner of Launcher settings' Remote buttons pages. It is any remote, not this TV's:
 * its six app keys stand for the buttons the person set up, in their order. The one being looked at lights up, and the
 * keys pulse in turn while the page waits for a press.
 */
final class M3Remote extends View {
    static final int W = 300, H = 112;                // units
    private static final int KEYS = 6;

    private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path cookie = new Path();
    private final ArgbEvaluator mix = new ArgbEvaluator();
    private int set, lit = -1, was = -1;              // keys in use; the lit one, and the one going out
    private float glow = 1, wave = -1;                // how far lit has lit up; where the pulse is, -1 when still
    private ValueAnimator lighting, waiting;

    M3Remote(Context c) {
        super(c);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        for (int i = 0; i <= 72; i++) {               // an eight-sided cookie, radius 1
            double a = Math.PI * 2 * i / 72, r = .93 + .07 * Math.cos(8 * a);
            float x = (float) (r * Math.cos(a)), y = (float) (r * Math.sin(a));
            if (i == 0) cookie.moveTo(x, y); else cookie.lineTo(x, y);
        }
        cookie.close();
    }

    /** How many buttons are set up. */
    void setCount(int count) {
        set = Math.min(KEYS, count);
        invalidate();
    }

    /** Lights the key of the button at index in the list; -1 lights none. */
    void light(int index) {
        int to = index < 0 ? -1 : index % KEYS;
        if (to == lit) return;
        was = lit;
        lit = to;
        if (lighting != null) lighting.cancel();
        lighting = ValueAnimator.ofFloat(0, 1);
        lighting.setDuration(320);
        lighting.setInterpolator(new OvershootInterpolator(2f));
        lighting.addUpdateListener(a -> { glow = (float) a.getAnimatedValue(); invalidate(); });
        lighting.start();
    }

    void setWaiting(boolean on) {
        if (on == (waiting != null)) return;
        if (!on) {
            waiting.cancel();
            waiting = null;
            wave = -1;
            invalidate();
            return;
        }
        waiting = ValueAnimator.ofFloat(0, KEYS);
        waiting.setDuration(1800);
        waiting.setRepeatCount(ValueAnimator.INFINITE);
        waiting.setInterpolator(new LinearInterpolator());
        waiting.addUpdateListener(a -> { wave = (float) a.getAnimatedValue(); invalidate(); });
        waiting.start();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        setWaiting(false);
        if (lighting != null) lighting.end();
    }

    /** How strongly key i is lit, 0 to 1 and a little over on the way. */
    private float strength(int i) {
        if (wave >= 0) {
            float far = Math.abs(i - wave);
            return Math.max(0, 1 - Math.min(far, KEYS - far));     // the pulse goes round from the last key to the first
        }
        return i == lit ? glow : i == was ? 1 - glow : 0;
    }

    private int blend(int from, int to, float t) { return (int) mix.evaluate(Math.max(0, Math.min(1, t)), from, to); }

    @Override
    protected void onDraw(Canvas c) {
        c.scale(getWidth() / (float) W, getHeight() / (float) H);
        c.rotate(-3, W / 2f, H / 2f);
        p.setStyle(Paint.Style.FILL);
        p.setColor(M3Style.surfaceContainer);
        c.drawRoundRect(6, 20, 294, 92, 36, 36, p);

        // The ring of arrows, with OK in the middle.
        p.setColor(M3Style.surfaceHighest);
        c.drawCircle(43, 56, 28, p);
        p.setColor(M3Style.onSurfaceVar);
        for (int i = 0; i < 4; i++) c.drawCircle(43 + (i == 0 ? 21 : i == 1 ? -21 : 0), 56 + (i == 2 ? 21 : i == 3 ? -21 : 0), 1.6f, p);
        p.setColor(M3Style.primary);
        c.save();
        c.translate(43, 56);
        c.scale(14, 14);
        c.drawPath(cookie, p);
        c.restore();

        // Back and Home, then volume.
        p.setColor(M3Style.secondaryContainer);
        c.drawCircle(95, 41, 10, p);
        c.drawCircle(95, 71, 10, p);
        p.setColor(M3Style.surfaceHighest);
        c.drawRoundRect(118, 31, 138, 81, 10, 10, p);
        p.setColor(M3Style.onSurfaceVar);
        c.drawRoundRect(124, 40.2f, 132, 41.8f, .8f, .8f, p);
        c.drawRoundRect(127.2f, 37, 128.8f, 45, .8f, .8f, p);
        c.drawRoundRect(124, 70.2f, 132, 71.8f, .8f, .8f, p);

        for (int i = 0; i < KEYS; i++) {
            float s = strength(i), x = 172 + i % 3 * 39, y = i < 3 ? 43 : 69, grow = 1 + .14f * s;
            p.setColor(blend(i < set ? M3Style.tertiaryContainer : M3Style.surfaceHighest, M3Style.primary, s));
            float w = 16.5f * grow, h = 10 * grow;
            c.drawRoundRect(x - w, y - h, x + w, y + h, h, h, p);
        }
    }
}
