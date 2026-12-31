package com.gathin.tvhome.m3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class RecentAppsTest {
    private static List<String> names(RecentApps r) {
        List<String> out = new ArrayList<>();
        for (RecentApps.App a : r.apps()) out.add(a.pkg);
        return out;
    }

    @Test
    public void newestFirstWithoutRepeats() {
        RecentApps r = new RecentApps();
        r.front("a.a", true, 1);
        r.front("b.b", true, 2);
        r.front("a.a", true, 3);
        assertEquals(Arrays.asList("a.a", "b.b"), names(r));
        assertTrue(r.isFront("a.a"));
    }

    @Test
    public void homeAndPagesThatCannotBeReopenedAreNotListed() {
        RecentApps r = new RecentApps();
        r.front("a.a", true, 100);
        r.front("", false, 900);                     // Home: the app was used until now
        assertFalse(r.isFront("a.a"));
        assertEquals(900, r.apps().get(0).at);
        r.front("tv.settings", false, 1000);
        assertEquals(Arrays.asList("a.a"), names(r));
    }

    @Test
    public void keepsOnlyTheLastFew() {
        RecentApps r = new RecentApps();
        for (int i = 0; i < 12; i++) r.front("p." + i, true, i);
        assertEquals(RecentApps.MAX, r.apps().size());
        assertEquals("p.11", names(r).get(0));
        r.remove("p.10");
        assertEquals("p.9", names(r).get(1));
    }

    @Test
    public void theLaunchersPanelsAreNotHome() {
        assertTrue(RecentApps.isHome("com.gathin.tvhome.m3.M3Home"));
        assertFalse(RecentApps.isHome("com.gathin.tvhome.m3.M3Switcher"));
        assertFalse(RecentApps.isHome("com.gathin.tvhome.m3.M3Panel"));
        assertFalse(RecentApps.isHome("android.widget.Toast$TN"));
    }

    @Test
    public void timesArePlain() {
        assertEquals("Used just now", RecentApps.ago(59_000));
        assertEquals("Used 4 min ago", RecentApps.ago(4 * 60_000 + 5));
        assertEquals("Used 2 h ago", RecentApps.ago(150 * 60_000));
        assertEquals("Used over a day ago", RecentApps.ago(30L * 60 * 60_000));
    }

    @Test
    public void startsOnTheAppBeforeTheOneYouWereIn() {
        RecentApps r = new RecentApps();
        r.front("b.b", true, 0);
        assertEquals(0, r.start(0));
        r.front("a.a", true, 10_000);
        assertEquals(1, r.start(20_000));             // over the app itself
        r.front("", false, 20_000);
        assertEquals(1, r.start(20_300));             // just left it with Home
        assertEquals(0, r.start(60_000));             // been on Home a while: the last app
    }
}
