package io.github.msiciliag.cruzdominica;

import java.util.Arrays;

import static io.github.msiciliag.cruzdominica.DominicanCross.WHITE;
import static io.github.msiciliag.cruzdominica.DominicanCross.SIZE;

/** Hand-drawn flames on the LED grid. No interpolation between poses or light levels. */
final class PixelFire {
    static final int START = 16;
    private static final int SPREAD = 38;
    private static final int[] KINDLING = {4, 3, 3, 2, 2, 1};
    static final int ASH = 96;
    static final int COAL = 640;

    // 21 x 22. # = flame, + = embers. Mirror halfway through to let the tips sway.
    private static final String[][] FLAMES = {
        {
            "..........#..........",
            ".........##..........",
            "........###..........",
            ".......####..........",
            ".......#####.........",
            ".......#####.........",
            "...#...######....#...",
            "...##...######..##...",
            "...##...###.##..##...",
            "..####.###..###.###..",
            "..#######...#######..",
            ".#######....#######..",
            ".######.....#######..",
            "######.......#######.",
            "####...#......######.",
            "####..##......######.",
            "+###..###...#..#####+",
            ".###.####..##..####+.",
            ".+##.########..###+..",
            "..+##########.###+...",
            "...++##########++....",
            ".....++++++++++......"
        },
        {
            ".........#...........",
            ".........##..........",
            ".........###.........",
            "..........###........",
            "..........###........",
            "....#....#####.......",
            "....#...######.......",
            "...##..#######.......",
            "..###..###.###...#...",
            "..####.###..###.##...",
            "..########..###.##...",
            "...######...######...",
            ".#######....#######..",
            ".######..#...######..",
            ".####....#....######.",
            "####....##.....#####.",
            "####...####....#####.",
            "+###...####..#..###+.",
            ".+###.#####..#..##+..",
            "..+##.########.##+...",
            "...++##########++....",
            ".....++++++++++......"
        },
        {
            ".....................",
            "...........#.........",
            "..........##.........",
            ".........####........",
            "........#####........",
            "........#####....#...",
            "........######...##..",
            ".......#######..###..",
            "...#...####.##..###..",
            "...#..####..##.####..",
            "..###.###...#######..",
            ".########...########.",
            ".#######...#.#######.",
            ".######...##..######.",
            ".####.....##....####.",
            ".####....####...####.",
            ".####...#####...####.",
            ".+###..######..####+.",
            "..+###.#######.###+..",
            "...+##.##########+...",
            "....++#########++....",
            "......+++++++++......"
        }
    };
    // Four sizes drawn separately to keep the little tongues crisp as they lift off.
    private static final String[][][] TONGUES = {
        {
            {"....#..", "...##..", "...##..", "...##..", "#.####.", "#.####.", "####.##", "###..##", "##.#.##", "##.#.##", ".####+.", ".+##+..", "..++..."},
            {"...#...", "..##...", "..##...", "..###.#", "..###.#", ".######", ".##.###", "###..##", "##..###", "##.#.##", ".#####.", "..+##+.", "...++.."},
            {"..#....", "..##...", "...##..", "#..##..", "##.###.", "######.", "###.###", ".##..##", ".#.#.##", "##.#.##", ".#####.", ".+###+.", "..+++.."}
        },
        {
            {"....#..", "...##..", "...##..", "#.###..", "####.##", "###..##", "##..###", "##.#.##", ".#####.", "..+++.."},
            {"...#...", "..##...", "..##..#", "..###.#", ".######", ".##..##", "###..##", "##.#.#.", ".#####.", "..+++.."},
            {"..#....", "..##...", "#..##..", "##.##..", "######.", ".##.###", ".##..##", ".#.#.##", ".#####.", "..+++.."}
        },
        {
            {"...#.", "..##.", "#.##.", "####.", "##.##", "##.##", ".###.", "..+.."},
            {"..#..", ".##..", ".##.#", ".####", "##.##", "##.##", ".###.", ".++.."},
            {".#...", ".##..", "#.##.", "####.", "##.##", ".#.##", ".###.", "..++."}
        },
        {
            {"..#", ".##", "##.", "###", ".+."},
            {".#.", ".##", "###", "##.", ".+."},
            {"#..", "##.", "###", ".##", ".+."}
        },
        {{"#", "+"}, {"#", "+"}, {"#", "+"}}
    };

    static String[] tongue(int size, int pose) {
        return TONGUES[size][pose % 3];
    }

    private static final int[] NOTCH = {
            0, 0, 1, 1, 1, -1, -1, -2, -2, 0, 0, 2, 2, 1, 1, -1, -1, -1, 1, 1, 0, 0, -2, -2, 0
    };

    private static final int[] IGNITION = ignitionTimes();

    // A pixel catches fire on contact with a tongue or a burning neighbour. Precompute
    // this once so skipping a frame on a busy phone cannot change the path of the fire.
    private static int[] ignitionTimes() {
        int[] times = new int[SIZE * SIZE];
        Arrays.fill(times, Integer.MAX_VALUE);
        for (int tick = START; tick <= SPREAD; tick++) {
            for (int y = 0; y < SIZE; y++) {
                for (int x = 0; x < SIZE; x++) {
                    int i = y * SIZE + x;
                    if (times[i] <= tick || !Matrix.visible(x, y)) continue;
                    if (body(x, y, tick, 0) != 0
                            || (x > 0 && times[i - 1] < tick)
                            || (x < SIZE - 1 && times[i + 1] < tick)
                            || (y > 0 && times[i - SIZE] < tick)
                            || (y < SIZE - 1 && times[i + SIZE] < tick)
                            || (x > 0 && y < SIZE - 1 && times[i + SIZE - 1] < tick)
                            || (x < SIZE - 1 && y < SIZE - 1 && times[i + SIZE + 1] < tick)) {
                        times[i] = tick;
                    }
                }
            }
        }
        return times;
    }

    static boolean needsGlobe(int x, int y, int tick) {
        return tick - IGNITION[y * SIZE + x] < 5;
    }

    static int pixel(int x, int y, int tick, int earth) {
        if (tick < START) return earth;

        int pose = (tick - START) / 2;
        int spread = Math.max(0, Math.min(10, tick - SPREAD));
        // Keep the continents distinct from the white, burning foreground.
        int light = Math.min(earth, tick < 21 ? 1280 : COAL);
        int age = tick - IGNITION[y * SIZE + x];
        if (earth > 0 && age >= 0) {
            light = age == 0 ? COAL : ASH;
        }
        if (spread > 0) {
            // Two smaller tongues climb into the corners and the coals cover the entire disc.
            int rise = 3 * spread;
            if (y >= 27 - rise + NOTCH[x]) light = ASH;
            int side = x < 12 ? 0 : 24;
            if (sprite(x - side + 10, y - 27 + rise, pose + (side == 0 ? 2 : 4)) != '.') {
                light = COAL;
            }
        }

        int flame = body(x, y, tick, spread);
        if (flame != 0) return flame;

        // Isolated square sparks jump two rows at a time.
        if (spread < 10 && tick >= 23) {
            int left = (pose + 2) % 6;
            int right = (pose + 5) % 6;
            if ((x == 3 + left / 2 && y == 13 - 2 * left)
                    || (x == 21 - right / 2 && y == 13 - 2 * right)) {
                return WHITE;
            }
        }
        return light;
    }

    private static int body(int x, int y, int tick, int spread) {
        if (tick < START + KINDLING.length) {
            int age = tick - START;
            String[] flame = tongue(KINDLING[age], age / 2);
            int u = x - 12 + flame[0].length() / 2;
            int v = y - 22 + flame.length - 1;
            if (v < 0 || v >= flame.length || u < 0 || u >= flame[0].length()) return 0;
            char mark = flame[v].charAt(u);
            return mark == '#' ? WHITE : mark == '+' ? COAL : 0;
        }
        // Grow on whole pixels only, keeping the base in place.
        int stretch = spread / 3;
        int height = Math.min(22, 4 + (tick - START) * 3 / 2) + stretch;
        int halfWidth = (height - 1) / 2;
        // After the tip reaches row zero, expand only towards the bottom.
        int h = 22 + Math.max(0, stretch - 1) - y;
        int dx = x - 12;
        if (h < 0 || h >= height || Math.abs(dx) > halfWidth) return 0;
        int u = 10 + Integer.signum(dx) * ((Math.abs(dx) * 10 + halfWidth / 2) / halfWidth);
        int v = 21 - (h * 21 + (height - 1) / 2) / (height - 1);
        char fire = sprite(u, v, (tick - START) / 2);
        return fire == '#' ? WHITE : fire == '+' ? COAL : 0;
    }

    private static char sprite(int u, int v, int pose) {
        if (v < 0 || v >= 22 || u < 0 || u >= 21) return '.';
        int p = pose % 6;
        boolean mirror = p >= 2 && p <= 4;
        return FLAMES[p % 3][v].charAt(mirror ? 20 - u : u);
    }

    private PixelFire() {}
}
