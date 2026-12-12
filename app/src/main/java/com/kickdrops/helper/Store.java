package com.kickdrops.helper;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/** Kayitli yayin listesi, aktif oturum ve toplam sure (SharedPreferences). */
final class Store {
    private Store() {}

    private static final Pattern SLUG = Pattern.compile("[A-Za-z0-9_\\-]{1,40}");

    private static SharedPreferences p(Context c) {
        return c.getApplicationContext().getSharedPreferences("kdh", Context.MODE_PRIVATE);
    }

    static boolean validSlug(String s) {
        return s != null && SLUG.matcher(s).matches();
    }

    private static String[] parse(String json) {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(json == null ? "[]" : json);
            for (int i = 0; i < a.length(); i++) {
                String s = a.optString(i, "");
                if (validSlug(s) && !out.contains(s)) out.add(s);
            }
        } catch (Exception ignored) {
        }
        return out.toArray(new String[0]);
    }

    private static String toJson(String[] arr) {
        JSONArray a = new JSONArray();
        for (String s : arr) a.put(s);
        return a.toString();
    }

    static String[] channels(Context c) {
        return parse(p(c).getString("channels", "[]"));
    }

    static void saveChannels(Context c, String[] arr) {
        p(c).edit().putString("channels", toJson(parse(toJson(arr)))).apply();
    }

    static boolean addChannel(Context c, String slug) {
        if (!validSlug(slug)) return false;
        String[] cur = channels(c);
        for (String s : cur) if (s.equalsIgnoreCase(slug)) return true;
        String[] n = new String[cur.length + 1];
        System.arraycopy(cur, 0, n, 0, cur.length);
        n[cur.length] = slug;
        saveChannels(c, n);
        return true;
    }

    static String channelsJson(Context c) {
        return toJson(channels(c));
    }

    static void setActive(Context c, String[] arr, int idx) {
        p(c).edit().putString("active", toJson(arr)).putInt("activeIdx", idx).apply();
    }

    static String[] activeChannels(Context c) {
        return parse(p(c).getString("active", "[]"));
    }

    static int activeIdx(Context c) {
        return p(c).getInt("activeIdx", 0);
    }

    static void clearActive(Context c) {
        p(c).edit().remove("active").remove("activeIdx").apply();
    }

    static long totalMs(Context c) {
        return p(c).getLong("totalMs", 0L);
    }

    static void addTotal(Context c, long ms) {
        if (ms <= 0) return;
        p(c).edit().putLong("totalMs", totalMs(c) + ms).apply();
    }

    static String dayKey(long t) {
        return new java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.US).format(new java.util.Date(t));
    }

    /** Uygulamanin dogruladigi izleme suresini gune gore biriktirir (son 14 gun). */
    static void addDaily(Context c, long ms) {
        if (ms <= 0) return;
        try {
            org.json.JSONObject o = new org.json.JSONObject(pref(c, "daily", "{}"));
            String k = dayKey(System.currentTimeMillis());
            o.put(k, o.optLong(k, 0L) + ms);
            java.util.TreeSet<String> keys = new java.util.TreeSet<>();
            java.util.Iterator<String> it = o.keys();
            while (it.hasNext()) keys.add(it.next());
            while (keys.size() > 14) o.remove(keys.pollFirst());
            setPref(c, "daily", o.toString());
        } catch (Exception ignored) {
        }
    }

    static String dailyJson(Context c) {
        return pref(c, "daily", "{}");
    }

    static String pref(Context c, String k, String def) {
        return p(c).getString("pref_" + k, def);
    }

    static void setPref(Context c, String k, String v) {
        p(c).edit().putString("pref_" + k, v).apply();
    }

    static boolean flag(Context c, String k, boolean def) {
        return "1".equals(pref(c, k, def ? "1" : "0"));
    }

    static int num(Context c, String k, int def) {
        try {
            return Math.max(1, Integer.parseInt(pref(c, k, String.valueOf(def))));
        } catch (NumberFormatException e) {
            return def;
        }
    }
}
