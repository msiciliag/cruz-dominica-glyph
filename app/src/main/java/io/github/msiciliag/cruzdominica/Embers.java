package io.github.msiciliag.cruzdominica;

import static io.github.msiciliag.cruzdominica.DominicanCross.SIZE;
import static io.github.msiciliag.cruzdominica.DominicanCross.WHITE;
import static io.github.msiciliag.cruzdominica.PixelFire.ASH;
import static io.github.msiciliag.cruzdominica.PixelFire.COAL;

/** The main fire breaks into smaller flames clinging to the arms of the cross. */
final class Embers {
    static final int START = 51;

    // How long the fire holds each LED, in ticks (hex). The colder gaps split the
    // fire into uneven patches, starting at the foot and curling around both arms.
    private static final String[] HEAT = {
            ".........6789987.........",
            ".......56899aa9987.......",
            ".....66679aabbb99877.....",
            "....778879abccba98777....",
            "...78999899acdcba98776...",
            "..7899a9989abcbba988876..",
            "..899aba9889abbaa878886..",
            ".899abba98789aaa98778875.",
            ".89aabba9877888986667775.",
            "789abcba98767889876687654",
            "789abbaa98767899876788765",
            "89aaaabaa9767899876788765",
            "89abaaa998867898876788754",
            "89aaa99898767888765677654",
            "7899988798766777654566543",
            "778888779a976655554555433",
            ".67887679aa8765566654332.",
            ".56787678998754567654432.",
            "..467766788876346665433..",
            "..356665678875345643322..",
            "...3555436776433454322...",
            "....34433356543234432....",
            ".....332234553322332.....",
            ".......22234322111.......",
            ".........1122111........."
    };

    // Each entry picks a smaller flame as the fuel runs out.
    private static final int[] SIZES = {0, 0, 0, 0, 1, 1, 2, 2, 2, 3, 3, 4, 4};

    // x, y, first tick, horizontal drift. The last sparks drift away from the top.
    private static final int[][] SPARKS = {
            {9, 16, 7, -1}, {6, 13, 9, -1}, {20, 8, 14, -1},
            {5, 7, 18, 1}, {13, 8, 21, -1},
            {13, 6, 25, 1}
    };

    static void draw(int[] frame, int[] cross, int tick) {
        int t = tick - START;
        if (t <= 0) return;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int i = y * SIZE + x;
                int heat = Character.digit(HEAT[y].charAt(x), 16) - t;
                if (heat <= 0) frame[i] = cross[i];
                else if (heat <= 2) frame[i] = cross[i] > 0 ? COAL : ASH;
                else if (heat <= Math.min(5, t + 1)) frame[i] = frame[i] == WHITE ? COAL : ASH;
            }
        }
        if (t < 3) return;
        int pose = (tick - PixelFire.START) / 2;
        // The right arm dies down first. The central tip burns longest.
        tongue(frame, t, 5, 11, 15, pose + 2, 5);
        tongue(frame, t, 13, 12, 17, pose + 1, 1);
        tongue(frame, t, 19, 10, 11, pose, 5);
        for (int[] spark : SPARKS) {
            int age = t - spark[2];
            if (age < 0 || age >= 6) continue;
            int x = spark[0] + spark[3] * (age / 2);
            int y = spark[1] - age;
            if (Matrix.visible(x, y)) {
                int i = y * SIZE + x;
                frame[i] = Math.max(frame[i], age < 3 ? WHITE : age < 5 ? COAL : ASH);
            }
        }
    }

    private static void tongue(int[] frame, int t, int cx, int base, int lift, int pose, int initial) {
        int age = Math.max(0, t - lift);
        int stage = initial + age + (age == 0 ? 1 - pose % 2 : 0);
        if (stage >= SIZES.length) return;
        String[] flame = PixelFire.tongue(SIZES[stage], pose);
        int width = flame[0].length();
        int bottom = base - age * 4 / 5;
        for (int v = 0; v < flame.length; v++) {
            int y = bottom - flame.length + 1 + v;
            for (int u = 0; u < width; u++) {
                int x = cx + u - width / 2;
                if (!Matrix.visible(x, y)) continue;
                int i = y * SIZE + x;
                char pixel = flame[v].charAt(pose % 6 >= 3 ? width - 1 - u : u);
                if (pixel == '.') {
                    if (t >= 5 && age < 6 && y < bottom && frame[i] > 0) frame[i] = ASH;
                } else if (t < 4 && frame[i] != WHITE) {
                    frame[i] = COAL;
                } else if (age >= 7) {
                    frame[i] = pixel == '#' ? COAL : ASH;
                } else {
                    frame[i] = pixel == '#' ? WHITE : COAL;
                }
            }
        }
    }

    private Embers() {}
}
