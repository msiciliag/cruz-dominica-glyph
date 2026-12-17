package io.github.msiciliag.cruzdominica;

import android.app.Service;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Message;
import android.os.Messenger;
import android.util.Log;

import com.nothing.ketchum.Common;
import com.nothing.ketchum.Glyph;
import com.nothing.ketchum.GlyphException;
import com.nothing.ketchum.GlyphMatrixManager;
import com.nothing.ketchum.GlyphToy;

/** The system controls selection, long presses and always-on display refreshes. */
public final class CrossToyService extends Service implements GlyphMatrixManager.Callback {
    private static final String TAG = "CruzDominica";
    private final Messenger messages = new Messenger(new Handler(Looper.getMainLooper(), this::handle));
    private GlyphMatrixManager matrix;
    private boolean registered;
    private boolean pendingPress;
    private ToyPlayer player;

    @Override public void onCreate() {
        super.onCreate();
        player = new ToyPlayer(this, this::display);
    }

    @Override public IBinder onBind(Intent intent) {
        if (matrix == null && Common.getDeviceMatrixLength() == DominicanCross.SIZE) {
            try {
                matrix = GlyphMatrixManager.getInstance(getApplicationContext());
                if (matrix != null) matrix.init(this);
            } catch (RuntimeException error) {
                Log.w(TAG, "Cannot connect to Glyph Matrix", error);
                release();
            }
        }
        return messages.getBinder();
    }

    @Override public void onServiceConnected(ComponentName name) {
        if (matrix == null) return;
        try {
            registered = matrix.register(Glyph.DEVICE_23112);
            if (registered) {
                player.start();
                if (pendingPress) player.play();
            }
            pendingPress = false;
        } catch (RuntimeException error) {
            Log.w(TAG, "Cannot register Phone (3)", error);
        }
    }

    @Override public void onServiceDisconnected(ComponentName name) {
        registered = false;
        player.stop();
    }

    private boolean handle(Message message) {
        if (message.what != GlyphToy.MSG_GLYPH_TOY) return false;
        String event = message.getData().getString(GlyphToy.MSG_GLYPH_TOY_DATA);
        if (GlyphToy.EVENT_CHANGE.equals(event)) {
            if (registered) player.play();
            else if (matrix != null) pendingPress = true;
        } else if (GlyphToy.EVENT_AOD.equals(event)) {
            player.refresh();
        }
        return true;
    }

    private void display(int[] frame) {
        if (!registered) return;
        try {
            matrix.setMatrixFrame(frame);
        } catch (GlyphException | RuntimeException error) {
            Log.w(TAG, "Cannot display cross", error);
        }
    }

    @Override public boolean onUnbind(Intent intent) {
        release();
        return false;
    }

    @Override public void onDestroy() {
        release();
        super.onDestroy();
    }

    private void release() {
        pendingPress = false;
        player.stop();
        if (matrix == null) return;
        GlyphMatrixManager old = matrix;
        matrix = null;
        boolean wasRegistered = registered;
        registered = false;
        try {
            if (wasRegistered) old.turnOff();
        } catch (RuntimeException error) {
            Log.w(TAG, "Cannot turn off Glyph Matrix", error);
        }
        try {
            old.unInit();
        } catch (RuntimeException error) {
            Log.w(TAG, "Cannot disconnect Glyph Matrix", error);
        }
    }
}
