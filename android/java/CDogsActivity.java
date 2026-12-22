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
import java.io.IOException;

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
        note("create");
        super.onCreate(state);
        note("created, layout=" + (mLayout != null));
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

    // Called on the SDL thread just before the game starts
    @Override
    protected String[] getArguments() {
        note("game main starting");
        return new String[0];
    }

    // A short history of what the game screen did, shown in the report
    private void note(String what) {
        try (java.io.FileWriter w = new java.io.FileWriter(new File(getFilesDir(), "events.txt"), true)) {
            w.write(new java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.US)
                    .format(new java.util.Date()) + " " + what + "\n");
        } catch (IOException ignored) {
            // The history is only a debugging aid
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        note("resume");
    }

    @Override
    protected void onPause() {
        note("pause finishing=" + isFinishing());
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        note("destroy finishing=" + isFinishing());
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        note("back pressed");
        super.onBackPressed();
    }

    @Override
    public void onWindowFocusChanged(boolean focus) {
        note("focus=" + focus);
        super.onWindowFocusChanged(focus);
    }
}
