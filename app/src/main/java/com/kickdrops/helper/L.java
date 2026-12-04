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

    private static JSONObject dict;

    private static synchronized JSONObject dict(Context c) {
        if (dict != null) return dict;
        try (InputStream in = c.getApplicationContext().getAssets().open("i18n.js")) {
            ByteArrayOutputStream bo = new ByteArrayOutputStream();
            byte[] b = new byte[8192];
            int n;
            while ((n = in.read(b)) > 0) bo.write(b, 0, n);
            String s = bo.toString(StandardCharsets.UTF_8.name());
            int a = s.indexOf('{');
            int z = s.indexOf("\nwindow.I18N_NAMES");
            dict = new JSONObject(s.substring(a, s.lastIndexOf('}', z) + 1));
        } catch (Throwable t) {
            dict = new JSONObject();
        }
        return dict;
    }

    static String lang(Context c) {
        String l = Store.pref(c, "lang", "tr");
        return dict(c).has(l) ? l : "tr";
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
            JSONObject d = dict(c);
            String s = null;
            JSONObject ld = d.optJSONObject(lang);
            if (ld != null) s = ld.optString(key, null);
            if (s == null) {
                JSONObject tr = d.optJSONObject("tr");
                if (tr != null) s = tr.optString(key, null);
            }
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
