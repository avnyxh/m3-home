package com.gathin.tvhome.m3;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ScreenDimTest {
    @Test
    public void stepsStayBetweenOffAndTheDarkest() {
        assertEquals(5, ScreenDim.step(0, 1));
        assertEquals(0, ScreenDim.step(0, -1));
        assertEquals(ScreenDim.MOST, ScreenDim.step(ScreenDim.MOST, 1));
        assertEquals(ScreenDim.MOST - 5, ScreenDim.step(ScreenDim.MOST, -1));
    }

    @Test
    public void theDarkestStillShowsThePicture() { assertTrue(ScreenDim.MOST <= 70); }
}
