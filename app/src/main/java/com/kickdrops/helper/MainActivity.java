package com.kickdrops.helper;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.NotificationManager;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int GREEN = 0xFF53E39A;
    private static final int BG = 0xFF101713;
    private static final Set<String> RESERVED = new HashSet<>(Arrays.asList(
            "categories", "category", "drops", "search", "browse", "following", "dashboard",
            "community", "settings", "login", "signup", "terms-of-service", "privacy-policy",
            "api", "clips", "videos", "subscriptions", "support"));

    private static int themeBg(String t) {
        return "light".equals(t) ? 0xFFEEF2EF : "black".equals(t) ? 0xFF000000 : BG;
    }

    /** Tema: pencere, durum/gezinme cubugu ve panel arka plani panelin temasiyla uyumlu olsun. */
    private void applyTheme(String t) {
        final int bg = themeBg(t);
        final boolean light = "light".equals(t);
        runOnUiThread(() -> {
            if (root == null || panel == null) return;
            root.setBackgroundColor(bg);
            panel.setBackgroundColor(bg);
            getWindow().setStatusBarColor(bg);
            getWindow().setNavigationBarColor(bg);
            View d = getWindow().getDecorView();
            int f = d.getSystemUiVisibility();
            int mask = View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            d.setSystemUiVisibility(light ? (f | mask) : (f & ~mask));
        });
    }

    private FrameLayout root;
    private WebView panel;
    private LinearLayout browse;
    private LinearLayout bar;
    private KickWeb kw;
    private boolean browsing;

    @SuppressLint({"SetJavaScriptEnabled", "JavascriptInterface"})
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        ErrLog.init(this);
        L.warm(this);
        kw = KickWeb.get(this);

        String th0 = Store.pref(this, "theme", "dark");
        int bg0 = themeBg(th0);
        root = new FrameLayout(this);
        root.setBackgroundColor(bg0);

        panel = new WebView(this);
        panel.setBackgroundColor(bg0);
        WebSettings s = panel.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        panel.addJavascriptInterface(new PanelApi(), "App");
        panel.setWebViewClient(new WebViewClient() {
            @Override
            public boolean onRenderProcessGone(WebView v, android.webkit.RenderProcessGoneDetail d) {
                ErrLog.w(MainActivity.this, "RENDER-GONE", "panel crash=" + d.didCrash());
                runOnUiThread(MainActivity.this::recreate);
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                return true; // panel yalnizca yerel sayfayi gosterir
            }
        });
        root.addView(panel, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        browse = new LinearLayout(this);
        browse.setOrientation(LinearLayout.VERTICAL);
        browse.setBackgroundColor(BG);
        bar = buildBar();
        browse.addView(bar);
        if (kw.web.getParent() instanceof ViewGroup) {
            ((ViewGroup) kw.web.getParent()).removeView(kw.web);
        }
        browse.addView(kw.web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        root.addView(browse);
        hideBrowse();

        setContentView(root);
        applyTheme(th0);
        panel.loadUrl("file:///android_asset/panel.html");

        if (Build.VERSION.SDK_INT >= 33
                && checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                != android.content.pm.PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 7);
        }
    }

    private volatile boolean sheetOpen;
    private Button btnPanel;
    private Button btnAdd;

    /** Metinler arka planda cozulur, ana is parcacigi acilista dil dosyasini beklemez. */
    private void applyBarLang() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final String p = L.t(MainActivity.this, "bar.panel");
                final String ad = L.t(MainActivity.this, "bar.add");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (btnPanel != null) btnPanel.setText(p);
                        if (btnAdd != null) btnAdd.setText(ad);
                    }
                });
            }
        }).start();
    }

    private LinearLayout buildBar() {
        LinearLayout b = new LinearLayout(this);
        b.setOrientation(LinearLayout.HORIZONTAL);
        b.setBackgroundColor(0xFF19231D);
        b.setPadding(8, 8, 8, 8);
        btnPanel = barBtn("", v -> hideBrowse());
        b.addView(btnPanel);
        b.addView(barBtn("←", v -> {
            if (kw.web.canGoBack()) kw.web.goBack();
        }));
        b.addView(barBtn("⟳", v -> kw.web.reload()));
        btnAdd = barBtn("", v -> addCurrentChannel());
        b.addView(btnAdd);
        applyBarLang();
        return b;
    }

    private Button barBtn(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setTextColor(Color.parseColor("#092015"));
        b.setBackgroundColor(GREEN);
        b.setOnClickListener(l);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.setMargins(4, 0, 4, 0);
        b.setLayoutParams(lp);
        return b;
    }

    /** Kick WebView'i gorunmez (2x2 px) ama pencereye bagli tutar: arka plan oynatma icin. */
    private void hideBrowse() {
        browsing = false;
        bar.setVisibility(View.GONE);
        browse.setLayoutParams(new FrameLayout.LayoutParams(2, 2, Gravity.BOTTOM | Gravity.END));
        panel.setVisibility(View.VISIBLE);
    }

    private void showBrowse(String url) {
        browsing = true;
        if (url != null && !State.running) kw.load(url);
        browse.setLayoutParams(new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        bar.setVisibility(View.VISIBLE);
    }

    private void addCurrentChannel() {
        String u = kw.currentUrl();
        String slug = null;
        try {
            Uri uri = Uri.parse(u == null ? "" : u);
            String host = uri.getHost() == null ? "" : uri.getHost().toLowerCase();
            List<String> seg = uri.getPathSegments();
            if ((host.equals("kick.com") || host.equals("www.kick.com")) && seg.size() == 1
                    && !RESERVED.contains(seg.get(0).toLowerCase())) {
                slug = seg.get(0);
            }
        } catch (Exception ignored) {
        }
        if (slug != null && Store.addChannel(this, slug)) {
            Toast.makeText(this, L.t(this, "toast.added", slug), Toast.LENGTH_SHORT).show();
            panel.evaluateJavascript("window.onChannels&&onChannels()", null);
        } else {
            Toast.makeText(this, L.t(this, "toast.openStream"), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onBackPressed() {
        if (!browsing && sheetOpen) {
            panel.evaluateJavascript("closeSheet()", null); // rozet detay sayfasi aciksa once o kapanir
            return;
        }
        if (browsing) {
            if (kw.web.canGoBack()) kw.web.goBack();
            else hideBrowse();
        } else {
            moveTaskToBack(true); // uygulamayi oldurme, arka plana al
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Arka planda panel WebView'i durdur (yalnizca panel; Kick WebView'i etkilenmez): bos CPU/pil kullanimi azalir.
        try { panel.onPause(); } catch (Exception ignored) { }
    }

    @Override
    protected void onResume() {
        super.onResume();
        try { panel.onResume(); } catch (Exception ignored) { }
    }

    private boolean panelOff;
    private final android.os.Handler bgH = new android.os.Handler(android.os.Looper.getMainLooper());
    /** Arka planda 20 sn kalinca panel sayfasi bellekten atilir (oyun/baska uygulama acikken RAM bos kalsin). */
    private final Runnable freePanel = () -> {
        try {
            panel.onResume();
            panel.loadUrl("about:blank");
            panel.clearHistory();
            panel.onPause();
            panelOff = true;
        } catch (Exception ignored) {
        }
    };

    @Override
    protected void onStop() {
        super.onStop();
        if (!browsing) bgH.postDelayed(freePanel, 20000L);
    }

    @Override
    protected void onStart() {
        super.onStart();
        bgH.removeCallbacks(freePanel);
        if (panelOff) {
            panelOff = false;
            sheetOpen = false;
            panel.loadUrl("file:///android_asset/panel.html");
        }
    }

    @Override
    protected void onDestroy() {
        // Kick WebView'i servis icin canli kalir; yalnizca bu pencereden ayrilir.
        if (kw.web.getParent() instanceof ViewGroup) {
            ((ViewGroup) kw.web.getParent()).removeView(kw.web);
        }
        bgH.removeCallbacks(freePanel);
        panel.destroy();
        super.onDestroy();
    }

    /** panel.html ile kopru. Yalnizca yerel sayfa bu arayuze erisir. */
    public final class PanelApi {
        @JavascriptInterface
        public String getDaily() {
            return Store.dailyJson(MainActivity.this);
        }

        @JavascriptInterface
        public void sheet(boolean open) {
            sheetOpen = open;
        }

        @JavascriptInterface
        public String getState() {
            return State.toJson(Store.totalMs(MainActivity.this), kw.hasSessionCookie());
        }

        @JavascriptInterface
        public String getChannels() {
            return Store.channelsJson(MainActivity.this);
        }

        @JavascriptInterface
        public void saveChannels(String json) {
            try {
                JSONArray a = new JSONArray(json);
                String[] arr = new String[a.length()];
                for (int i = 0; i < arr.length; i++) arr[i] = a.optString(i, "");
                Store.saveChannels(MainActivity.this, arr);
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public boolean addChannel(String slug) {
            return Store.addChannel(MainActivity.this, slug == null ? "" : slug.trim());
        }

        @JavascriptInterface
        public void start() {
            runOnUiThread(() -> {
                String[] ch = Store.channels(MainActivity.this);
                if (ch.length == 0) {
                    Toast.makeText(MainActivity.this, L.t(MainActivity.this, "toast.needChannel"), Toast.LENGTH_LONG).show();
                    return;
                }
                WatchService.start(MainActivity.this, ch);
            });
        }

        @JavascriptInterface
        public void stop() {
            runOnUiThread(() -> WatchService.stop(MainActivity.this));
        }

        @JavascriptInterface
        public void openKick(String url) {
            runOnUiThread(() -> {
                String u = (url == null || !url.startsWith("https://kick.com")) ? "https://kick.com/" : url;
                showBrowse(State.running ? null : u);
            });
        }

        @JavascriptInterface
        public void refreshDrops() {
            runOnUiThread(() -> kw.fetchDrops());
        }

        @JavascriptInterface
        public void refreshRewards() {
            runOnUiThread(() -> kw.fetchRewards());
        }

        @JavascriptInterface
        public String getRewards() {
            return kw.rewardsJson;
        }

        @JavascriptInterface
        public long getRewardsAt() {
            return kw.rewardsAt;
        }

        @JavascriptInterface
        public String getDrops() {
            return kw.dropsJson;
        }

        @JavascriptInterface
        public long getDropsAt() {
            return kw.dropsAt;
        }

        @JavascriptInterface
        public String getPref(String k, String def) {
            return Store.pref(MainActivity.this, k, def);
        }

        @JavascriptInterface
        public void setPref(String k, String v) {
            if (k != null && k.matches("[A-Za-z]{1,20}") && v != null && v.length() < 20) {
                Store.setPref(MainActivity.this, k, v);
                if (k.equals("lang")) applyBarLang();
                if (k.equals("theme")) applyTheme(v);
            }
        }

        /** Ayarlar ekraninin durumlari: her seferinde sistemden okunur, bu yuzden kalicidir. */
        @JavascriptInterface
        public String getSetup() {
            JSONObject o = new JSONObject();
            try {
                PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
                o.put("loggedIn", kw.hasSessionCookie());
                o.put("batteryOk", pm.isIgnoringBatteryOptimizations(getPackageName()));
                o.put("notifOk", getSystemService(NotificationManager.class).areNotificationsEnabled());
                o.put("acct", Store.pref(MainActivity.this, "acct", ""));
            } catch (Exception ignored) {
            }
            return o.toString();
        }

        @JavascriptInterface
        public void refreshAccount() {
            runOnUiThread(() -> kw.fetchUser());
        }

        @JavascriptInterface
        public void notifSettings() {
            runOnUiThread(() -> startActivity(new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, getPackageName())));
        }

        @JavascriptInterface
        public void batterySettings() {
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:" + getPackageName())));
                } catch (Exception e) {
                    startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS));
                }
            });
        }

        @JavascriptInterface
        public void findStreams(String slug) {
            runOnUiThread(() -> kw.findStreams(slug == null ? "" : slug));
        }

        @JavascriptInterface
        public String getStreams() {
            return kw.streamsJson;
        }

        @JavascriptInterface
        public long getStreamsAt() {
            return kw.streamsAt;
        }

        @JavascriptInterface
        public void copy(String text) {
            runOnUiThread(() -> {
                ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                cm.setPrimaryClip(ClipData.newPlainText("kdh", text == null ? "" : text));
                Toast.makeText(MainActivity.this, L.t(MainActivity.this, "toast.copied"), Toast.LENGTH_SHORT).show();
            });
        }

        @JavascriptInterface
        public void logout() {
            runOnUiThread(() -> {
                kw.logout();
                Toast.makeText(MainActivity.this, L.t(MainActivity.this, "toast.loggedOut"), Toast.LENGTH_SHORT).show();
            });
        }

        @JavascriptInterface
        public void appSettings() {
            runOnUiThread(() -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                    Uri.parse("package:" + getPackageName()))));
        }
    }
}
