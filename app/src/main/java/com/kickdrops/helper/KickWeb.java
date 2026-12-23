package com.kickdrops.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebResourceResponse;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayDeque;

/**
 * Tek ve kalici Kick WebView'i. Hem giris/gezinme icin hem de arka plandaki
 * yayin oynatma icin kullanilir. Activity kapansa bile servis bunu canli tutar.
 * Ikinci bir gorunmez WebView, kategori sayfalarindan canli yayin bulmak icindir.
 * Tum cagrilar ana (UI) thread'den yapilmalidir.
 */
public final class KickWeb {
    private static KickWeb inst;

    static synchronized KickWeb get(Context c) {
        if (inst == null) inst = new KickWeb(c.getApplicationContext());
        return inst;
    }

    volatile WebView web;
    private final Context ctx;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final String inject;
    private final String scrapeJs;
    private volatile String host = "";
    private String pendingJs;
    volatile String dropsJson = "";
    volatile long dropsAt;
    volatile String rewardsJson = "";
    volatile long rewardsAt;
    private String streamUrl = "";
    volatile long pageAt; // akis sayfasinin son yuklenme zamani (elapsedRealtime); 0 = akis yok

    // yayin bulucu
    private volatile WebView scraper;
    private volatile int scrapeGen;
    private volatile String scrapeHost = "";
    private String scrapeSlug = "";
    private int scrapeStage;
    volatile String streamsJson = "";
    volatile long streamsAt;

    // tanilama: ilgili ag isteklerinin halka tamponu

    /** Pencere gorunmez olsa bile sayfa/oynatici "gorunur" kalsin (arka plan oynatma icin). */
    static final class AlwaysVisibleWebView extends WebView {
        AlwaysVisibleWebView(Context c) {
            super(c);
        }

        @Override
        protected void onWindowVisibilityChanged(int visibility) {
            if (visibility != View.GONE) super.onWindowVisibilityChanged(View.VISIBLE);
        }
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    private KickWeb(Context c) {
        ctx = c;
        inject = readAsset(c, "inject.js");
        scrapeJs = readAsset(c, "scrape.js");
        web = createWeb();
    }

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    private WebView createWeb() {
        final WebView w = new AlwaysVisibleWebView(ctx);
        WebSettings s = w.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        s.setUserAgentString(cleanUa(s.getUserAgentString()));

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(w, true);

        // Ekran kapaliyken oynatici sureci "arka plan" onceligine dusup sistem tarafindan oldurulmesin (RENDER-GONE).
        w.setRendererPriorityPolicy(WebView.RENDERER_PRIORITY_IMPORTANT, false);
        w.addJavascriptInterface(new Bridge(), "KickBridge");
        w.setWebChromeClient(new WebChromeClient());
        w.setWebViewClient(new WebViewClient() {
            @Override
            public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) {
                // Oynatici sureci bellek yuzunden olurse uygulama coker; yeni WebView kurup yayina devam et.
                ErrLog.w(ctx, "RENDER-GONE", "kick web crash=" + d.didCrash() + " (yeni WebView kuruluyor)");
                if (v == web) {
                    // Art arda olursa dongu olmasin: 10 dk icinde 4. cokusten sonra 60 sn bekle.
                    long now = android.os.SystemClock.elapsedRealtime();
                    if (now - goneFirst > 600000L) {
                        goneFirst = now;
                        goneCount = 0;
                    }
                    goneCount++;
                    main.removeCallbacks(recoverRun);
                    main.postDelayed(recoverRun, goneCount >= 4 ? 60000L : 1500L);
                }
                return true;
            }

            @Override
            public WebResourceResponse shouldInterceptRequest(WebView v, WebResourceRequest r) {
                try {
                    if (!State.running) return null;
                    if (blockedHost(r.getUrl().getHost())) {
                        return new WebResourceResponse("text/plain", "utf-8", 204, "No Content", null,
                                new java.io.ByteArrayInputStream(new byte[0]));
                    }
                    if (!"GET".equals(r.getMethod())) return null;
                    String path = r.getUrl().getPath();
                    if (path == null || !path.endsWith(".m3u8")) return null;
                    String key = r.getUrl().getHost() + path;
                    if (mediaKeys.contains(key)) return null; // medya listesi: WebView dogrudan yuklesin
                    return lowestVariant(r, key);
                } catch (Throwable t) {
                    return null;
                }
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, android.webkit.WebResourceError e) {
                if (!r.isForMainFrame()) return;
                ErrLog.w(ctx, "PAGE", r.getUrl().getHost() + " " + e.getErrorCode() + " " + e.getDescription());
                // Ag kesintisinde yayin sayfasi yuklenemediyse kontrollu yeniden dene (5,10,20,40,60 sn; ust sinir 60 sn).
                if (State.running && !streamUrl.isEmpty() && r.getUrl().toString().startsWith(streamUrl)) {
                    long d = Math.min(60000L, 5000L << Math.min(errRetry, 4));
                    errRetry++;
                    main.removeCallbacks(retryLoad);
                    main.postDelayed(retryLoad, d);
                }
            }

            @Override
            public void onPageStarted(WebView v, String url, Bitmap favicon) {
                host = hostOf(url);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                host = hostOf(url);
                if (isKick(host)) {
                    v.evaluateJavascript("window.__kdhNet=" + !State.running + ";window.__kdhForced=" + (State.running && !State.forcedQ.isEmpty()) + ";" + inject, null);
                    if (pendingJs != null) {
                        final String js = pendingJs;
                        pendingJs = null;
                        main.postDelayed(() -> web.evaluateJavascript(js, null), 1500);
                    }
                }
                CookieManager.getInstance().flush();
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String sch = r.getUrl().getScheme();
                return !("https".equals(sch) || "http".equals(sch));
            }
        });
        return w;
    }

    /** Izleme sirasinda gereksiz analitik/reklam/cerez-onay betikleri yuklenmez (CPU/pil). Kick'in kendi alanlari etkilenmez. */
    private static boolean blockedHost(String h) {
        if (h == null) return false;
        h = h.toLowerCase();
        return h.endsWith("googletagmanager.com") || h.endsWith("google-analytics.com") || h.endsWith("doubleclick.net")
                || h.endsWith("cookielaw.org") || h.endsWith("onetrust.com") || h.endsWith("facebook.net")
                || h.endsWith("hotjar.com") || h.endsWith("clarity.ms");
    }

    private final java.util.Set<String> mediaKeys = java.util.Collections.synchronizedSet(new java.util.HashSet<String>());

    /**
     * Ana HLS listesini (master playlist) indirir ve yalnizca en dusuk cozunurluklu secenegi birakir:
     * her oturumda 160p (yoksa en dusuk) kalite, Kick arayuzune/menusune bagli olmadan.
     * Herhangi bir sorunda null doner; WebView istegi normal yukler.
     */
    private WebResourceResponse lowestVariant(WebResourceRequest r, String key) throws Exception {
        java.net.HttpURLConnection c = (java.net.HttpURLConnection) new java.net.URL(r.getUrl().toString()).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        java.util.Map<String, String> rh = r.getRequestHeaders();
        String origin = "*";
        if (rh != null) {
            for (java.util.Map.Entry<String, String> e : rh.entrySet()) {
                String k = e.getKey();
                if ("Accept-Encoding".equalsIgnoreCase(k)) continue;
                if ("Origin".equalsIgnoreCase(k)) origin = e.getValue();
                c.setRequestProperty(k, e.getValue());
            }
        }
        if (c.getResponseCode() != 200) {
            c.disconnect();
            return null;
        }
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        try (InputStream in = c.getInputStream()) {
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0 && bo.size() < 1048576) bo.write(buf, 0, n);
        } finally {
            c.disconnect();
        }
        String body = bo.toString("UTF-8");
        Object[] res = Hls.lowest(body);
        byte[] out;
        if (res == null) {
            if (mediaKeys.size() > 60) mediaKeys.clear();
            mediaKeys.add(key);
            out = body.getBytes("UTF-8");
        } else {
            out = ((String) res[0]).getBytes("UTF-8");
            int h = (Integer) res[1];
            State.forcedQ = h > 0 ? h + "p" : "";
        }
        java.util.Map<String, String> hd = new java.util.HashMap<>();
        hd.put("Access-Control-Allow-Origin", origin);
        hd.put("Access-Control-Allow-Credentials", "true");
        hd.put("Cache-Control", "no-cache");
        return new WebResourceResponse("application/vnd.apple.mpegurl", "utf-8", 200, "OK", hd,
                new java.io.ByteArrayInputStream(out));
    }

    private void logDropsErrors(String json) {
        try {
            JSONArray rs = new JSONObject(json).optJSONArray("results");
            if (rs == null) return;
            for (int i = 0; i < rs.length(); i++) {
                JSONObject r = rs.getJSONObject(i);
                int st = r.optInt("status", 0);
                if (st != 200) {
                    ErrLog.w(ctx, "DROPS", r.optString("url") + " -> " + (st == 0 ? r.optString("error", "hata") : "HTTP " + st));
                }
            }
        } catch (Exception e) {
            ErrLog.w(ctx, "DROPS", "yanit okunamadi");
        }
    }

    private long goneFirst;
    private int goneCount;
    private int errRetry;
    private final Runnable recoverRun = this::recoverWeb;
    private final Runnable retryLoad = new Runnable() {
        @Override
        public void run() {
            if (State.running && !streamUrl.isEmpty()) {
                ErrLog.w(ctx, "PAGE", "yayin sayfasi yeniden deneniyor (" + errRetry + ")");
                web.loadUrl(streamUrl);
            }
        }
    };

    void pageOk() {
        errRetry = 0;
    }

    private void recoverWeb() {
        try {
            WebView old = web;
            ViewGroup p = old.getParent() instanceof ViewGroup ? (ViewGroup) old.getParent() : null;
            ViewGroup.LayoutParams lp = old.getLayoutParams();
            if (p != null) p.removeView(old);
            old.destroy();
            WebView nw = createWeb();
            web = nw;
            host = "";
            if (p != null) p.addView(nw, lp);
            nw.onResume();
            nw.resumeTimers();
            if (State.running && !State.channel.isEmpty()) loadStream(State.channel);
        } catch (Exception ignored) {
        }
    }

    private static String cleanUa(String ua) {
        // "wv" isareti bazi giris sayfalarinda sorun cikarir; normal mobil Chrome gibi gorun.
        return ua.replace("; wv", "").replace("Version/4.0 ", "");
    }

    private static String hostOf(String url) {
        try {
            String h = Uri.parse(url).getHost();
            return h == null ? "" : h.toLowerCase();
        } catch (Exception e) {
            return "";
        }
    }

    private static boolean isKick(String h) {
        return h != null && (h.equals("kick.com") || h.endsWith(".kick.com"));
    }

    private static String readAsset(Context c, String name) {
        try (InputStream in = c.getAssets().open(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[4096];
            int n;
            while ((n = in.read(buf)) > 0) out.write(buf, 0, n);
            return out.toString("UTF-8");
        } catch (Exception e) {
            return "";
        }
    }

    void load(String url) {
        web.getSettings().setBlockNetworkImage(false);
        web.loadUrl(url);
    }

    void loadStream(String slug) {
        streamUrl = "https://kick.com/" + slug;
        web.onResume();
        web.resumeTimers();
        // Izleme sirasinda resim yuklenmez: ortak WebView sureci ve pil/veri yuku azalir (panel de akici kalir).
        web.getSettings().setBlockNetworkImage(true);
        pageAt = android.os.SystemClock.elapsedRealtime();
        web.loadUrl(streamUrl);
    }

    void reloadStream() {
        if (!streamUrl.isEmpty()) {
            pageAt = android.os.SystemClock.elapsedRealtime();
            web.loadUrl(streamUrl);
        }
    }

    void stopPlayback() {
        streamUrl = "";
        pageAt = 0;
        web.getSettings().setBlockNetworkImage(false);
        web.loadUrl("about:blank");
    }

    String currentUrl() {
        return web.getUrl();
    }

    /** Kick'in kendi API'sinden kampanya/ilerleme verisini ister (oturum cerezleri ile). */
    void fetchDrops() {
        runOnKick("window.__kdhDrops&&window.__kdhDrops()");
    }

    /** Gunluk/haftalik/sezonluk odul kutularini Kick'ten ister (yalnizca okuma). */
    void fetchRewards() {
        // Kick sayfasi acik degilse tum kick.com'u yuklemek paneli dondurur: ilk veri yoksa veya cok eskiyse yukle.
        if (!isKick(host) && rewardsAt != 0 && System.currentTimeMillis() - rewardsAt < 30 * 60000L) return;
        runOnKick("window.__kdhRewards&&window.__kdhRewards()");
    }

    /** Giris yapan hesabin kullanici adi/e-postasini Kick'ten ister (yalnizca ekranda gostermek icin). */
    void fetchUser() {
        runOnKick("window.__kdhUser&&window.__kdhUser()");
    }

    private void runOnKick(String js) {
        if (isKick(host)) {
            web.evaluateJavascript(js, null);
        } else {
            if (pendingJs == null) pendingJs = js;
            else if (!pendingJs.contains(js)) pendingJs = pendingJs + ";" + js;
            // Yayin sayfasi yuklenirken/hatadayken Kick ana sayfasina gitme: yayin kopmasin, betik sayfa acilinca calisir.
            if (streamUrl.isEmpty()) web.loadUrl("https://kick.com/");
        }
    }

    private volatile boolean cookieOk;
    private volatile long cookieAt;

    /** Panel her 1,5 sn sorar; CookieManager cagrisi pahali oldugundan 5 sn onbellege alinir. */
    boolean hasSessionCookie() {
        long now = System.currentTimeMillis();
        if (now - cookieAt < 5000L) return cookieOk;
        try {
            String ck = CookieManager.getInstance().getCookie("https://kick.com");
            cookieOk = ck != null && ck.contains("session_token");
        } catch (Exception e) {
            cookieOk = false;
        }
        cookieAt = now;
        return cookieOk;
    }

    void logout() {
        CookieManager cm = CookieManager.getInstance();
        cm.removeAllCookies(null);
        cm.flush();
        cookieAt = 0;
        Store.setPref(ctx, "acct", "");
    }

    // ---- yayin bulucu (kategori sayfasindan, gorunmez WebView) ----

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    private void ensureScraper() {
        if (scraper != null) return;
        scraper = new WebView(ctx);
        WebSettings s = scraper.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setUserAgentString(cleanUa(s.getUserAgentString()));
        CookieManager.getInstance().setAcceptThirdPartyCookies(scraper, true);
        scraper.addJavascriptInterface(new ScrapeBridge(), "ScrapeBridge");
        scraper.setWebViewClient(new WebViewClient() {
            @Override
            public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) {
                if (v == scraper) {
                    scraper = null;
                    v.destroy();
                }
                return true;
            }

            @Override
            public void onPageStarted(WebView v, String url, Bitmap favicon) {
                scrapeHost = hostOf(url);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                scrapeHost = hostOf(url);
                if (isKick(scrapeHost)) v.evaluateJavascript(scrapeJs, null);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                String sch = r.getUrl().getScheme();
                return !("https".equals(sch) || "http".equals(sch));
            }
        });
        // Ekrana bagli degil; sayfa duzeni olussun diye boyut ver.
        scraper.measure(
                View.MeasureSpec.makeMeasureSpec(1080, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(1920, View.MeasureSpec.EXACTLY));
        scraper.layout(0, 0, 1080, 1920);
    }

    void findStreams(String categorySlug) {
        if (!Store.validSlug(categorySlug)) return;
        ensureScraper();
        scrapeSlug = categorySlug;
        scrapeStage = 0;
        scrapeGen++;
        streamsJson = "";
        streamsAt = 0;
        scraper.loadUrl("https://kick.com/category/" + categorySlug);
    }

    public final class Bridge {
        private boolean trusted() {
            return isKick(host);
        }

        private int jsErrs;
        private long jsErrWin;

        @JavascriptInterface
        public void log(String msg) {
            if (!trusted() || msg == null) return;
            long now = System.currentTimeMillis();
            if (now - jsErrWin > 60000L) {
                jsErrWin = now;
                jsErrs = 0;
            }
            if (++jsErrs > 20) return; // dakikada en fazla 20 satir
            ErrLog.w(ctx, "KICK-JS", msg.length() > 500 ? msg.substring(0, 500) : msg);
        }

        @JavascriptInterface
        public void report(String json) {
            if (trusted()) {
                State.onReport(json);
                if (State.progressing) pageOk();
            }
        }

        @JavascriptInterface
        public void drops(String json) {
            if (!trusted()) return;
            logDropsErrors(json);
            // Gecici ag hatasi: elde iyi veri varsa onu silme.
            if (json != null && !json.contains("\"status\":200") && !dropsJson.isEmpty()) return;
            dropsJson = json;
            dropsAt = System.currentTimeMillis();
        }

        @JavascriptInterface
        public void rewards(String json) {
            if (!trusted() || json == null) return;
            // Gecici ag hatasi: elde iyi veri varsa onu silme.
            if (!json.contains("\"status\":200") && !rewardsJson.isEmpty()) return;
            rewardsJson = json;
            rewardsAt = System.currentTimeMillis();
        }

        @JavascriptInterface
        public void user(String json) {
            if (!trusted() || json == null || json.length() > 400) return;
            try {
                JSONObject in = new JSONObject(json);
                JSONObject out = new JSONObject();
                out.put("username", in.optString("username", ""));
                out.put("email", in.optString("email", ""));
                if (!out.getString("username").isEmpty() || !out.getString("email").isEmpty()) {
                    Store.setPref(ctx, "acct", out.toString());
                }
            } catch (Exception ignored) {
            }
        }
    }

    public final class ScrapeBridge {
        @JavascriptInterface
        public void streams(String json) {
            if (!isKick(scrapeHost)) return;
            try {
                JSONObject o = new JSONObject(json);
                JSONArray list = o.optJSONArray("list");
                boolean empty = list == null || list.length() == 0;
                if (empty && scrapeStage == 0) {
                    scrapeStage = 1; // alternatif adres dene
                    main.post(() -> { WebView sc = scraper; if (sc != null) sc.loadUrl("https://kick.com/categories/" + scrapeSlug); });
                    return;
                }
                o.put("slug", scrapeSlug);
                streamsJson = o.toString();
                streamsAt = System.currentTimeMillis();
                // Sonuc alindi: gizli WebView'i tamamen kapat (bellek/pil); yeni aramada yeniden kurulur.
                final int g = scrapeGen;
                main.post(() -> {
                    WebView sc = scraper;
                    if (sc != null && g == scrapeGen) {
                        scraper = null;
                        sc.destroy();
                    }
                });
            } catch (Exception ignored) {
            }
        }
    }
}
