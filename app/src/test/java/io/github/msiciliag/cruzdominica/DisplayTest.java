package io.github.msiciliag.cruzdominica;

import org.junit.Test;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class DisplayTest {
    private static void assertValid(int[] frame) {
        assertEquals(625, frame.length);
        for (int i = 0; i < frame.length; i++) {
            assertTrue(frame[i] >= 0 && frame[i] <= 2047);
            if (!Matrix.visible(i % 25, i / 25)) assertEquals(0, frame[i]);
        }
    }

    @Test public void everyMinuteHasItsOwnLegibleFrame() {
        Set<Integer> clocks = new HashSet<>();
        int[] reference = CrossClock.frame(LocalTime.MIDNIGHT);
        for (int minute = 0; minute < 1440; minute++) {
            LocalTime time = LocalTime.MIDNIGHT.plusMinutes(minute);
            int[] frame = CrossClock.frame(time);
            assertValid(frame);
            assertArrayEquals(frame, CrossClock.frame(time.withSecond(59)));
            assertTrue("Duplicate " + time, clocks.add(Arrays.hashCode(frame)));
            for (int i = 0; i < 17 * 25; i++) assertEquals(reference[i], frame[i]);
            assertEquals(1280, frame[18 * 25 + 12]);
            assertEquals(1280, frame[20 * 25 + 12]);
        }
    }

    @Test public void midnightUsesTwoLeadingZeroesAndTheCrossIsCentred() {
        int[] midnight = CrossClock.frame(LocalTime.MIDNIGHT);
        for (int left : new int[]{4, 8, 14, 18}) {
            for (int y = 0; y < 5; y++) {
                for (int x = 0; x < 3; x++) {
                    int expected = (x == 1 && y > 0 && y < 4) ? 0 : 2047;
                    assertEquals(expected, midnight[(17 + y) * 25 + left + x]);
                }
            }
        }
        for (int y = 0; y < 17; y++) {
            for (int x = 0; x < 17; x++) {
                assertEquals(midnight[y * 25 + x + 4], midnight[x * 25 + 20 - y]);
            }
        }
    }

    @Test public void dreamStaysInsideTheHardwareAndEndsAtTheOriginalCross() {
        int[] cross = DominicanCross.frame();
        for (int[] idle : new int[][]{cross, CrossClock.frame(LocalTime.NOON)}) {
            assertArrayEquals(idle, Dream.frame(0, idle));
            Set<Integer> poses = new HashSet<>();
            for (int t = 0; t <= Dream.DURATION_MS; t += Dream.FRAME_MS) {
                int[] frame = Dream.frame(t, idle);
                assertValid(frame);
                assertTrue(Arrays.stream(frame).filter(v -> v > 300).count() > 25);
                poses.add(Arrays.hashCode(frame));
            }
            assertTrue(poses.size() >= 50);
            assertArrayEquals(cross, Dream.frame(Dream.DURATION_MS, idle));
            assertArrayEquals(cross, Dream.frame(Dream.DURATION_MS + 800, idle));
        }
    }

    @Test public void flameAndGlobeAreIndependentOfSelectedClock() {
        int[] cross = DominicanCross.frame();
        int[] clock = CrossClock.frame(LocalTime.of(23, 59));
        int[] earth = Dream.frame(1000, clock);
        int[] fire = Dream.frame(3040, clock);
        assertArrayEquals(earth, Dream.frame(1000, cross));
        assertArrayEquals(fire, Dream.frame(3040, cross));
        assertFalse(Arrays.equals(earth, fire));
        assertFalse(Arrays.equals(cross, fire));
    }

    @Test public void fireFillsEveryLedThenExposesTheCrossFromTheBottomUp() {
        int[] cross = DominicanCross.frame();
        for (int t = 3920; t <= 4080; t += Dream.FRAME_MS) {
            long illuminated = Arrays.stream(Dream.frame(t, cross)).filter(v -> v > 0).count();
            assertEquals(489, illuminated);
        }
        int[] halfway = Dream.frame(5320, cross);
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                if (!Matrix.visible(x, y)) continue;
                int i = y * 25 + x;
                if (y <= 7) assertTrue(halfway[i] > 0);
                if (y >= 17) assertEquals(cross[i], halfway[i]);
            }
        }
        // After the fire clears an empty pixel it must never light up again.
        boolean[] cleared = new boolean[625];
        for (int t = 4080; t <= Dream.DURATION_MS; t += Dream.FRAME_MS) {
            int[] frame = Dream.frame(t, cross);
            for (int i = 0; i < frame.length; i++) {
                if (cleared[i]) assertEquals(0, frame[i]);
                if (cross[i] == 0 && frame[i] == 0) cleared[i] = true;
            }
        }
    }
}
