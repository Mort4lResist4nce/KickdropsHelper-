package com.kickdrops.helper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

/**
 * Tek ve kalici Kick WebView'i. Hem giris/gezinme icin hem de arka plandaki
 * yayin oynatma icin kullanilir. Activity kapansa bile servis bunu canli tutar.
 * Tum cagrilar ana (UI) thread'den yapilmalidir.
 */
public final class KickWeb {
    private static KickWeb inst;

    static synchronized KickWeb get(Context c) {
        if (inst == null) inst = new KickWeb(c.getApplicationContext());
        return inst;
    }

    final WebView web;
    private final Handler main = new Handler(Looper.getMainLooper());
    private final String inject;
    private volatile String host = "";
    private boolean pendingDrops;
    volatile String dropsJson = "";
    volatile long dropsAt;
    private String streamUrl = "";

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
        inject = readAsset(c, "inject.js");
        web = new AlwaysVisibleWebView(c);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setLoadWithOverviewMode(true);
        s.setUseWideViewPort(true);
        // "wv" isareti bazi giris sayfalarinda sorun cikarir; normal mobil Chrome gibi gorun.
        s.setUserAgentString(s.getUserAgentString().replace("; wv", "").replace("Version/4.0 ", ""));

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        web.addJavascriptInterface(new Bridge(), "KickBridge");
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageStarted(WebView v, String url, Bitmap favicon) {
                host = hostOf(url);
            }

            @Override
            public void onPageFinished(WebView v, String url) {
                host = hostOf(url);
                if (isKick(host)) {
                    v.evaluateJavascript(inject, null);
                    if (pendingDrops) {
                        pendingDrops = false;
                        main.postDelayed(KickWeb.this::fetchDropsNow, 1500);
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
        web.loadUrl(url);
    }

    void loadStream(String slug) {
        streamUrl = "https://kick.com/" + slug;
        web.onResume();
        web.resumeTimers();
        web.loadUrl(streamUrl);
    }

    void reloadStream() {
        if (!streamUrl.isEmpty()) web.loadUrl(streamUrl);
    }

    void stopPlayback() {
        streamUrl = "";
        web.loadUrl("about:blank");
    }

    String currentUrl() {
        return web.getUrl();
    }

    /** Kick'in kendi API'sinden kampanya/ilerleme verisini ister (oturum cerezleri ile). */
    void fetchDrops() {
        if (isKick(host)) {
            fetchDropsNow();
        } else {
            pendingDrops = true;
            web.loadUrl("https://kick.com/");
        }
    }

    private void fetchDropsNow() {
        web.evaluateJavascript("window.__kdhDrops&&window.__kdhDrops()", null);
    }

    boolean hasSessionCookie() {
        try {
            String ck = CookieManager.getInstance().getCookie("https://kick.com");
            return ck != null && ck.contains("session_token");
        } catch (Exception e) {
            return false;
        }
    }

    public final class Bridge {
        private boolean trusted() {
            return isKick(host);
        }

        @JavascriptInterface
        public void report(String json) {
            if (trusted()) State.onReport(json);
        }

        @JavascriptInterface
        public void drops(String json) {
            if (!trusted()) return;
            dropsJson = json;
            dropsAt = System.currentTimeMillis();
        }
    }
}
