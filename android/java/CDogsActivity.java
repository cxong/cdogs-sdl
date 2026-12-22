package io.github.craftmaker.cdogs;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.widget.FrameLayout;
import android.widget.TextView;

import org.libsdl.app.SDLActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class CDogsActivity extends SDLActivity {
    @Override
    protected void onCreate(Bundle state) {
        final Thread.UncaughtExceptionHandler previous = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((thread, error) -> {
            try (java.io.PrintWriter w = new java.io.PrintWriter(new File(getFilesDir(), "java-crash.txt"))) {
                error.printStackTrace(w);
            } catch (IOException ignored) {
                // Nothing more can be done while crashing
            }
            previous.uncaughtException(thread, error);
        });
        super.onCreate(state);
        if (!new File(getFilesDir(), ".data-v1").exists()) {
            android.widget.Toast.makeText(this,
                    "\u062C\u0627\u0631\u064A \u062A\u062C\u0647\u064A\u0632 \u0645\u0644\u0641\u0627\u062A \u0627\u0644\u0644\u0639\u0628\u0629...",
                    android.widget.Toast.LENGTH_LONG).show();
        }
        if (mLayout == null) {
            return;
        }
        FrameLayout pad = new FrameLayout(this);
        // Movement (bottom left)
        add(pad, "\u25B2", KeyEvent.KEYCODE_DPAD_UP, Gravity.LEFT, 80, 150);
        add(pad, "\u25BC", KeyEvent.KEYCODE_DPAD_DOWN, Gravity.LEFT, 80, 10);
        add(pad, "\u25C0", KeyEvent.KEYCODE_DPAD_LEFT, Gravity.LEFT, 10, 80);
        add(pad, "\u25B6", KeyEvent.KEYCODE_DPAD_RIGHT, Gravity.LEFT, 150, 80);
        // Actions (bottom right), matching the game's default keyboard keys
        add(pad, "FIRE", KeyEvent.KEYCODE_CTRL_LEFT, Gravity.RIGHT, 10, 60);
        add(pad, "SW", KeyEvent.KEYCODE_ALT_LEFT, Gravity.RIGHT, 90, 10);
        add(pad, "BOMB", KeyEvent.KEYCODE_DEL, Gravity.RIGHT, 90, 110);
        add(pad, "MAP", KeyEvent.KEYCODE_TAB, Gravity.RIGHT, 10, 160);
        add(pad, "ESC", KeyEvent.KEYCODE_ESCAPE, Gravity.RIGHT, 10, 260);
        mLayout.addView(pad, new android.view.ViewGroup.LayoutParams(-1, -1));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    private void add(FrameLayout pad, String label, final int key, int side, int x, int y) {
        TextView b = new TextView(this);
        b.setText(label);
        b.setTextColor(Color.WHITE);
        b.setGravity(Gravity.CENTER);
        b.setBackgroundColor(0x55000000);
        b.setOnTouchListener((v, e) -> {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                SDLActivity.onNativeKeyDown(key);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                SDLActivity.onNativeKeyUp(key);
            }
            return true;
        });
        FrameLayout.LayoutParams p =
                new FrameLayout.LayoutParams(dp(64), dp(64), Gravity.BOTTOM | side);
        p.setMargins(dp(x), 0, dp(x), dp(y));
        pad.addView(b, p);
    }

    // Called on the SDL thread just before the game starts: unpack the game data
    @Override
    protected String[] getArguments() {
        File marker = new File(getFilesDir(), ".data-v1");
        if (!marker.exists()) {
            try {
                unpack();
                if (!marker.createNewFile()) {
                    throw new IOException("cannot create marker");
                }
            } catch (IOException e) {
                throw new RuntimeException("Cannot unpack game data", e);
            }
        }
        return new String[0];
    }

    private void unpack() throws IOException {
        String root = getFilesDir().getCanonicalPath() + File.separator;
        byte[] buf = new byte[65536];
        try (ZipInputStream zip = new ZipInputStream(getAssets().open("data.zip"))) {
            ZipEntry entry;
            while ((entry = zip.getNextEntry()) != null) {
                File out = new File(getFilesDir(), entry.getName());
                if (!out.getCanonicalPath().startsWith(root)) {
                    throw new IOException("bad entry " + entry.getName());
                }
                if (entry.isDirectory()) {
                    out.mkdirs();
                    continue;
                }
                out.getParentFile().mkdirs();
                try (OutputStream os = new FileOutputStream(out)) {
                    int n;
                    while ((n = zip.read(buf)) > 0) {
                        os.write(buf, 0, n);
                    }
                }
            }
        }
    }
}
