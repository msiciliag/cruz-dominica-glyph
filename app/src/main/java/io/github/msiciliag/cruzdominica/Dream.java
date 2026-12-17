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
        if (elapsedMs <= 0) return idle.clone();
        if (elapsedMs >= DURATION_MS) return CROSS.clone();
        double t = elapsedMs / 1000.0;
        double appear = smooth(t / .32);
        double radius = 6 + 4.5 * appear;
        double longitude = -78 + 107 * smooth(t / 3.2);
        double burn = smooth((t - 1.44) / 1.68);
        double spread = smooth((t - 3.0) / .88);
        double front = 28 - 32 * (t - 4.08) / 2.48;
        int[] pixels = new int[SIZE * SIZE];
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!Matrix.visible(x, y)) continue;
                int index = y * SIZE + x;
                double dx = x - 12;
                double edge = 27 - 32 * burn + 2.4 * Math.sin(dx * .83 + t * 5);
                double clear = smooth((edge - y + 2) / 4);
                double earth = clear == 0 ? 0 : globe(dx, 12 - y, radius, longitude) * clear;
                double flame = spread == 1 ? 0 : fire(dx, 22 - y + 2.8 * spread, t, spread);
                double glow = Math.max(earth, flame);
                if (spread > 0) {
                    // The entire disc catches fire, including the very first and last row.
                    double delay = (24 - y) * .017 + Math.abs(dx) * .019;
                    double fill = smooth((spread * 1.45 - delay) / .77);
                    glow += (embers(dx, 24 - y, t) - glow) * fill;
                }
                // Extinguish in place. The cross never moves and no ash can return below the front.
                double wave = .85 * Math.sin(dx * .78 - t * 3) + .65 * Math.cos(dx * .38 + t * 2);
                double distance = y - front + wave;
                double value = glow * (1 - smooth((distance + 3) / 4))
                        + CROSS[index] * smooth((distance + 1) / 4);
                pixels[index] = (int) Math.round((1 - appear) * idle[index] + appear * value);
            }
        }
        // Detached embers travel upwards, leaving the cross in the ash.
        for (int i = 0; i < 7; i++) {
            double age = (t - 1.98 - i * .17) / .77;
            if (age <= 0 || age >= 1) continue;
            int x = 12 + (i % 2 == 0 ? 1 : -1) * (int) Math.round(8 + 1.8 * Math.sin(i + age * 5));
            int y = (int) Math.round(14 - age * 12 - i * .58);
            if (Matrix.visible(x, y)) {
                int k = y * SIZE + x;
                pixels[k] = Math.max(pixels[k], (int) (1250 * Math.sin(Math.PI * age)));
            }
        }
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

    // Height h is measured upwards from the base. The tips sway more than the roots.
    private static double fire(double x, double h, double t, double spread) {
        if (h < 0 || t <= 1.2) return 0;
        double growth = smooth((t - 1.2) / 1.55);
        double phase = t * 8;
        double height = 3 + growth * (17 + 1.6 * Math.sin(phase)) + 15 * spread;
        double radius = 1.7 + 7.9 * smooth((t - 1.2) / 1.28) + 7 * spread;
        double base = radius * Math.sqrt(Math.max(0, 1 - Math.pow((h - radius) / radius, 2)));
        double body = Math.min(base, radius * (1.42 - 1.7 * h / height)) - Math.abs(x);
        double tip = tongue(x, h, height, 0, .63 * radius, phase);
        double left = tongue(x, h, height * .77, -.67 * radius, .43 * radius, phase + 2);
        double right = tongue(x, h, height * .69, .65 * radius, .44 * radius, phase - 1.8);
        double shape = Math.max(body, Math.max(tip, Math.max(left, right)));
        shape = Math.min(shape, h - .057 * x * x);
        double outer = smooth(shape + .65);
        if (outer == 0) return 0;
        double hollow = smooth(tongue(x, h, height * .68, 0, radius * .54, phase + 1) + .5);
        double core = smooth(tongue(x, h, height * .42, 0, radius * .27, phase + 4) + .5);
        double light = 1480 + 490 * Math.cos(.7 * x - phase + h * .53);
        return outer * Math.max(light * (1 - .93 * hollow), WHITE * core);
    }

    private static double embers(double x, double h, double t) {
        // Hot filaments drift upwards at slightly different speeds.
        double bend = x + 1.6 * Math.sin(.34 * h - 4.7 * t + x * .26)
                + .65 * Math.sin(.79 * h - 8 * t);
        double heat = .49 + .26 * Math.sin(.81 * bend + .22 * h - 2.9 * t)
                + .19 * Math.cos(1.23 * bend - .45 * h + 5.3 * t)
                + .12 * Math.sin(.33 * x + .56 * h - 7 * t);
        return 125 + 1820 * smooth(heat);
    }

    private static double tongue(double x, double h, double height, double offset, double width, double phase) {
        double u = h / height;
        double centre = offset + u * width * .54 * Math.sin(phase - u * 5);
        return Math.min(height - h, width * (1 - Math.pow(u, 1.5)) - Math.abs(x - centre));
    }

    private static double smooth(double value) {
        double x = Math.max(0, Math.min(1, value));
        return x * x * (3 - 2 * x);
    }

    private Dream() {}
}
