package io.github.msiciliag.cruzdominica;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/** Draw the actual raw LED frame at the available screen resolution. */
public final class MatrixView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] pixels = DominicanCross.frame();

    public MatrixView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    void display(int[] frame) {
        pixels = frame;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        canvas.translate((getWidth() - size) / 2, (getHeight() - size) / 2);
        canvas.scale(size / 512, size / 512);
        paint.setColor(Color.BLACK);
        canvas.drawCircle(256, 256, 256, paint);
        float led = 13.05f;
        float pitch = (440 - led) / 24;
        for (int y = 0; y < 25; y++) {
            for (int x = 0; x < 25; x++) {
                if (!Matrix.visible(x, y)) continue;
                int level = Matrix.grey(pixels[25 * y + x]);
                paint.setColor(Color.rgb(level, level, level));
                float left = 36 + x * pitch;
                float top = 36 + y * pitch;
                canvas.drawRect(left, top, left + led, top + led, paint);
            }
        }
    }
}
