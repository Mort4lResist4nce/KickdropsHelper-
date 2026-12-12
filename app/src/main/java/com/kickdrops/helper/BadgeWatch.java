package com.kickdrops.helper;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Kick'in kendi kampanya/ilerleme verisindeki degisimleri bulur: yeni rozet kampanyasi ve %100'e ulasan rozet.
 * Yalnizca okunan veriyi karsilastirir; Kick'e hicbir istek gondermez ve hicbir sey uretmez.
 */
final class BadgeWatch {
    private BadgeWatch() {}

    static final class Ev {
        final boolean done; // true: rozet tamamlandi, false: yeni kampanya
        final String camp, badge;

        Ev(boolean done, String camp, String badge) {
            this.done = done;
            this.camp = camp;
            this.badge = badge;
        }
    }

    private static Set<String> load(Context c, String k) {
        Set<String> s = new HashSet<>();
        String v = Store.pref(c, k, "");
        if (!v.isEmpty()) for (String x : v.split("\n")) if (!x.isEmpty()) s.add(x);
        return s;
    }

    private static void save(Context c, String k, Set<String> s) {
        StringBuilder b = new StringBuilder();
        int n = 0;
        for (String x : s) {
            if (n++ > 400) break; // sinirsiz buyumesin
            b.append(x).append('\n');
        }
        Store.setPref(c, k, b.toString());
    }

    private static boolean future(String ends) {
        if (ends == null || ends.isEmpty()) return true;
        try {
            return java.time.Instant.parse(ends).toEpochMilli() >= System.currentTimeMillis();
        } catch (Exception e) {
            return true;
        }
    }

    static List<Ev> diff(Context c, String dropsJson) {
        List<Ev> out = new ArrayList<>();
        try {
            if (dropsJson == null || dropsJson.isEmpty()) return out;
            JSONArray rs = new JSONObject(dropsJson).optJSONArray("results");
            if (rs == null) return out;
            Set<String> known = load(c, "bwKnown");
            Set<String> prog = load(c, "bwProg");
            Set<String> done = load(c, "bwDone");
            boolean init = !Store.flag(c, "bwInit", false);
            boolean sawCamps = false, kChanged = false, pChanged = false;
            for (int i = 0; i < rs.length(); i++) {
                JSONObject r = rs.optJSONObject(i);
                if (r == null || r.optInt("status") != 200) continue;
                String url = r.optString("url");
                JSONObject body;
                try {
                    body = new JSONObject(r.optString("body"));
                } catch (Exception e) {
                    continue;
                }
                JSONArray data = body.optJSONArray("data");
                if (data == null) continue;
                boolean isProg = url.contains("/drops/progress");
                boolean isCamp = url.contains("/drops/campaigns");
                if (!isProg && !isCamp) continue;
                if (isCamp) sawCamps = true;
                for (int j = 0; j < data.length(); j++) {
                    JSONObject cp = data.optJSONObject(j);
                    if (cp == null) continue;
                    String id = cp.optString("id", "");
                    String name = cp.optString("name", "");
                    JSONArray rw = cp.optJSONArray("rewards");
                    if (id.isEmpty() || rw == null) continue;
                    String firstBadge = null;
                    for (int k = 0; k < rw.length(); k++) {
                        JSONObject x = rw.optJSONObject(k);
                        if (x == null || !"badge".equals(x.optString("in_app_reward_type"))) continue;
                        String bn = x.optString("name", "");
                        if (firstBadge == null) firstBadge = bn;
                        if (isProg) {
                            double p = x.optDouble("progress", 0);
                            if (p <= 1) p *= 100;
                            String key = id + "|" + bn;
                            boolean complete = x.optBoolean("claimed") || p >= 99.95;
                            if (complete) {
                                if (prog.remove(key)) {
                                    pChanged = true;
                                    if (done.add(key)) out.add(new Ev(true, name, bn));
                                }
                            } else if (p > 0 && prog.add(key)) {
                                pChanged = true;
                            }
                        }
                    }
                    if (isCamp && firstBadge != null && future(cp.optString("ends_at", ""))) {
                        if (known.add(id)) {
                            kChanged = true;
                            if (!init) out.add(new Ev(false, name, firstBadge));
                        }
                    }
                }
            }
            if (sawCamps && init) Store.setPref(c, "bwInit", "1");
            if (kChanged) save(c, "bwKnown", known);
            if (pChanged) {
                save(c, "bwProg", prog);
                save(c, "bwDone", done);
            }
        } catch (Exception ignored) {
        }
        return out;
    }
}
