package com.kickdrops.helper;

import android.content.Context;

import java.io.File;
import java.io.FileOutputStream;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Hata gunlugu: uygulama dizinindeki kdh-log.txt (en fazla ~200 KB, eskiler kirpilir). */
final class ErrLog {
    private ErrLog() {}

    private static final long MAX = 200 * 1024;
    private static File file;
    private static String lastMsg = "";
    private static long lastAt;
    private static boolean hooked;

    static synchronized void init(Context c) {
        if (file == null) file = new File(c.getApplicationContext().getFilesDir(), "kdh-log.txt");
        if (!hooked) {
            hooked = true;
            final Context app = c.getApplicationContext(); // Service/Activity baglamini tutup sizdirmasin
            final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
            Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
                e(app, "CRASH", e);
                if (prev != null) prev.uncaughtException(t, e);
            });
        }
    }

    static synchronized void w(Context c, String tag, String msg) {
        try {
            init(c);
            if (msg == null) msg = "";
            if (msg.length() > 1500) msg = msg.substring(0, 1500);
            long now = System.currentTimeMillis();
            String key = tag + msg;
            if (key.equals(lastMsg) && now - lastAt < 30000L) return; // ayni hatayi pespese yazma
            lastMsg = key;
            lastAt = now;
            if (file.length() > MAX) trim();
            String line = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date(now))
                    + " [" + tag + "] " + msg + "\n";
            try (FileOutputStream o = new FileOutputStream(file, true)) {
                o.write(line.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    static void e(Context c, String tag, Throwable t) {
        StringWriter sw = new StringWriter();
        t.printStackTrace(new PrintWriter(sw));
        w(c, tag, sw.toString());
    }

    private static void trim() {
        try {
            String s = read();
            int cut = s.indexOf('\n', s.length() / 2);
            String keep = cut < 0 ? "" : s.substring(cut + 1);
            try (FileOutputStream o = new FileOutputStream(file, false)) {
                o.write(keep.getBytes(StandardCharsets.UTF_8));
            }
        } catch (Throwable ignored) {
        }
    }

    static synchronized String read() {
        try {
            if (file == null || !file.exists()) return "";
            byte[] b = new byte[(int) file.length()];
            try (java.io.FileInputStream in = new java.io.FileInputStream(file)) {
                int n = 0;
                while (n < b.length) {
                    int r = in.read(b, n, b.length - n);
                    if (r < 0) break;
                    n += r;
                }
            }
            return new String(b, StandardCharsets.UTF_8);
        } catch (Throwable t) {
            return "";
        }
    }

}
