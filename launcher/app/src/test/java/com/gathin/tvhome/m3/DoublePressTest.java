package com.gathin.tvhome.m3;

import static com.gathin.tvhome.m3.DoublePress.NONE;
import static com.gathin.tvhome.m3.DoublePress.OPEN;
import static com.gathin.tvhome.m3.DoublePress.TAKEN;
import static org.junit.Assert.assertEquals;

import android.view.KeyEvent;

import org.junit.Test;

public class DoublePressTest {
    private static final int DOWN = KeyEvent.ACTION_DOWN, UP = KeyEvent.ACTION_UP;
    private final DoublePress d = new DoublePress();

    private int key(int action, long at) { return d.take(true, action, 0, at, false); }

    @Test
    public void theSecondQuickPressOpensOnceWithBothHelpersListening() {
        assertEquals(NONE, key(DOWN, 1000));
        assertEquals(NONE, key(DOWN, 1000));          // the other helper's copy
        assertEquals(NONE, key(UP, 1080));
        assertEquals(NONE, key(UP, 1080));
        assertEquals(OPEN, key(DOWN, 1250));
        assertEquals(TAKEN, key(DOWN, 1250));
        assertEquals(TAKEN, d.take(true, DOWN, 1, 1700, false));
        assertEquals(TAKEN, key(UP, 1800));
        assertEquals(TAKEN, key(UP, 1800));
        assertEquals(NONE, key(DOWN, 1900));          // a third press is a first one again
        assertEquals(NONE, key(UP, 1950));
    }

    @Test
    public void slowHeldOrCancelledPressesAreSingle() {
        key(DOWN, 0); key(UP, 80);
        assertEquals(NONE, key(DOWN, 80 + DoublePress.GAP_MS + 1));
        assertEquals(NONE, key(UP, 2000));            // held
        assertEquals(NONE, key(DOWN, 2100));
        assertEquals(NONE, d.take(true, UP, 0, 2150, true));
        assertEquals(NONE, key(DOWN, 2200));
    }

    @Test
    public void anotherButtonInBetweenStartsAgain() {
        key(DOWN, 0); key(UP, 50);
        assertEquals(NONE, d.take(false, DOWN, 0, 100, false));
        assertEquals(NONE, d.take(false, UP, 0, 120, false));
        assertEquals(NONE, key(DOWN, 200));
    }
}
