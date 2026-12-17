package io.github.msiciliag.cruzdominica;

/** Row-major coordinates, viewed from the back of the Phone (3). */
final class DominicanCross {
    static final int SIZE = 25;
    static final int WHITE = 2047;
    static final int EDGE = 640;
    static final int JOIN = 1280;

    // Black halves stay off. Only their outside contour lights up (+).
    // White (#) is left on the top arm. Rotate clockwise for the other arms.
    private static final String[] ROWS = {
            "............o............",
            "...........#o+...........",
            ".......##.##..+.++.......",
            ".......#####..++.+.......",
            ".......#..##..+..+.......",
            "..........##..+..........",
            "..........##..+..........",
            "..+++.....##..+.....###..",
            "..+.......##..+......##..",
            "...+......##..+......#...",
            "..++++++++o#..o########..",
            ".+.........#o###########.",
            "oo.........o#o.........oo",
            ".###########o#.........+.",
            "..########o..#o++++++++..",
            "...#......+..##......+...",
            "..##......+..##.......+..",
            "..###.....+..##.....+++..",
            "..........+..##..........",
            "..........+..##..........",
            ".......+..+..##..#.......",
            ".......+.++..#####.......",
            ".......++.+..##.##.......",
            "...........+o#...........",
            "............o............"
    };

    static int[] frame() {
        return draw(ROWS, 0, 0);
    }

    static int[] draw(String[] rows, int left, int top) {
        int[] pixels = new int[SIZE * SIZE];
        for (int y = 0; y < rows.length; y++) {
            for (int x = 0; x < rows[y].length(); x++) {
                pixels[(y + top) * SIZE + x + left] = switch (rows[y].charAt(x)) {
                    case '.' -> 0;
                    case '#' -> WHITE;
                    case '+' -> EDGE;
                    case 'o' -> JOIN;
                    default -> throw new IllegalStateException("Unknown LED at " + x + ", " + y);
                };
            }
        }
        return pixels;
    }

    private DominicanCross() {}
}
