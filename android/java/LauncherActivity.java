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
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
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
        final TextView status = new TextView(this);
        status.setTextSize(20);
        root.addView(status);
        final File marker = new File(getFilesDir(), ".data-v2");
        if (!marker.exists()) {
            play.setEnabled(false);
            status.setText("\u062C\u0627\u0631\u064A \u062A\u062C\u0647\u064A\u0632 \u0627\u0644\u0645\u0644\u0641\u0627\u062A... \u0627\u0646\u062A\u0638\u0631");
            new Thread(() -> {
                String result;
                try {
                    unpack();
                    result = marker.createNewFile() || marker.exists() ? null : "marker";
                } catch (IOException e) {
                    result = e.toString();
                }
                final String error = result;
                runOnUiThread(() -> {
                    play.setEnabled(error == null);
                    status.setText(error == null ? "OK - PLAY" : "ERROR: " + error);
                });
            }).start();
        }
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
        out.append("--- events\n").append(readEnd(new File(getFilesDir(), "events.txt")));
        File log = new File(getFilesDir(), "log.txt");
        out.append("--- game log ").append(log.exists() ? log.length() + " bytes" : "missing").append("\n");
        out.append(readEnd(log));
        text.setText(out.toString());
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
