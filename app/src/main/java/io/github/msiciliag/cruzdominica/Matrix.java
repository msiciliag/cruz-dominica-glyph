package io.github.msiciliag.cruzdominica;

/** Physical LED mask and approximate perceived brightness for the preview. */
final class Matrix {
    private static final int[] WIDTHS = {7, 11, 15, 17, 19, 21, 21, 23, 23, 25, 25, 25, 25};

    static boolean visible(int x, int y) {
        return x >= 0 && x < 25 && y >= 0 && y < 25
                && Math.abs(x - 12) <= WIDTHS[Math.min(y, 24 - y)] / 2;
    }

    static int grey(int value) {
        return Math.max(28, (int) Math.round(255 * Math.pow(value / 2047.0, 1 / 2.2)));
    }

    private Matrix() {}
}
