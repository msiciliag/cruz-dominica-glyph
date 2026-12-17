package io.github.msiciliag.cruzdominica;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.pm.PackageManager;
import android.content.pm.ServiceInfo;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;

import androidx.test.platform.app.InstrumentationRegistry;

import com.nothing.ketchum.GlyphToy;

import org.junit.Test;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.*;

public class GlyphToyTest {
    private final Context app = InstrumentationRegistry.getInstrumentation().getTargetContext();
    private final Intent toy = new Intent("com.nothing.glyph.TOY").setPackage(app.getPackageName());

    @Test public void discoversToyWithAodAndMatchingPreview() {
        PackageManager pm = app.getPackageManager();
        ServiceInfo info = pm.resolveService(toy, PackageManager.ResolveInfoFlags.of(
                PackageManager.GET_META_DATA)).serviceInfo;
        assertEquals(CrossToyService.class.getName(), info.name);
        assertTrue(info.exported);
        assertEquals(R.string.app_name, info.metaData.getInt("com.nothing.glyph.toy.name"));
        assertEquals(1, info.metaData.getInt("com.nothing.glyph.toy.aod_support"));
        assertEquals(1, info.metaData.getInt("com.nothing.glyph.toy.longpress"));
        int image = info.metaData.getInt("com.nothing.glyph.toy.image");
        Bitmap preview = BitmapFactory.decodeResource(app.getResources(), image);
        assertEquals(512, preview.getWidth());
        assertEquals(512, preview.getHeight());
        int[] frame = DominicanCross.frame();
        for (int i = 0; i < frame.length; i++) {
            int x = Math.round(42.525f + (i % 25) * 17.79f);
            int y = Math.round(42.525f + (i / 25) * 17.79f);
            int level = Color.red(preview.getPixel(x, y));
            assertEquals("LED " + i, frame[i] > 0, level > 28);
            assertEquals("White " + i, frame[i] == 2047, level == 255);
        }
    }

    @Test public void canBindRefreshAndUnbindWithoutHardware() throws Exception {
        ArrayBlockingQueue<IBinder> connections = new ArrayBlockingQueue<>(1);
        ServiceConnection connection = new ServiceConnection() {
            @Override public void onServiceConnected(ComponentName name, IBinder binder) {
                connections.offer(binder);
            }
            @Override public void onServiceDisconnected(ComponentName name) {}
        };
        assertTrue(app.bindService(toy, connection, Context.BIND_AUTO_CREATE));
        try {
            IBinder service = connections.poll(5, TimeUnit.SECONDS);
            assertNotNull(service);
            Messenger channel = new Messenger(service);
            for (String event : new String[]{GlyphToy.EVENT_CHANGE, GlyphToy.EVENT_AOD}) {
                Message message = Message.obtain(null, GlyphToy.MSG_GLYPH_TOY);
                message.getData().putString(GlyphToy.MSG_GLYPH_TOY_DATA, event);
                channel.send(message);
            }
            InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        } finally {
            app.unbindService(connection);
        }
    }
}
