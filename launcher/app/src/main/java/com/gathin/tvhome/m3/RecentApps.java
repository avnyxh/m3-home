package com.gathin.tvhome.m3;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.SystemClock;

import java.util.ArrayList;
import java.util.List;

/**
 * The apps used last, for the app switcher: package names and when each was last on screen, newest first. The Home
 * button helper tells it which window came up, and only while a remote button opens the switcher. Kept in memory
 * only, never saved. Everything here runs on the main thread.
 */
public final class RecentApps {
    static final int MAX = 8;

    static final class App {
        final String pkg;
        long at;                                      // elapsedRealtime when it was last in front
        App(String pkg, long at) { this.pkg = pkg; this.at = at; }
    }

    static final RecentApps LIST = new RecentApps();

    private final List<App> apps = new ArrayList<>();
    /** What is on screen now, "" for Home. */
    private String front = "";

    RecentApps() { }

    /** A window came up: only an app's own screens count, not the volume bar, a message or this launcher's panels. */
    public static void saw(Context c, CharSequence pkg, CharSequence cls) {
        if (pkg == null || cls == null) return;
        String p = pkg.toString(), name = cls.toString();
        if (p.equals(LIST.front)) return;
        if (p.equals(c.getPackageName())) {
            if (isHome(name)) LIST.front("", false, SystemClock.elapsedRealtime());
            return;
        }
        try {
            c.getPackageManager().getActivityInfo(new ComponentName(p, name), 0);
        } catch (PackageManager.NameNotFoundException notAScreen) {
            return;
        }
        LIST.front(p, M3Data.launchIntent(c, p) != null, SystemClock.elapsedRealtime());
    }

    /** The launcher's full screens; its panels lie over an app that is still there. */
    static boolean isHome(String cls) {
        return cls.equals(M3Home.class.getName()) || cls.equals(M3Settings.class.getName()) || cls.equals(M3Setup.class.getName());
    }

    /** Home was pressed: the window event that says so may still be on its way. */
    static void home() { LIST.front("", false, SystemClock.elapsedRealtime()); }

    /** Where the switcher starts: past the app on screen, or the one left a moment ago by the Home press that opened it. */
    int start(long now) {
        if (apps.size() < 2) return 0;
        App a = apps.get(0);
        return isFront(a.pkg) || front.isEmpty() && now - a.at < 1500 ? 1 : 0;
    }

    public static void clear() {
        LIST.apps.clear();
        LIST.front = "";
    }

    /** pkg is on screen now. listed: it can be opened again, so it belongs in the switcher. */
    void front(String pkg, boolean listed, long now) {
        App left = find(front);
        if (left != null) left.at = now;              // used until this moment
        front = pkg;
        if (!listed) return;
        App a = find(pkg);
        if (a == null) a = new App(pkg, now); else apps.remove(a);
        a.at = now;
        apps.add(0, a);
        if (apps.size() > MAX) apps.remove(MAX);
    }

    private App find(String pkg) {
        for (App a : apps) if (a.pkg.equals(pkg)) return a;
        return null;
    }

    List<App> apps() { return new ArrayList<>(apps); }

    boolean isFront(String pkg) { return pkg.equals(front); }

    void remove(String pkg) { apps.removeIf(a -> a.pkg.equals(pkg)); }

    /** "Used 4 min ago". */
    static String ago(long ms) {
        long min = ms / 60_000;
        if (min < 1) return "Used just now";
        if (min < 60) return "Used " + min + " min ago";
        return min < 24 * 60 ? "Used " + min / 60 + " h ago" : "Used over a day ago";
    }
}
