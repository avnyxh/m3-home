package com.gathin.tvhome.m3;

import android.view.KeyEvent;

/**
 * Two quick presses of one button, for the app switcher. The first press does its own work at once, so nothing waits
 * to see whether a second one comes; the second is taken whole. Both button helpers can get each event, so a copy
 * (the same event time) gets the same answer, but only the first is told to open. Main thread only.
 */
public final class DoublePress {
    public static final int NONE = 0, TAKEN = 1, OPEN = 2;
    /** From letting go of the first press to the second; and the longest a first press may last, as holding is its own. */
    static final long GAP_MS = 350, SHORT_MS = 400;

    private long downAt = -1, upAt = -1, shortUp = -1;
    private boolean second, secondUp;

    /** chosen: this is the button the switcher is on. Any other button in between starts the count again. */
    int take(boolean chosen, int action, int repeat, long at, boolean canceled) {
        boolean down = action == KeyEvent.ACTION_DOWN;
        if (!chosen) {
            if (down) shortUp = -1;
            return NONE;
        }
        if (down) {
            if (repeat > 0 || at == downAt) return second ? TAKEN : NONE;
            second = shortUp >= 0 && at - shortUp <= GAP_MS;
            downAt = at;
            shortUp = -1;                             // a third press is a first one again
            return second ? OPEN : NONE;
        }
        if (at == upAt) return secondUp ? TAKEN : NONE;
        upAt = at;
        secondUp = second;
        second = false;
        if (secondUp) return TAKEN;
        shortUp = !canceled && at - downAt <= SHORT_MS ? at : -1;
        return NONE;
    }

    public int take(boolean chosen, KeyEvent e) {
        return take(chosen, e.getAction(), e.getRepeatCount(), e.getEventTime(), e.isCanceled());
    }
}
