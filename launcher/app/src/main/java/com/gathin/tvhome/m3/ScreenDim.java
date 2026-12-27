package com.gathin.tvhome.m3;

import android.accessibilityservice.AccessibilityService;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.view.View;
import android.view.WindowManager;

import com.gathin.tvhome.InputNamesBridge;

/**
 * Quick settings' Dim screen: a see-through black layer over everything, for watching at night. It is the same on every
 * TV because it isn't the TV's own brightness, which each brand keeps to itself: it only makes the picture darker.
 * It belongs to the launcher's accessibility helper, never covers the picture completely, and isn't kept: Home, or
 * turning the TV off, brings the full picture back.
 */
final class ScreenDim {
    /** Per cent of black: the darkest it goes still shows every menu. */
    static final int MOST = 70, STEP = 5;

    private static int level;
    private static View layer;
    private static AccessibilityService host;
    private static BroadcastReceiver screen;

    private ScreenDim() { }

    static boolean possible() { return InputNamesBridge.helper() != null; }

    /** 0 when off. A helper that was stopped took its layer with it. */
    static int level() { return host != null && host == InputNamesBridge.helper() ? level : 0; }

    /** The level by steps from another, never past either end. */
    static int step(int from, int by) { return Math.max(0, Math.min(MOST, from + by * STEP)); }

    static void set(int to) {
        AccessibilityService helper = InputNamesBridge.helper();
        if (host != null && host != helper) remove();
        if (to <= 0 || helper == null) { remove(); return; }
        level = Math.min(MOST, to);
        WindowManager wm = helper.getSystemService(WindowManager.class);
        try {
            if (layer != null) { wm.updateViewLayout(layer, params()); return; }
            View v = new View(helper);
            v.setBackgroundColor(Color.BLACK);
            v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
            wm.addView(v, params());
            layer = v;
            host = helper;
            screen = new BroadcastReceiver() {
                @Override public void onReceive(Context c, Intent i) { remove(); }
            };
            helper.registerReceiver(screen, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        } catch (RuntimeException e) {                // the helper is on its way out
            remove();
        }
    }

    static void off() { remove(); }

    private static WindowManager.LayoutParams params() {
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        p.alpha = level / 100f;                       // the window's own: changing it redraws nothing
        p.setTitle("M3 Home dim");
        return p;
    }

    private static void remove() {
        level = 0;
        if (host != null) {
            try {
                if (layer != null) host.getSystemService(WindowManager.class).removeViewImmediate(layer);
            } catch (RuntimeException ignored) {      // already gone with its helper
            }
            try {
                if (screen != null) host.unregisterReceiver(screen);
            } catch (RuntimeException ignored) {      // already unregistered with it
            }
        }
        layer = null;
        screen = null;
        host = null;
    }
}
