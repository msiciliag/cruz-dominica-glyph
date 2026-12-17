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

    @Test public void theGlobeNeverOverlaysTheClockOrTheCross() {
        int[] cross = DominicanCross.frame();
        int[] clock = CrossClock.frame(LocalTime.of(19, 47));
        int[] dim = Dream.frame(80, clock);
        for (int i = 0; i < dim.length; i++) assertEquals(clock[i] / 4, dim[i]);
        for (int t = 160; t <= 320; t += 80) {
            assertArrayEquals(Dream.frame(t, cross), Dream.frame(t, clock));
        }
    }

    @Test public void theFlameTouchesTheGlobeThroughoutItsAscent() {
        int[] cross = DominicanCross.frame();
        int[] globe = Dream.frame(1200, cross);
        for (int tick = 16; tick <= 28; tick++) {
            int[] frame = Dream.frame(tick * Dream.FRAME_MS, cross);
            int tips = 0;
            for (int x = 0; x < 25; x++) {
                boolean gap = false;
                for (int y = 0; y < 25; y++) {
                    int i = y * 25 + x;
                    if (frame[i] == 2047) {
                        assertFalse("Black gap over flame at tick " + tick + ", column " + x, gap);
                        tips++;
                        break;
                    }
                    if (globe[i] > 0 && frame[i] == 0) gap = true;
                }
            }
            assertTrue(tips > 0);
        }
    }

    @Test public void pixelFireUsesThreeLightLevelsAndHoldsEachPoseForTwoTicks() {
        int[] cross = DominicanCross.frame();
        for (int tick = 30; tick <= 51; tick++) {
            int[] frame = Dream.frame(tick * Dream.FRAME_MS, cross);
            for (int led : frame) {
                assertTrue("Unexpected gradient at tick " + tick,
                        led == 0 || led == 96 || led == 640 || led == 2047);
            }
        }
        Set<Integer> poses = new HashSet<>();
        for (int tick = 28; tick < 38; tick += 2) {
            // The white silhouette holds while the last coals behind it cool down.
            int[] frame = Dream.frame(tick * Dream.FRAME_MS, cross);
            int[] next = Dream.frame((tick + 1) * Dream.FRAME_MS, cross);
            boolean[] silhouette = new boolean[frame.length];
            for (int i = 0; i < frame.length; i++) {
                silhouette[i] = frame[i] == 2047;
                assertEquals(silhouette[i], next[i] == 2047);
            }
            assertTrue(poses.add(Arrays.hashCode(silhouette)));
        }
    }

    @Test public void fireFillsEveryLedThenExposesTheCrossFromTheBottomUp() {
        int[] cross = DominicanCross.frame();
        for (int t = 3920; t <= 4080; t += Dream.FRAME_MS) {
            long illuminated = Arrays.stream(Dream.frame(t, cross)).filter(v -> v > 0).count();
            assertEquals(489, illuminated);
        }
        // The foot stays clear, even while the tongues and sparks dance above it.
        boolean[] cleared = new boolean[625];
        for (int t = 4080; t <= Dream.DURATION_MS; t += Dream.FRAME_MS) {
            int[] frame = Dream.frame(t, cross);
            for (int i = 17 * 25; i < frame.length; i++) {
                if (cleared[i]) assertEquals(0, frame[i]);
                if (cross[i] == 0 && frame[i] == 0) cleared[i] = true;
            }
            if (t >= 4880) {
                for (int i = 13 * 25; i < frame.length; i++) assertEquals(cross[i], frame[i]);
            }
            if (t < Dream.DURATION_MS) assertFalse(Arrays.equals(frame, cross));
        }
    }

    @Test public void flamesBreakApartAndLeaveTheRightArmFirstAndTheTipLast() {
        int[] cross = DominicanCross.frame();
        int[] split = Dream.frame(4640, cross);
        int patches = 0;
        boolean burning = false;
        for (int i = 16 * 25; i < 17 * 25; i++) {
            boolean hot = split[i] != cross[i];
            if (hot && !burning) patches++;
            burning = hot;
        }
        assertTrue("The embers should separate into islands", patches >= 2);

        assertArrayEquals(new boolean[]{true, true, true}, burningAreas(4880, cross));
        assertArrayEquals(new boolean[]{true, true, false}, burningAreas(5680, cross));
        assertArrayEquals(new boolean[]{false, true, false}, burningAreas(6240, cross));
        assertArrayEquals(new boolean[]{false, false, false}, burningAreas(Dream.DURATION_MS, cross));
    }

    private static boolean[] burningAreas(int t, int[] cross) {
        int[] frame = Dream.frame(t, cross);
        boolean[] areas = new boolean[3];
        for (int i = 0; i < 13 * 25; i++) {
            int x = i % 25;
            if (frame[i] != cross[i]) areas[x < 9 ? 0 : x < 17 ? 1 : 2] = true;
        }
        return areas;
    }
}
