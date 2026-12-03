package com.kickdrops.helper;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** HLS ana oynatma listesinde (master playlist) yalnizca en dusuk cozunurluklu video secenegini birakir. */
final class Hls {
    private Hls() {}

    private static final Pattern RES = Pattern.compile("RESOLUTION=(\\d+)x(\\d+)");
    private static final Pattern BW = Pattern.compile("BANDWIDTH=(\\d+)");

    /** Sonuc: {filtrelenmis metin, secilen yukseklik (0 = bilinmiyor)}; ana liste degilse null. */
    static Object[] lowest(String body) {
        if (body == null || !body.contains("#EXT-X-STREAM-INF")) return null;
        String[] lines = body.split("\n", -1);
        int best = -1;
        long bestH = Long.MAX_VALUE;
        long bestBw = Long.MAX_VALUE;
        boolean bestVideo = false;
        for (int i = 0; i < lines.length; i++) {
            String l = lines[i];
            if (!l.startsWith("#EXT-X-STREAM-INF")) continue;
            Matcher r = RES.matcher(l);
            boolean video = r.find();
            long h = video ? Long.parseLong(r.group(2)) : 0;
            Matcher b = BW.matcher(l);
            long bw = b.find() ? Long.parseLong(b.group(1)) : Long.MAX_VALUE - 1;
            boolean better;
            if (best < 0) better = true;
            else if (video != bestVideo) better = video;          // video varyanti sesli-yalnizca olandan once gelir
            else if (video) better = h < bestH || (h == bestH && bw < bestBw);
            else better = bw < bestBw;
            if (better) {
                best = i;
                bestH = h;
                bestBw = bw;
                bestVideo = video;
            }
        }
        if (best < 0) return null;
        StringBuilder out = new StringBuilder(body.length() / 2);
        int i = 0;
        while (i < lines.length) {
            String l = lines[i];
            if (l.startsWith("#EXT-X-STREAM-INF")) {
                int uri = i + 1;
                while (uri < lines.length && (lines[uri].trim().isEmpty() || lines[uri].startsWith("#"))) uri++;
                if (i == best) {
                    for (int k = i; k <= uri && k < lines.length; k++) out.append(lines[k]).append('\n');
                }
                i = uri + 1;
                continue;
            }
            if (l.startsWith("#EXT-X-I-FRAME-STREAM-INF")) {
                i++;
                continue;
            }
            out.append(l);
            if (i < lines.length - 1) out.append('\n');
            i++;
        }
        return new Object[]{out.toString(), bestVideo ? (int) bestH : 0};
    }
}
