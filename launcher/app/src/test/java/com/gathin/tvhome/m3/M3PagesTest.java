package com.gathin.tvhome.m3;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** When a page comes back, a row is redrawn only if it would look or act differently. */
public class M3PagesTest {
    private static M3Data.Item item(String title, String wide) {
        M3Data.Item i = new M3Data.Item();
        i.title = title;
        i.wide = wide;
        return i;
    }

    private static List<M3Data.Item> two() { return new ArrayList<>(Arrays.asList(item("A", "a.jpg"), item("B", "b.jpg"))); }

    private static List<M3Data.Row> rows(String title, List<M3Data.Item> items) {
        M3Data.Row r = new M3Data.Row(title, M3Data.LAND);
        r.items = items;
        return new ArrayList<>(Arrays.asList(r));
    }

    @Test public void theSameReadingTwiceIsTheSame() {
        assertTrue(M3Data.sameItems(two(), two()));
        assertTrue(M3Data.sameRows(rows("Live", two()), rows("Live", two())));
    }

    @Test public void anythingShownCounts() {
        List<M3Data.Item> b = two();
        b.get(1).meta = "now";
        assertFalse(M3Data.sameItems(two(), b));
        b = two();
        b.get(0).progress = .5f;
        assertFalse(M3Data.sameItems(two(), b));
        b = two();
        b.get(0).wide = "c.jpg";
        assertFalse(M3Data.sameItems(two(), b));
    }

    @Test public void orderAndLengthCount() {
        List<M3Data.Item> b = two();
        b.add(b.remove(0));
        assertFalse(M3Data.sameItems(two(), b));
        assertFalse(M3Data.sameItems(two(), two().subList(0, 1)));
    }

    @Test public void aRowStillLoadingIsNeverTheSame() {
        assertFalse(M3Data.sameRows(rows("Live", null), rows("Live", two())));
        assertFalse(M3Data.sameRows(rows("Live", null), rows("Live", null)));
        assertFalse(M3Data.sameRows(rows("Live", two()), rows("Games", two())));
    }
}
