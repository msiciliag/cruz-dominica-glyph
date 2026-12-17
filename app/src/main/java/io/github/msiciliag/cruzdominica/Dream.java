package io.github.msiciliag.cruzdominica;

import static io.github.msiciliag.cruzdominica.DominicanCross.*;

/** The globe, fire and final cross are drawn directly on the 489 LEDs. */
final class Dream {
    static final int FRAME_MS = 80;
    static final int DURATION_MS = 6560;
    private static final int[] CROSS = DominicanCross.frame();

    // Simplified coastlines in (longitude, latitude). Only the visible hemisphere is sampled.
    private static final int[][] LAND = {
            {-169,66, -148,70, -130,69, -115,74, -98,69, -83,73, -77,62, -94,58,
             -82,51, -65,60, -55,48, -73,41, -80,31, -81,25, -86,31, -95,29,
             -96,18, -87,22, -79,8, -84,9, -94,16, -106,20, -116,31, -125,44,
             -129,54, -143,60, -165,55, -158,62},
            {-75,76, -58,83, -23,82, -19,71, -44,59, -58,64, -57,74},
            {-81,8, -73,12, -60,9, -51,4, -48,-1, -35,-6, -40,-19, -51,-26,
             -56,-37, -64,-42, -67,-55, -74,-51, -72,-31, -70,-19, -81,-6},
            {-17,15, -12,29, 0,36, 12,37, 20,32, 32,31, 43,12, 51,12, 42,0,
             40,-11, 33,-20, 33,-27, 21,-35, 15,-29, 11,-17, 13,-5, 9,5,
             -5,5, -12,8},
            {48,-13, 51,-15, 47,-26, 44,-22},
            {-9,36, -10,44, -3,44, -5,49, 8,54, 15,53, 26,61, 20,68, 11,56,
             5,60, 16,68, 33,72, 48,66, 70,72, 95,77, 117,72, 142,71, 174,65,
             159,52, 138,54, 126,39, 121,23, 106,21, 107,10, 98,16, 92,22,
             84,18, 78,7, 68,24, 57,27, 49,31, 56,21, 44,13, 35,31, 29,37,
             40,42, 30,46, 22,40, 16,45, 16,37, 9,44, 2,42},
            {-8,51, -5,59, 0,51},
            {-25,64, -14,67, -14,64}
    };

    static int[] frame(int elapsedMs, int[] idle) {
        if (elapsedMs >= DURATION_MS) return CROSS.clone();
        int tick = elapsedMs / FRAME_MS;
        // A short dip in brightness separates the symbols without a double exposure.
        if (tick < 2) {
            int[] intro = idle.clone();
            if (tick == 1) {
                for (int i = 0; i < intro.length; i++) intro[i] /= 4;
            }
            return intro;
        }
        double radius = tick == 2 ? 8 : tick == 3 ? 9.5 : 10.5;
        double longitude = -78 + 107 * smooth(tick / 40.0);
        int[] pixels = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!Matrix.visible(x, y)) continue;
                int index = y * SIZE + x;
                int earth = PixelFire.needsGlobe(x, y, tick)
                        ? (int) Math.round(globe(x - 12, 12 - y, radius, longitude)) : 0;
                pixels[index] = PixelFire.pixel(x, y, tick, earth);
            }
        }
        Embers.draw(pixels, CROSS, tick);
        return pixels;
    }

    private static double globe(double x, double y, double radius, double longitude) {
        double r = Math.hypot(x, y);
        if (r > radius + .46) return 0;
        double rim = 1340 * smooth(1.05 - Math.abs(r - radius + .52));
        if (r >= radius) return rim;

        // Inverse orthographic projection with the north pole tipped towards us.
        double z = Math.sqrt(radius * radius - r * r);
        double lat = Math.toDegrees(Math.asin((y * .98480775 + z * .17364818) / radius));
        double lon = longitude + Math.toDegrees(Math.atan2(x, z * .98480775 - y * .17364818));
        double sunlight = Math.max(0, (.83 * z + .37 * y - .41 * x) / radius);
        double surface = isLand(lon, lat) ? 870 + 1170 * sunlight : 33 + 85 * sunlight;
        return Math.max(rim, surface);
    }

    private static boolean isLand(double x, double y) {
        for (int[] coast : LAND) {
            boolean inside = false;
            for (int i = 0, j = coast.length - 2; i < coast.length; j = i, i += 2) {
                int y1 = coast[i + 1], y2 = coast[j + 1];
                if ((y1 > y) != (y2 > y)
                        && x < coast[i] + (y - y1) * (coast[j] - coast[i]) / (y2 - y1)) {
                    inside = !inside;
                }
            }
            if (inside) return true;
        }
        return false;
    }

    private static double smooth(double value) {
        double x = Math.max(0, Math.min(1, value));
        return x * x * (3 - 2 * x);
    }

    private Dream() {}
}
