package io.github.msiciliag.cruzdominica;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Insets;
import android.os.Bundle;
import android.view.WindowInsets;
import android.widget.RadioGroup;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public final class MainActivity extends Activity {
    private ToyPlayer player;

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        findViewById(R.id.page).setOnApplyWindowInsetsListener((view, insets) -> {
            Insets safe = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, safe.bottom);
            return insets;
        });
        MatrixView preview = findViewById(R.id.preview);
        player = new ToyPlayer(this, frame -> {
            preview.display(frame);
            if (player.playing()) {
                preview.setContentDescription(getString(R.string.dream_description));
            } else if (player.showsClock()) {
                String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
                preview.setContentDescription(getString(R.string.preview_time, time));
            } else {
                preview.setContentDescription(getString(R.string.preview_label));
            }
        });
        RadioGroup mode = findViewById(R.id.mode);
        mode.check(player.showsClock() ? R.id.cross_clock : R.id.cross_only);
        mode.setOnCheckedChangeListener((group, id) -> player.setClock(id == R.id.cross_clock));
        preview.setOnClickListener(v -> player.play());
        preview.setOnLongClickListener(v -> {
            player.play();
            return true;
        });
        findViewById(R.id.demo).setOnClickListener(v -> player.play());
        findViewById(R.id.manage).setOnClickListener(v -> openToys());
        findViewById(R.id.always_on).setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle(R.string.always_title)
                .setMessage(R.string.always_steps)
                .setPositiveButton(android.R.string.ok, null)
                .show());
    }

    @Override protected void onStart() {
        super.onStart();
        player.start();
    }

    @Override protected void onStop() {
        player.stop();
        super.onStop();
    }

    private void openToys() {
        try {
            startActivity(new Intent().setClassName("com.nothing.thirdparty",
                    "com.nothing.thirdparty.matrix.toys.manager.ToysManagerActivity"));
        } catch (ActivityNotFoundException | SecurityException unavailable) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.manual_title)
                    .setMessage(R.string.manual)
                    .setPositiveButton(android.R.string.ok, null)
                    .show();
        }
    }
}
