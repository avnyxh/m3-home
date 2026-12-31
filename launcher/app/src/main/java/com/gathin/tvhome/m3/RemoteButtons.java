package com.gathin.tvhome.m3;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.KeyEvent;
import android.widget.Toast;

import com.gathin.tvhome.HomeKeyService;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The remote's buttons as the person set them up in Launcher settings: what a press opens, and what holding opens. The
 * button helpers (HomeKeyService, InputKeyService) ask here first, before the buttons a build or a theme maps. A button
 * is known by its keycode and its scancode together, as some remotes share one of the two between several buttons.
 * Only the codes of buttons someone chose to set up are kept. Everything here runs on the main thread.
 */
public final class RemoteButtons {
    private static final String KEY = "remote_buttons";
    /** Launcher settings' switch for GamepadPassthrough's volume_pauses_filter; unset, the build or theme decides. */
    public static final String VOLUME = "volume_pauses_filter";
    /** The target that steps the sleep timer; the other words are RemoteKeys' own. */
    static final String TIMER = "timer";
    /** Opens the app switcher. */
    static final String APPS = "apps";

    /** One button: tap and hold are app packages or action words. hold is null when holding is the same as pressing. */
    public static final class Button {
        final int key, scan;
        public final String tap, hold;

        Button(int key, int scan, String tap, String hold) {
            this.key = key;
            this.scan = scan;
            this.tap = tap;
            this.hold = hold;
        }

        boolean is(int key, int scan) { return this.key == key && this.scan == scan; }
    }

    /** Hears the one button pressed while Launcher settings waits for it. */
    interface Learner { void pressed(int key, int scan); }

    private static List<Button> buttons;               // null until first read
    private static Learner learner;
    /** The learned press: its events are swallowed to its release, in both helpers, so it opens nothing. */
    private static int takenKey, takenScan;
    private static long takenDown = -1, takenUp = -1;

    private RemoteButtons() { }

    // ---------------- for the helpers ----------------

    /** True when the press is being learned, so nothing else may answer it. */
    public static boolean take(KeyEvent e) {
        return take(e.getAction(), e.getKeyCode(), e.getScanCode(), e.getRepeatCount(), e.getEventTime());
    }

    static boolean take(int action, int key, int scan, int repeat, long at) {
        boolean down = action == KeyEvent.ACTION_DOWN;
        if (takenDown >= 0 && key == takenKey && scan == takenScan) {
            if (down && (repeat > 0 || at == takenDown)) return true;
            if (!down && (takenUp < 0 || takenUp == at)) {     // the second helper gets its own copy of the release
                takenUp = at;
                return true;
            }
            takenDown = -1;                                    // a new press
        }
        if (learner == null || !down || repeat != 0 || fixed(key) || key == 0 && scan == 0) return false;
        takenKey = key;
        takenScan = scan;
        takenDown = at;
        takenUp = -1;
        Learner l = learner;
        learner = null;
        l.pressed(key, scan);
        return true;
    }

    /** What the person chose for this button, or null. */
    public static Button find(Context c, KeyEvent e) { return find(all(c), e.getKeyCode(), e.getScanCode()); }

    static Button find(List<Button> in, int key, int scan) {
        for (Button b : in) if (b.is(key, scan)) return b;
        return null;
    }

    /** Runs a target that is this package's own; false for the rest. */
    public static boolean open(Context c, String target) {
        if (APPS.equals(target)) {
            c.startActivity(new Intent(c, M3Switcher.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            return true;
        }
        if (!TIMER.equals(target)) return false;
        SleepTimer.step(c);
        Toast.makeText(c, "Sleep timer: " + SleepTimer.status(), Toast.LENGTH_SHORT).show();
        return true;
    }

    /** Launcher settings: the button that opens the app switcher when pressed twice. Home is the same key on every TV;
     *  the gear's code differs, and some TVs keep it to themselves outside Home. */
    static final String DOUBLE = "switcher_double";
    static final int DOUBLE_HOME = 0, DOUBLE_GEAR = 1, DOUBLE_OFF = 2;
    private static int twice = -1;                    // -1 until first read

    static int twice(Context c) {
        if (twice < 0) twice = M3Data.optInt(c, DOUBLE, DOUBLE_HOME);
        return twice;
    }

    static void setTwice(Context c, int v) {
        M3Data.setOpt(c, DOUBLE, v);
        twice = v;
        HomeKeyService.reloadApps();
    }

    /** Whether this is the button to press twice. gear: the helper knows it as the TV's Settings button. */
    public static boolean isTwice(Context c, KeyEvent e, boolean gear) {
        int t = twice(c);
        return t == DOUBLE_HOME ? e.getKeyCode() == KeyEvent.KEYCODE_HOME : t == DOUBLE_GEAR && gear;
    }

    /** Whether any button opens the app switcher, so that the helper keeps RecentApps. */
    public static boolean opensSwitcher(Context c) { return twice(c) != DOUBLE_OFF || opens(all(c), APPS); }

    /** From two presses of a button. home: that button was Home, so Home is what is on screen by now. */
    public static void openSwitcher(Context c, boolean home) {
        if (home) RecentApps.home();
        open(c, APPS);
    }

    static boolean opens(List<Button> in, String target) {
        for (Button b : in) if (target.equals(b.tap) || target.equals(b.hold)) return true;
        return false;
    }

    // ---------------- for Launcher settings ----------------

    /** Waits for one press; null stops waiting. */
    static void learn(Learner l) { learner = l; }

    /**
     * Buttons that keep their own work, so nobody can lock themselves out: moving around, Back, Home, power, volume,
     * and digits and letters, which type.
     */
    static boolean fixed(int key) {
        if (key >= KeyEvent.KEYCODE_0 && key <= KeyEvent.KEYCODE_9) return true;
        if (key >= KeyEvent.KEYCODE_A && key <= KeyEvent.KEYCODE_Z) return true;
        switch (key) {
            case KeyEvent.KEYCODE_DPAD_UP: case KeyEvent.KEYCODE_DPAD_DOWN: case KeyEvent.KEYCODE_DPAD_LEFT:
            case KeyEvent.KEYCODE_DPAD_RIGHT: case KeyEvent.KEYCODE_DPAD_CENTER: case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER: case KeyEvent.KEYCODE_SPACE: case KeyEvent.KEYCODE_DEL:
            case KeyEvent.KEYCODE_BACK: case KeyEvent.KEYCODE_HOME: case KeyEvent.KEYCODE_POWER:
            case KeyEvent.KEYCODE_SLEEP: case KeyEvent.KEYCODE_WAKEUP: case KeyEvent.KEYCODE_SOFT_SLEEP:
            case KeyEvent.KEYCODE_VOLUME_UP: case KeyEvent.KEYCODE_VOLUME_DOWN: case KeyEvent.KEYCODE_VOLUME_MUTE:
                return true;
            default:
                return false;
        }
    }

    static List<Button> all(Context c) {
        if (buttons == null) buttons = parse(M3Data.optString(c, KEY));
        return buttons;
    }

    /** Saves this button in place of what it did before; at the end when it is new. */
    static void put(Context c, Button b) { save(c, with(all(c), b)); }

    static void remove(Context c, int key, int scan) {
        List<Button> out = new ArrayList<>(all(c));
        out.removeIf(b -> b.is(key, scan));
        save(c, out);
    }

    /** Forgets every button and the volume switch. */
    static void reset(Context c) {
        SharedPreferences p = c.getSharedPreferences(M3Data.PREFS, Context.MODE_PRIVATE);
        p.edit().remove(KEY).remove(VOLUME).remove(DOUBLE).apply();
        buttons = null;
        twice = -1;
        HomeKeyService.reloadApps();
    }

    private static void save(Context c, List<Button> list) {
        buttons = Collections.unmodifiableList(list);
        c.getSharedPreferences(M3Data.PREFS, Context.MODE_PRIVATE).edit().putString(KEY, format(list)).apply();
        HomeKeyService.reloadApps();
    }

    static List<Button> with(List<Button> list, Button b) {
        List<Button> out = new ArrayList<>(list);
        for (int i = 0; i < out.size(); i++) if (out.get(i).is(b.key, b.scan)) { out.set(i, b); return out; }
        out.add(b);
        return out;
    }

    /** One button a line: keycode|scancode|tap|hold. */
    static String format(List<Button> list) {
        StringBuilder s = new StringBuilder();
        for (Button b : list) s.append(b.key).append('|').append(b.scan).append('|').append(b.tap).append('|')
                .append(b.hold == null ? "" : b.hold).append('\n');
        return s.toString();
    }

    /** Lines that don't read as a button, or name one that keeps its own work, are left out. */
    static List<Button> parse(String saved) {
        List<Button> out = new ArrayList<>();
        for (String line : saved.split("\n")) {
            String[] p = line.split("\\|", -1);
            if (p.length != 4 || p[2].isEmpty()) continue;
            try {
                int key = Integer.parseInt(p[0]), scan = Integer.parseInt(p[1]);
                if (!fixed(key) && find(out, key, scan) == null) out.add(new Button(key, scan, p[2], p[3].isEmpty() ? null : p[3]));
            } catch (NumberFormatException ignored) { /* not ours: skip the line */ }
        }
        return out;
    }

    /** "Guide" for a button Android has a name for, "Button 1562" for one that only its maker does. */
    static String name(int key, int scan) { return name(KeyEvent.keyCodeToString(key), key, scan); }

    static String name(String android, int key, int scan) {
        if (key == 0) return "Button " + scan;
        String n = android == null ? "" : android.replaceFirst("^KEYCODE_", "");
        if (n.isEmpty() || n.startsWith("BUTTON_") || !Character.isLetter(n.charAt(0))) return "Button " + key;
        n = n.replaceFirst("^PROG_(\\w+)$", "$1_BUTTON").replace('_', ' ').toLowerCase(java.util.Locale.ROOT);
        return Character.toUpperCase(n.charAt(0)) + n.substring(1);
    }
}
