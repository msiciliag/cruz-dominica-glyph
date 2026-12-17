package io.github.msiciliag.cruzdominica;

import android.app.Instrumentation;
import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;

public class ToyPlayerTest {
    private final Instrumentation runner = InstrumentationRegistry.getInstrumentation();
    private final Context app = runner.getTargetContext();

    @Test public void animationIgnoresAodAndRepeatedPressThenRestoresClock() throws Exception {
        List<int[]> sent = new ArrayList<>();
        int[] cross = DominicanCross.frame();
        CountDownLatch returned = new CountDownLatch(1);
        ToyPlayer player = new ToyPlayer(app, frame -> {
            if (!sent.isEmpty() && Arrays.equals(sent.get(sent.size() - 1), cross)
                    && !Arrays.equals(frame, cross)) returned.countDown();
            sent.add(frame);
        });
        boolean original = player.showsClock();
        LocalTime before = LocalTime.now();
        try {
            runner.runOnMainSync(() -> {
                player.setClock(true);
                player.start();
                player.play();
                int count = sent.size();
                player.refresh();
                player.play();
                assertEquals(count, sent.size());
            });
            assertTrue(returned.await(12, TimeUnit.SECONDS));
            runner.runOnMainSync(player::stop);
            assertTrue("Missing animation", sent.size() > 25);
            int[] last = sent.get(sent.size() - 1);
            assertTrue(Arrays.equals(last, CrossClock.frame(LocalTime.now()))
                    || Arrays.equals(last, CrossClock.frame(before)));
            assertTrue(sent.stream().anyMatch(frame -> Arrays.stream(frame).filter(v -> v > 0).count() == 489));
        } finally {
            runner.runOnMainSync(() -> {
                player.stop();
                player.setClock(original);
            });
        }
    }

    @Test public void previewToggleRestoresTheCrossAndCancelsEveryPendingFrame() throws Exception {
        List<int[]> sent = new ArrayList<>();
        ToyPlayer player = new ToyPlayer(app, sent::add);
        boolean original = player.showsClock();
        try {
            runner.runOnMainSync(() -> {
                player.setClock(false);
                player.start();
                player.togglePreview();
                assertTrue(player.playing());
                player.togglePreview();
                assertFalse(player.playing());
                assertArrayEquals(DominicanCross.frame(), sent.get(sent.size() - 1));
            });
            int count = sent.size();
            Thread.sleep(Dream.FRAME_MS * 3L);
            runner.runOnMainSync(() -> assertEquals(count, sent.size()));
        } finally {
            runner.runOnMainSync(() -> {
                player.stop();
                player.setClock(original);
            });
        }
    }

    @Test public void stoppingCancelsPendingFramesAndModePersists() throws Exception {
        AtomicInteger writes = new AtomicInteger();
        ToyPlayer first = new ToyPlayer(app, frame -> writes.incrementAndGet());
        boolean original = first.showsClock();
        try {
            runner.runOnMainSync(() -> {
                first.start();
                first.play();
                first.setClock(!original);
                first.stop();
                first.refresh();
                first.play();
            });
            int count = writes.get();
            Thread.sleep(Dream.FRAME_MS * 3L);
            assertEquals(count, writes.get());
            assertEquals(!original, new ToyPlayer(app, frame -> {}).showsClock());
        } finally {
            runner.runOnMainSync(() -> {
                first.stop();
                first.setClock(original);
            });
        }
    }
}
