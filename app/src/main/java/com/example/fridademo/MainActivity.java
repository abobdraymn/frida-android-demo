package com.example.fridademo;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.ApplicationExitInfo;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.system.Os;
import android.system.OsConstants;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView out;
    private final StringBuilder sb = new StringBuilder();

    public int getScore() {
        return 1;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 32, 32, 32);
        root.setBackgroundColor(Color.parseColor("#0F172A"));

        out = new TextView(this);
        out.setTextColor(Color.WHITE);
        out.setTextSize(12f);
        out.setTextIsSelectable(true);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(out);

        Button load = new Button(this);
        load.setText("Load Frida Gadget (may crash)");
        load.setOnClickListener(v -> loadGadget());

        Button refresh = new Button(this);
        refresh.setText("Refresh diagnostics");
        refresh.setOnClickListener(v -> reset());

        root.addView(load, new LinearLayout.LayoutParams(-1, -2));
        root.addView(refresh, new LinearLayout.LayoutParams(-1, -2));
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        setContentView(root);

        reset();
    }

    private void reset() {
        sb.setLength(0);
        collect();
        writeDiag();
        render();
    }

    private void collect() {
        sb.append("Android ").append(Build.VERSION.RELEASE)
                .append(" (API ").append(Build.VERSION.SDK_INT).append(")\n");
        sb.append("ABIs: ").append(TextUtils.join(",", Build.SUPPORTED_ABIS)).append("\n");
        try {
            sb.append("pageSize: ").append(Os.sysconf(OsConstants._SC_PAGESIZE)).append("\n");
        } catch (Throwable t) {
            sb.append("pageSize: ? (").append(t).append(")\n");
        }

        String dir = getApplicationInfo().nativeLibraryDir;
        sb.append("nativeLibraryDir: ").append(dir).append("\n");
        File[] files = new File(dir).listFiles();
        if (files == null) {
            sb.append("  (cannot list)\n");
        } else {
            for (File f : files) {
                sb.append("  ").append(f.getName()).append("  ").append(f.length()).append(" bytes\n");
            }
        }
        sb.append("\n");

        if (Build.VERSION.SDK_INT >= 30) {
            collectExitInfo();
        } else {
            sb.append("exit info needs API 30+\n\n");
        }
    }

    private void collectExitInfo() {
        try {
            ActivityManager am = getSystemService(ActivityManager.class);
            List<ApplicationExitInfo> list =
                    am.getHistoricalProcessExitReasons(getPackageName(), 0, 5);
            sb.append("previous exits: ").append(list.size()).append("\n");
            SimpleDateFormat fmt = new SimpleDateFormat("MM-dd HH:mm:ss", Locale.US);
            for (ApplicationExitInfo e : list) {
                sb.append("----\n");
                sb.append("time: ").append(fmt.format(new Date(e.getTimestamp()))).append("\n");
                sb.append("reason: ").append(reasonText(e.getReason()))
                        .append(" (").append(e.getReason()).append(")\n");
                sb.append("status: ").append(e.getStatus()).append("\n");
                sb.append("desc: ").append(e.getDescription()).append("\n");
                appendTrace(e);
            }
        } catch (Throwable t) {
            sb.append("exit history failed: ").append(t).append("\n");
        }
        sb.append("\n");
    }

    private void appendTrace(ApplicationExitInfo e) {
        try (InputStream in = e.getTraceInputStream()) {
            if (in == null) {
                sb.append("trace: (none)\n");
                return;
            }
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0 && bo.size() < 60000) {
                bo.write(buf, 0, n);
            }
            sb.append("trace:\n").append(bo.toString("UTF-8")).append("\n");
        } catch (Throwable t) {
            sb.append("trace: ").append(t).append("\n");
        }
    }

    private static String reasonText(int r) {
        switch (r) {
            case ApplicationExitInfo.REASON_EXIT_SELF: return "EXIT_SELF";
            case ApplicationExitInfo.REASON_SIGNALED: return "SIGNALED";
            case ApplicationExitInfo.REASON_LOW_MEMORY: return "LOW_MEMORY";
            case ApplicationExitInfo.REASON_CRASH: return "CRASH";
            case ApplicationExitInfo.REASON_CRASH_NATIVE: return "CRASH_NATIVE";
            case ApplicationExitInfo.REASON_ANR: return "ANR";
            case ApplicationExitInfo.REASON_INITIALIZATION_FAILURE: return "INIT_FAILURE";
            case ApplicationExitInfo.REASON_PERMISSION_CHANGE: return "PERMISSION_CHANGE";
            case ApplicationExitInfo.REASON_EXCESSIVE_RESOURCE_USAGE: return "RESOURCE";
            case ApplicationExitInfo.REASON_USER_REQUESTED: return "USER_REQUESTED";
            case ApplicationExitInfo.REASON_USER_STOPPED: return "USER_STOPPED";
            case ApplicationExitInfo.REASON_DEPENDENCY_DIED: return "DEPENDENCY_DIED";
            case ApplicationExitInfo.REASON_OTHER: return "OTHER";
            default: return "REASON_" + r;
        }
    }

    private void loadGadget() {
        sb.append(">> System.loadLibrary(\"gadget\")\n");
        writeDiag();
        render();
        try {
            System.loadLibrary("gadget");
            sb.append("loadLibrary returned OK\n");
            sb.append("getScore() = ").append(getScore()).append("\n");
        } catch (Throwable t) {
            sb.append("CAUGHT: ").append(t).append("\n");
            for (StackTraceElement el : t.getStackTrace()) {
                sb.append("  at ").append(el).append("\n");
            }
            Throwable c = t.getCause();
            while (c != null) {
                sb.append("caused by: ").append(c).append("\n");
                c = c.getCause();
            }
        }
        writeDiag();
        render();
    }

    private void writeDiag() {
        try {
            File dir = getExternalFilesDir(null);
            if (dir == null) {
                return;
            }
            if (!dir.exists()) {
                dir.mkdirs();
            }
            try (FileOutputStream fos = new FileOutputStream(new File(dir, "diag.txt"))) {
                fos.write(sb.toString().getBytes("UTF-8"));
            }
        } catch (Throwable t) {
            sb.append("writeDiag failed: ").append(t).append("\n");
        }
    }

    private void render() {
        out.setText(sb.toString());
    }
}
