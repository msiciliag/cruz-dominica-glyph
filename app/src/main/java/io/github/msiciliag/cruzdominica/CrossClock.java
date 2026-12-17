package io.github.msiciliag.cruzdominica;

import java.time.LocalTime;

import static io.github.msiciliag.cruzdominica.DominicanCross.*;

/** A separate, hand-drawn 17×17 cross leaves room for a 24-hour clock. */
final class CrossClock {
    private static final String[] SMALL = {
            "........o........",
            ".......#o+.......",
            ".....###.+++.....",
            ".....#.#.+.+.....",
            ".......#.+.......",
            "..++...#.+...##..",
            "..+....#.+....#..",
            ".+++++++o+######.",
            "oo.....o#o.....oo",
            ".######+o+++++++.",
            "..#....+.#....+..",
            "..##...+.#...++..",
            ".......+.#.......",
            ".....+.+.#.#.....",
            ".....+++.###.....",
            ".......+o#.......",
            "........o........"
    };

    // Five rows per digit, three bits per row. The colon is steady.
    private static final int[][] DIGITS = {
            {7, 5, 5, 5, 7}, {2, 6, 2, 2, 7}, {7, 1, 7, 4, 7}, {7, 1, 7, 1, 7},
            {5, 5, 7, 1, 1}, {7, 4, 7, 1, 7}, {7, 4, 7, 5, 7}, {7, 1, 1, 1, 1},
            {7, 5, 7, 5, 7}, {7, 5, 7, 1, 7}
    };

    static int[] frame(LocalTime time) {
        int[] pixels = DominicanCross.draw(SMALL, 4, 0);
        digit(pixels, 4, time.getHour() / 10);
        digit(pixels, 8, time.getHour() % 10);
        pixels[18 * SIZE + 12] = pixels[20 * SIZE + 12] = JOIN;
        digit(pixels, 14, time.getMinute() / 10);
        digit(pixels, 18, time.getMinute() % 10);
        return pixels;
    }

    private static void digit(int[] pixels, int left, int number) {
        for (int y = 0; y < 5; y++) {
            for (int x = 0; x < 3; x++) {
                if ((DIGITS[number][y] & (4 >> x)) != 0) {
                    pixels[(17 + y) * SIZE + left + x] = WHITE;
                }
            }
        }
    }

    private CrossClock() {}
}
