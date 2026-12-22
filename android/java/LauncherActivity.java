package io.github.craftmaker.cdogs;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.File;
import java.io.IOException;
import java.io.RandomAccessFile;

// Runs in its own process, so it still opens when the game has crashed
public class LauncherActivity extends Activity {
    private TextView text;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout row = new LinearLayout(this);
        Button play = new Button(this);
        play.setText("PLAY");
        play.setOnClickListener(v -> startActivity(new Intent(this, CDogsActivity.class)));
        Button copy = new Button(this);
        copy.setText("COPY REPORT");
        copy.setOnClickListener(v -> ((ClipboardManager) getSystemService(CLIPBOARD_SERVICE))
                .setPrimaryClip(ClipData.newPlainText("report", text.getText())));
        row.addView(play);
        row.addView(copy);
        text = new TextView(this);
        text.setTextIsSelectable(true);
        ScrollView scroll = new ScrollView(this);
        scroll.addView(text);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.addView(row);
        root.addView(scroll);
        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        StringBuilder out = new StringBuilder(Build.MODEL + " API " + Build.VERSION.SDK_INT + "\n");
        if (Build.VERSION.SDK_INT >= 30) {
            ActivityManager am = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
            for (ApplicationExitInfo info : am.getHistoricalProcessExitReasons(null, 0, 3)) {
                out.append("exit reason=").append(info.getReason())
                        .append(" status=").append(info.getStatus())
                        .append(" ").append(info.getProcessName())
                        .append(" ").append(info.getDescription()).append("\n");
            }
        }
        out.append(readEnd(new File(getFilesDir(), "java-crash.txt")));
        out.append(readEnd(new File(getFilesDir(), "log.txt")));
        text.setText(out.toString());
    }

    private String readEnd(File file) {
        try (RandomAccessFile in = new RandomAccessFile(file, "r")) {
            byte[] data = new byte[(int) Math.min(in.length(), 3000)];
            in.seek(in.length() - data.length);
            in.readFully(data);
            return new String(data, "UTF-8") + "\n";
        } catch (IOException e) {
            return "";
        }
    }
}
