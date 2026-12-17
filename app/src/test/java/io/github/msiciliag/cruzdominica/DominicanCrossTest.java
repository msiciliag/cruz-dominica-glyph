package io.github.msiciliag.cruzdominica;

import org.junit.Test;

import static org.junit.Assert.*;

public class DominicanCrossTest {
    private final int[] pixels = DominicanCross.frame();

    private int led(int x, int y) {
        return pixels[y * 25 + x];
    }

    @Test public void fitsThe489PhysicalLeds() {
        int[] widths = {7, 11, 15, 17, 19, 21, 21, 23, 23, 25, 25, 25, 25};
        assertEquals(625, pixels.length);
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                int value = led(x, y);
                assertTrue(value >= 0 && value <= 2047);
                if (Math.abs(x - 12) > widths[Math.min(y, 24 - y)] / 2) {
                    assertEquals(0, value);
                }
            }
        }
    }

    @Test public void whiteIsOnTheLeftAtTheTopAndRotatesEveryQuarterTurn() {
        for (int y = 5; y <= 9; y++) {
            assertEquals(2047, led(10, y));
            assertEquals(2047, led(11, y));
            assertEquals(0, led(12, y));
            assertEquals(0, led(13, y));
            assertTrue(led(14, y) > 0 && led(14, y) < 2047);
        }
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                assertEquals(led(x, y), led(24 - y, x));
            }
        }
    }

    @Test public void leavesTheDiagonalsOpenBetweenTheLilies() {
        assertTrue(led(7, 4) > 0 && led(4, 7) > 0);
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                int dx = Math.abs(x - 12);
                int dy = Math.abs(y - 12);
                if (Math.min(dx, dy) > 2 && Math.abs(dx - dy) < 3) {
                    assertEquals(0, led(x, y));
                }
            }
        }
    }

    @Test public void eachRefreshRestoresTheSameStaticFrame() {
        int[] copy = DominicanCross.frame();
        copy[12 * 25 + 12] = 0;
        assertEquals(2047, pixels[12 * 25 + 12]);
        assertArrayEquals(pixels, DominicanCross.frame());
    }
}
