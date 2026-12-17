package io.github.msiciliag.cruzdominica;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.time.LocalTime;
import javax.imageio.ImageIO;

/** Generate the settings thumbnail from the same raw intensities as the toy. */
public final class Preview {
    public static void main(String[] args) throws Exception {
        int[] frame = DominicanCross.frame();
        ImageIO.write(render(frame, false), "png", new File(args[0], "cross.png"));
        ImageIO.write(render(frame, true), "png", new File(args[0], "mark.png"));
        if (args.length > 1) {
            int[] clock = CrossClock.frame(LocalTime.of(19, 47));
            ImageIO.write(render(clock, false), "png", new File(args[1], "clock.png"));
            int index = 0;
            for (int t = -800; t <= Dream.DURATION_MS; t += Dream.FRAME_MS) {
                int[] scene = Dream.frame(t, frame);
                ImageIO.write(render(scene, false), "png", new File(args[1], "scene" + index++ + ".png"));
            }
        }
    }

    private static BufferedImage render(int[] frame, boolean icon) {
        BufferedImage image = new BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (!icon) {
            g.setColor(Color.BLACK);
            g.fillOval(0, 0, 512, 512);
        }
        double led = 13.05;
        double pitch = (440 - led) / 24;
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                int value = frame[25 * y + x];
                if (!Matrix.visible(x, y)) {
                    if (value != 0) throw new IllegalStateException("LED outside circle");
                    continue;
                }
                if (icon && value == 0) continue;
                int level = Matrix.grey(value);
                g.setColor(icon ? new Color(255, 255, 255, level) : new Color(level, level, level));
                g.fill(new Rectangle2D.Double(36 + x * pitch, 36 + y * pitch, led, led));
            }
        }
        g.dispose();
        return image;
    }
}
