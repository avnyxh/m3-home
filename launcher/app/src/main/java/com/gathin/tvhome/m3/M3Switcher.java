package com.gathin.tvhome.m3;

import android.app.Activity;
import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.provider.Settings;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.gathin.tvhome.R;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * The app switcher: the apps used last (RecentApps), along the bottom over whatever is on screen. It opens on the app
 * before the one in front, so OK alone goes back to it; the remote's button again moves to the next. Up takes an app off
 * the list, holding OK opens its App info. Pictures are each app's own banner, loaded while the panel is open.
 */
public final class M3Switcher extends Activity {
    private static final float GROW = 1.18f;
    private static final int GAP = 14, WIDEST = 132, ROOM = 864;     // units; ROOM is the row on a full panel

    private View scrim;
    private LinearLayout panel, row;
    private TextView name, note, upHint;
    private final List<RecentApps.App> apps = new ArrayList<>();
    private int at, shift;
    private boolean closing;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        M3Style.init(this);
        FrameLayout root = new FrameLayout(this);
        root.setClipChildren(false);
        scrim = new View(this);
        scrim.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0x1A000000, 0xB3000000}));
        scrim.setOnClickListener(v -> close());
        scrim.setFocusable(false);
        root.addView(scrim, new FrameLayout.LayoutParams(-1, -1));

        panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(u(24), u(18), u(24), u(16));
        panel.setClipChildren(false);
        panel.setClipToPadding(false);
        panel.setMinimumWidth(u(440));
        panel.setBackground(M3Style.round(M3Style.surfaceContainer, 36));
        FrameLayout.LayoutParams pp = new FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
        pp.bottomMargin = u(20);
        root.addView(panel, pp);
        header();
        row = new LinearLayout(this);
        row.setClipChildren(false);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-2, -2);
        rp.setMargins(0, u(24), 0, u(22));
        rp.gravity = Gravity.CENTER_HORIZONTAL;
        panel.addView(row, rp);
        hints();
        setContentView(root);

        for (RecentApps.App a : RecentApps.LIST.apps()) if (M3Data.launchIntent(this, a.pkg) != null) apps.add(a);
        cards(Math.min(RecentApps.LIST.start(SystemClock.elapsedRealtime()), Math.max(0, apps.size() - 1)));

        scrim.setAlpha(0);
        scrim.animate().alpha(1).setDuration(200);
        panel.setTranslationY(u(240));
        panel.animate().translationY(0).setDuration(360).setInterpolator(new OvershootInterpolator(.6f));
    }

    /** The remote's button again: on to the next app, and round to the first. */
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        if (apps.size() > 1) row.getChildAt((at + 1) % apps.size()).requestFocus();
    }

    /** Home, an app or the screensaver has the screen: the panel is done. */
    @Override
    protected void onStop() {
        super.onStop();
        finish();
    }

    @Override
    @SuppressWarnings("deprecation")
    @SuppressLint("GestureBackNavigation")
    public void onBackPressed() { close(); }

    private void close() {
        if (closing) return;
        closing = true;
        scrim.animate().alpha(0).setDuration(160);
        panel.animate().translationY(u(240)).setDuration(180).setInterpolator(new DecelerateInterpolator())
                .withEndAction(this::finish);
    }

    // ------------------------------------------------------------------ the parts

    private void header() {
        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView mark = new ImageView(this);
        mark.setImageResource(R.drawable.m3_ic_switch);
        mark.setImageTintList(ColorStateList.valueOf(M3Style.onPrimary));
        mark.setPadding(u(9), u(9), u(9), u(9));
        mark.setBackground(new M3Style.PolarShape(M3Style.primary, 9, .06f));
        top.addView(mark, new LinearLayout.LayoutParams(u(40), u(40)));
        LinearLayout words = new LinearLayout(this);
        words.setOrientation(LinearLayout.VERTICAL);
        name = text(20, M3Style.flex(850, 118), M3Style.onSurface);
        name.setLetterSpacing(-.01f);
        name.setSingleLine();
        name.setEllipsize(TextUtils.TruncateAt.END);
        words.addView(name);
        note = text(10.5f, M3Style.flex(520, 100), M3Style.onSurfaceVar);
        note.setPadding(0, u(3), 0, 0);
        words.addView(note);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(0, -2, 1);
        wp.setMargins(u(12), 0, u(12), 0);
        top.addView(words, wp);
        TextView clock = text(16, M3Style.flex(800, 115), M3Style.onSurfaceVar);
        clock.setText(DateFormat.getTimeFormat(this).format(new Date()));
        top.addView(clock);
        panel.addView(top, new LinearLayout.LayoutParams(-1, -2));
    }

    private void hints() {
        LinearLayout line = new LinearLayout(this);
        for (String s : new String[]{"OK to open", "Hold OK for App info", "Up to remove"}) {
            TextView t = text(9.5f, M3Style.flex(600, 100), M3Style.onSurfaceVar);
            t.setText(s);
            t.setPadding(u(10), u(5), u(10), u(5));
            t.setBackground(M3Style.round(M3Style.surfaceHighest, 99));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-2, -2);
            lp.rightMargin = u(6);
            line.addView(t, lp);
            upHint = t;                               // the last one
        }
        panel.addView(line);
    }

    /** The row again, for the apps there are now. */
    private void cards(int focus) {
        row.removeAllViews();
        int n = apps.size();
        if (n == 0) {
            name.setText("No recent apps");
            note.setText("Apps you open from now on show here.");
            row.setVisibility(View.GONE);
            ((View) upHint.getParent()).setVisibility(View.GONE);
            panel.setFocusable(true);                 // something must hold the focus, for Back
            panel.requestFocus();
            return;
        }
        int w = u(Math.min(WIDEST, (ROOM - GAP * (n - 1)) / n)), h = w * 9 / 16;
        shift = Math.round(w * (GROW - 1) / 2);
        for (int i = 0; i < n; i++) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(w, h);
            if (i > 0) lp.leftMargin = u(GAP);
            row.addView(card(apps.get(i), w, h), lp);
        }
        row.getChildAt(Math.min(focus, n - 1)).requestFocus();
    }

    private View card(RecentApps.App app, int w, int h) {
        ImageView v = new ImageView(this);
        v.setBackground(M3Style.round(M3Style.surfaceHighest, 16));
        v.setContentDescription(M3Data.appLabel(this, app.pkg));
        M3Style.Ring ring = new M3Style.Ring();
        ring.radius = u(16);
        v.setForeground(ring);
        v.setFocusable(true);
        v.setOnFocusChangeListener((x, has) -> {
            ring.set(has, M3Style.onSurface, u(2));
            M3Style.springScale(v, has ? GROW : 1);
            if (has) focused(row.indexOfChild(v));
        });
        v.setOnClickListener(x -> open(app));
        v.setOnLongClickListener(x -> {
            start(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + app.pkg)));
            return true;
        });
        int back = M3Style.tertiaryContainer, round = u(16);
        M3Work.run(M3Work.IMAGES, () -> {
            Bitmap b = picture(app.pkg, Math.round(w * GROW), Math.round(h * GROW), round * GROW, back);
            runOnUiThread(() -> { if (!isDestroyed()) v.setImageBitmap(b); });
        });
        v.setScaleType(ImageView.ScaleType.FIT_XY);
        return v;
    }

    /** Names the app, and moves the others aside for the grown card. */
    private void focused(int i) {
        if (i < 0) return;
        at = i;
        RecentApps.App app = apps.get(i);
        boolean front = RecentApps.LIST.isFront(app.pkg);
        name.setText(row.getChildAt(i).getContentDescription());
        note.setText(front ? "Open now" : RecentApps.ago(SystemClock.elapsedRealtime() - app.at));
        upHint.setVisibility(front ? View.INVISIBLE : View.VISIBLE);
        for (int k = 0; k < row.getChildCount(); k++)
            row.getChildAt(k).animate().translationX(k < i ? -shift : k > i ? shift : 0).setDuration(200).setInterpolator(M3Motion.EASE);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent e) {
        if (e.getKeyCode() != KeyEvent.KEYCODE_DPAD_UP || apps.isEmpty()) return super.dispatchKeyEvent(e);
        if (e.getAction() == KeyEvent.ACTION_DOWN && e.getRepeatCount() == 0 && !closing) remove(apps.get(at));
        return true;
    }

    /** Off the list, and Android may free its memory. The app in front stays: it is still open. */
    private void remove(RecentApps.App app) {
        if (RecentApps.LIST.isFront(app.pkg)) return;
        RecentApps.LIST.remove(app.pkg);
        getSystemService(ActivityManager.class).killBackgroundProcesses(app.pkg);
        apps.remove(app);
        cards(at);
    }

    private void open(RecentApps.App app) {
        if (closing) return;
        if (RecentApps.LIST.isFront(app.pkg)) { close(); return; }
        Intent i = M3Data.launchIntent(this, app.pkg);
        if (i != null) start(i);
    }

    private void start(Intent i) {
        try {
            startActivity(i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } catch (ActivityNotFoundException | SecurityException e) {
            Toast.makeText(this, "Couldn't open that", Toast.LENGTH_SHORT).show();
        }
    }

    /** The app's banner filling the card, or its icon in the middle of one. */
    private Bitmap picture(String pkg, int w, int h, float round, int back) {
        PackageManager pm = getPackageManager();
        Bitmap flat = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(flat);
        c.drawColor(back);
        try {
            Intent i = pm.getLeanbackLaunchIntentForPackage(pkg);
            Drawable d = i == null || i.getComponent() == null ? null : pm.getActivityBanner(i.getComponent());
            if (d == null) d = pm.getApplicationBanner(pkg);
            boolean banner = d != null;
            if (!banner) d = pm.getApplicationIcon(pkg);
            int iw = Math.max(1, d.getIntrinsicWidth()), ih = Math.max(1, d.getIntrinsicHeight());
            float s = banner ? Math.max(w / (float) iw, h / (float) ih) : h * .6f / Math.max(iw, ih);
            int dw = Math.round(iw * s), dh = Math.round(ih * s);
            d.setBounds((w - dw) / 2, (h - dh) / 2, (w + dw) / 2, (h + dh) / 2);
            d.draw(c);
        } catch (PackageManager.NameNotFoundException gone) { /* just uninstalled: a plain card */ }
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setShader(new BitmapShader(flat, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        new Canvas(out).drawRoundRect(0, 0, w, h, round, round, p);
        flat.recycle();
        return out;
    }

    private static int u(float v) { return M3Style.u(v); }

    private TextView text(float size, Typeface tf, int color) { return M3Rows.text(this, size, tf, color); }
}
