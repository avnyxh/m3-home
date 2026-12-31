package com.gathin.tvhome.m3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.KeyEvent;

import org.junit.After;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RemoteButtonsTest {
    private static final int DOWN = KeyEvent.ACTION_DOWN, UP = KeyEvent.ACTION_UP;

    @After
    public void stop() { RemoteButtons.learn(null); }

    @Test
    public void savedButtonsReadBackTheSame() {
        List<RemoteButtons.Button> list = new ArrayList<>();
        list.add(new RemoteButtons.Button(1562, 418, "ar.tvplayer.tv", null));
        list.add(new RemoteButtons.Button(0, 384, "settings", "sleep"));
        List<RemoteButtons.Button> got = RemoteButtons.parse(RemoteButtons.format(list));
        assertEquals(2, got.size());
        assertEquals("ar.tvplayer.tv", got.get(0).tap);
        assertNull(got.get(0).hold);
        assertEquals("sleep", RemoteButtons.find(got, 0, 384).hold);
    }

    @Test
    public void brokenAndFixedLinesAreLeftOut() {
        assertTrue(RemoteButtons.parse("").isEmpty());
        assertTrue(RemoteButtons.parse("x|1|a.b|\n5|6|a.b\n190|469||\n" + KeyEvent.KEYCODE_BACK + "|1|a.b|\n").isEmpty());
    }

    @Test
    public void buttonsThatShareOneCodeStayApart() {
        List<RemoteButtons.Button> l = RemoteButtons.with(Collections.emptyList(), new RemoteButtons.Button(196, 485, "a.a", null));
        l = RemoteButtons.with(l, new RemoteButtons.Button(196, 490, "b.b", null));
        l = RemoteButtons.with(l, new RemoteButtons.Button(196, 485, "c.c", null));
        assertEquals(2, l.size());
        assertEquals("c.c", RemoteButtons.find(l, 196, 485).tap);
        assertEquals("b.b", RemoteButtons.find(l, 196, 490).tap);
        assertNull(RemoteButtons.find(l, 196, 491));
    }

    @Test
    public void aLearnedPressIsSwallowedToItsReleaseInBothHelpers() {
        int[] heard = new int[2];
        RemoteButtons.learn((k, s) -> { heard[0]++; heard[1] = k; });
        assertTrue(RemoteButtons.take(DOWN, 190, 469, 0, 100));
        assertTrue(RemoteButtons.take(DOWN, 190, 469, 0, 100));     // the other helper's copy
        assertTrue(RemoteButtons.take(DOWN, 190, 469, 1, 600));     // held
        assertTrue(RemoteButtons.take(UP, 190, 469, 0, 700));
        assertTrue(RemoteButtons.take(UP, 190, 469, 0, 700));
        assertEquals(1, heard[0]);
        assertEquals(190, heard[1]);
        assertFalse(RemoteButtons.take(DOWN, 190, 469, 0, 900));    // the next press does its work
        assertFalse(RemoteButtons.take(UP, 190, 469, 0, 950));
    }

    @Test
    public void nothingIsTakenWithoutALearnerOrFromAFixedButton() {
        assertFalse(RemoteButtons.take(DOWN, 1503, 468, 0, 1000));
        boolean[] heard = {false};
        RemoteButtons.learn((k, s) -> heard[0] = true);
        assertFalse(RemoteButtons.take(UP, 1503, 468, 0, 1100));    // released after the page opened
        for (int k : new int[]{KeyEvent.KEYCODE_BACK, KeyEvent.KEYCODE_HOME, KeyEvent.KEYCODE_DPAD_CENTER,
                KeyEvent.KEYCODE_VOLUME_UP, KeyEvent.KEYCODE_POWER, KeyEvent.KEYCODE_5, KeyEvent.KEYCODE_Q})
            assertFalse(RemoteButtons.take(DOWN, k, 9, 0, 1200));
        assertFalse(RemoteButtons.take(DOWN, 0, 0, 0, 1300));
        assertFalse(heard[0]);
    }

    @Test
    public void namesArePlain() {
        assertEquals("Guide", RemoteButtons.name("KEYCODE_GUIDE", 172, 1));
        assertEquals("Red button", RemoteButtons.name("KEYCODE_PROG_RED", 183, 1));
        assertEquals("Button 190", RemoteButtons.name("KEYCODE_BUTTON_3", 190, 1));
        assertEquals("Button 1562", RemoteButtons.name("1562", 1562, 418));
        assertEquals("Button 384", RemoteButtons.name("KEYCODE_UNKNOWN", 0, 384));
    }

    @Test
    public void theSwitcherIsFoundOnAPressOrAHold() {
        List<RemoteButtons.Button> l = Collections.singletonList(new RemoteButtons.Button(313, 240, "a.b", RemoteButtons.APPS));
        assertTrue(RemoteButtons.opens(l, RemoteButtons.APPS));
        assertFalse(RemoteButtons.opens(Collections.singletonList(new RemoteButtons.Button(313, 240, "a.b", null)), RemoteButtons.APPS));
    }
}
