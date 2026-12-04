package com.kickdrops.helper;

import org.json.JSONArray;
import org.json.JSONObject;

/** Servis ile arayuz arasinda paylasilan canli durum (yalnizca oynatici dogrulamasi). */
final class State {
    private State() {}

    static volatile boolean running;
    static volatile boolean found;
    static volatile boolean paused = true;
    static volatile boolean progressing;
    static volatile boolean offline;
    static volatile String channel = "";
    static volatile String quality = "";
    /** Ana oynatma listesinden zorlanan en dusuk kalite (orn. "160p"); bos = zorlanmadi. */
    static volatile String forcedQ = "";
    /** Dil bagimsiz mesaj referansi (JSON dizi: [anahtar, arg...]); panel ve bildirim secili dilde cozer. */
    static volatile String msg = "[\"msg.ready\"]";
    static volatile String msgKey = "msg.ready";

    static void setMsg(org.json.JSONArray ref) {
        msg = ref.toString();
        msgKey = ref.optString(0);
    }
    /** Son zamanlarda cevrimdisi bulunan yayinlar (JSON dizisi). */
    static volatile String offlineList = "[]";
    static volatile int idx;
    static volatile int total;
    static volatile int w;
    static volatile int h;
    static volatile double t;
    static volatile long lastReport;
    static volatile long startedAt;
    /** Oynatici gercekten ilerlerken biriken sure. Kick'in onayladigi Drop suresi DEGILDIR. */
    static volatile long verifiedMs;

    static synchronized void reset() {
        found = false;
        paused = true;
        progressing = false;
        offline = false;
        channel = "";
        quality = "";
        forcedQ = "";
        setMsg(L.r("msg.starting"));
        offlineList = "[]";
        idx = 0;
        total = 0;
        w = 0;
        h = 0;
        t = 0;
        lastReport = 0;
        startedAt = 0;
        verifiedMs = 0;
    }

    static synchronized void onReport(String json) {
        try {
            JSONObject o = new JSONObject(json);
            long now = System.currentTimeMillis();
            found = o.optBoolean("found");
            paused = o.optBoolean("paused", true);
            progressing = o.optBoolean("progressing");
            offline = o.optBoolean("offline");
            t = o.optDouble("t", 0);
            w = o.optInt("w");
            h = o.optInt("h");
            quality = o.optString("quality", "");
            if (running && progressing && lastReport > 0) {
                verifiedMs += Math.min(now - lastReport, 15000L);
            }
            lastReport = now;
        } catch (Exception ignored) {
        }
    }

    static String toJson(long storedTotalMs, boolean loggedIn) {
        JSONObject o = new JSONObject();
        try {
            o.put("running", running);
            o.put("channel", channel);
            o.put("idx", idx);
            o.put("total", total);
            o.put("found", found);
            o.put("paused", paused);
            o.put("progressing", progressing);
            o.put("offline", offline);
            o.put("t", t);
            o.put("w", w);
            o.put("h", h);
            o.put("quality", quality.isEmpty() ? forcedQ : quality);
            o.put("msg", new JSONArray(msg));
            o.put("offlineList", new JSONArray(offlineList));
            o.put("startedAt", startedAt);
            o.put("verifiedMs", verifiedMs);
            o.put("lastReport", lastReport);
            o.put("now", System.currentTimeMillis());
            o.put("totalMs", storedTotalMs);
            o.put("loggedIn", loggedIn);
        } catch (Exception ignored) {
        }
        return o.toString();
    }
}
