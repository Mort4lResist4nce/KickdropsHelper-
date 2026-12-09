package com.kickdrops.helper;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/** Dil destegi: panel ile ayni sozluk dosyasini (assets/i18n.js) okur. {0},{1}.. yer tutucular; ic ice JSONArray desteklenir. */
final class L {
    private L() {}

    private static String raw;
    private static final java.util.Map<String, JSONObject> langs = new java.util.HashMap<>();

    private static synchronized String raw(Context c) {
        if (raw != null) return raw;
        try (InputStream in = c.getApplicationContext().getAssets().open("i18n.js")) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            raw = bo.toString(StandardCharsets.UTF_8.name());
        } catch (Throwable t) {
            raw = "";
        }
        return raw;
    }

    /** Yalnizca istenen dilin blogunu ayristirir (hepsini degil): acilista ana is parcacigini yormaz. Dosya bicimi: "\n\"xx\": {" ... "\n}". */
    private static synchronized JSONObject lang(Context c, String l) {
        JSONObject o = langs.get(l);
        if (o != null) return o;
        try {
            String s = raw(c);
            int a = s.indexOf("\n\"" + l + "\": {");
            if (a < 0) throw new IllegalStateException("dil yok");
            a = s.indexOf('{', a);
            int z = s.indexOf("\n}", a);
            o = new JSONObject(s.substring(a, z + 2));
        } catch (Throwable t) {
            o = new JSONObject();
        }
        langs.put(l, o);
        return o;
    }

    /** Arka planda onceden isit (ana is parcacigini bekletmemek icin). */
    static void warm(final Context c) {
        final Context app = c.getApplicationContext();
        new Thread(new Runnable() {
            @Override
            public void run() {
                lang(app, lang(app));
                lang(app, "tr");
            }
        }).start();
    }

    static String lang(Context c) {
        String l = Store.pref(c, "lang", "tr");
        return l.matches("tr|en|az|ru|es|de|ar") ? l : "tr";
    }

    /** Anahtar + argumanlardan ic ice mesaj referansi olusturur. */
    static JSONArray r(String key, Object... args) {
        JSONArray j = new JSONArray();
        j.put(key);
        for (Object o : args) j.put(o);
        return j;
    }

    static String t(Context c, String key, Object... args) {
        return tl(c, lang(c), r(key, args));
    }

    static String t(Context c, Object ref) {
        return tl(c, lang(c), ref);
    }

    static String fromJson(Context c, String json) {
        try {
            return t(c, new JSONArray(json));
        } catch (Throwable t) {
            return json;
        }
    }

    /** ref: anahtar (String) ya da [anahtar, arg...] (JSONArray). */
    static String tl(Context c, String lang, Object ref) {
        try {
            JSONArray a = ref instanceof JSONArray ? (JSONArray) ref : r(String.valueOf(ref));
            String key = a.getString(0);
            String s = lang(c, lang).optString(key, null);
            if (s == null) s = lang(c, "tr").optString(key, null);
            if (s == null) return key;
            for (int i = 1; i < a.length(); i++) {
                Object v = a.get(i);
                String rep = v instanceof JSONArray ? tl(c, lang, v) : String.valueOf(v);
                s = s.replace("{" + (i - 1) + "}", rep);
            }
            return s;
        } catch (Throwable t) {
            return String.valueOf(ref);
        }
    }
}
