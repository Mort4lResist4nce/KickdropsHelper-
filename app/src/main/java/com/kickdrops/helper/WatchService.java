package com.kickdrops.helper;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.wifi.WifiManager;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.PowerManager;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Ekran kapaliyken de yayini oynatmaya devam eden on plan servisi.
 * Gercek izlemeyi yapar (sahte olay/istek uretmez); oynatici ilerlemesini dogrular,
 * takilirsa yeniden yukler, yayin kapanirsa siradaki yayina gecer.
 */
public class WatchService extends Service {
    static final String ACTION_START = "com.kickdrops.helper.START";
    static final String ACTION_STOP = "com.kickdrops.helper.STOP";
    private static final String CH_WATCH = "watch";
    private static final String CH_ALERT = "alert";
    private static final int ID_WATCH = 1;
    private static final int ID_ALERT = 2;
    private static final long TICK_MS = 5000L;

    private final Handler h = new Handler(Looper.getMainLooper());
    private PowerManager.WakeLock wl;
    private WifiManager.WifiLock wifi;
    private ConnectivityManager.NetworkCallback netCb;

    private String[] chans = new String[0];
    private int idx;
    private int reloads;
    private int failStreak;
    private final Map<String, Long> offlineAt = new HashMap<>();
    private long badSince;
    /** Sistemin bildirdigi ag durumu (ekran kapaliyken gecici kesintilerde yanlis 'yayin bitti' kararini onler). */
    private volatile boolean netUp = true;
    private volatile long netAt;
    private int offlineChecks;
    private boolean dropsRetry;
    /** Tum yayinlar denendiyse servis durmaz: bu zamana kadar bekler, sonra yayinlari yeniden dener. */
    private long waitUntil;
    private boolean waitNotified;
    private static final long WAIT_MS = 5 * 60000L;
    private long locksAt;
    private long lastDrops;
    private String lastNotifText = "";
    private boolean watching;

    static void start(Context c, String[] slugs) {
        Intent i = new Intent(c, WatchService.class).setAction(ACTION_START).putExtra("ch", slugs);
        c.startForegroundService(i);
    }

    static void stop(Context c) {
        if (!State.running) return;
        c.startService(new Intent(c, WatchService.class).setAction(ACTION_STOP));
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        String a = intent == null ? null : intent.getAction();
        ErrLog.init(this);
        if (intent == null) ErrLog.w(this, "WATCH", "servis sistem tarafindan yeniden baslatildi");
        createChannels();

        if (ACTION_STOP.equals(a)) {
            shutdown(false, L.r("msg.stopped"));
            return START_NOT_STICKY;
        }

        // startForegroundService() sonrasi 5 sn icinde mutlaka cagrilmali.
        startFg(buildNotif(L.t(this, "msg.starting")));

        String[] c = intent == null ? null : intent.getStringArrayExtra("ch");
        boolean resumed = false;
        if (c == null || c.length == 0) {
            c = Store.activeChannels(this);
            resumed = true;
        }
        if (c == null || c.length == 0) {
            shutdown(false, L.r("why.emptyList"));
            return START_NOT_STICKY;
        }
        begin(c, resumed);
        return START_STICKY;
    }

    private void startFg(Notification n) {
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(ID_WATCH, n, ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(ID_WATCH, n);
        }
    }

    private void begin(String[] c, boolean resumed) {
        h.removeCallbacksAndMessages(null);
        chans = c;
        idx = resumed ? Math.max(0, Math.min(Store.activeIdx(this), c.length - 1)) : 0;
        failStreak = 0;
        waitUntil = 0;
        waitNotified = false;
        reloads = 0;
        badSince = 0;
        offlineAt.clear();
        lastDrops = System.currentTimeMillis();

        State.reset();
        State.running = true;
        State.total = c.length;
        State.startedAt = System.currentTimeMillis();
        State.setMsg(L.r(resumed ? "msg.resumed" : "msg.starting"));

        acquireLocks();
        registerNet();
        KickWeb.get(this).web.onResume();
        KickWeb.get(this).web.resumeTimers();
        loadCurrent();
        watching = true;
        h.postDelayed(tick, TICK_MS);
    }

    private void loadCurrent() {
        State.channel = chans[idx];
        State.idx = idx;
        State.offline = false;
        State.progressing = false;
        State.found = false;
        Store.setActive(this, chans, idx);
        KickWeb.get(this).loadStream(chans[idx]);
    }

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!watching) return;
            try {
                step();
            } catch (Throwable t) {
                // Beklenmeyen hata uygulamayi cokertmesin; kaydet ve bekciyi surdur.
                ErrLog.e(WatchService.this, "TICK", t);
                if (watching) h.postDelayed(this, TICK_MS);
            }
        }

        private void step() {
            long now = System.currentTimeMillis();
            trackDaily();
            KickWeb kw = KickWeb.get(WatchService.this);
            kw.web.resumeTimers();
            syncChannels();
            // Uzun oturumda sayfa bellegi sismesin (telefon kasmasin): ayni akisi ~2,5 saatte bir temiz yukle.
            if (kw.pageAt != 0 && android.os.SystemClock.elapsedRealtime() - kw.pageAt > 9000000L) kw.reloadStream();
            try { // bayrak takili kalirsa duzelt: gercek durumu her turda sistemden oku
                ConnectivityManager cm0 = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
                Network an0 = cm0.getActiveNetwork();
                NetworkCapabilities nc0 = an0 == null ? null : cm0.getNetworkCapabilities(an0);
                boolean up0 = nc0 != null && nc0.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
                if (up0 != netUp) {
                    netUp = up0;
                    netAt = now;
                }
            } catch (Exception ignored) {
            }

            boolean ok = State.progressing && now - State.lastReport < 20000L;
            if (ok) {
                badSince = 0;
                reloads = 0;
                failStreak = 0;
                waitUntil = 0;
                waitNotified = false;
                offlineChecks = 0;
                State.setMsg(L.r("msg.playing"));
            } else {
                if (badSince == 0) badSince = now;
                // Ag yokken ya da yeni geri geldiyse sayaclar islemez: kesinti yayin hatasi sayilmaz.
                if (!netUp || now - netAt < 30000L) badSince = now;
                if (waitUntil != 0) {
                    if (now < waitUntil) {
                        badSince = now; // bekleme suresi: sayac islemez
                    } else {
                        // Bekleme bitti: sirayla yeniden dene (cevrimdisi isaretlerini temizle)
                        waitUntil = 0;
                        offlineAt.clear();
                        idx = (idx + 1) % chans.length;
                        reloads = 0;
                        badSince = 0;
                        offlineChecks = 0;
                        ErrLog.w(WatchService.this, "WATCH", "bekleme bitti, yayinlar yeniden deneniyor");
                        loadCurrent();
                        publishOffline();
                    }
                }
                long bad = now - badSince;
                if (State.offline && bad > 20000L) {
                    if (offlineChecks < 1) {
                        // Tek bir 'cevrimdisi' sinyaline guvenme: once yeniden yukle, hala ise gec.
                        offlineChecks++;
                        badSince = now;
                        ErrLog.w(WatchService.this, "WATCH", "cevrimdisi sinyali, dogrulama icin yeniden yukleme (" + State.channel + ")");
                        kw.reloadStream();
                    } else {
                        offlineChecks = 0;
                        advance(L.r("why.offline", State.channel), true);
                    }
                } else if (bad > 45000L * (reloads + 1)) {
                    reloads++;
                    if (reloads >= 4) {
                        advance(L.r("why.unrecoverable", State.channel), false);
                    } else {
                        State.setMsg(L.r("msg.stuck", reloads));
                        ErrLog.w(WatchService.this, "WATCH", "takildi, yeniden yukleme " + reloads + " (" + State.channel + ")");
                        kw.reloadStream();
                    }
                } else if ("msg.playing".equals(State.msgKey)) {
                    State.setMsg(L.r("msg.waiting"));
                }
            }

            // Ag yokken Drops istegi atilmaz ("Failed to fetch"); ag donunce bir kez yeniden denenir.
            boolean dropsDue = now - lastDrops > Store.num(WatchService.this, "dropsMin", 5) * 60000L
                    || (dropsRetry && now - lastDrops > 60000L);
            if (dropsDue && netUp && now - netAt > 5000L) {
                lastDrops = now;
                dropsRetry = false;
                kw.fetchDrops();
                if (Store.flag(WatchService.this, "rewardAlerts", true)) kw.fetchRewards();
            }

            // Sistem kilitleri dusmusse (OEM guc yonetimi) yeniden al.
            if (now - locksAt > 60000L) {
                locksAt = now;
                try {
                    if (wl != null && !wl.isHeld()) wl.acquire();
                    if (wifi != null && !wifi.isHeld()) wifi.acquire();
                } catch (Exception ignored) {
                }
            }

            if (!watching) return;
            updateNotif();
            h.postDelayed(this, TICK_MS);
        }
    };

    private boolean isOff(String slug) {
        Long t = offlineAt.get(slug);
        return t != null && System.currentTimeMillis() - t < Store.num(this, "offlineMin", 10) * 60000L;
    }

    private void publishOffline() {
        JSONArray a = new JSONArray();
        for (String c : chans) if (isOff(c)) a.put(c);
        State.offlineList = a.toString();
    }

    /** Kullanici uygulamadan sirayi degistirdiyse (ekle/sil/yeniden sirala) calisirken uygular. */
    private void syncChannels() {
        String[] now = Store.channels(this);
        if (now.length == 0 || Arrays.equals(now, chans)) {
            publishOffline();
            return;
        }
        String cur = idx < chans.length ? chans[idx] : "";
        int ni = -1;
        for (int i = 0; i < now.length; i++) if (now[i].equals(cur)) ni = i;
        chans = now;
        State.total = now.length;
        if (ni >= 0) {
            idx = ni;
            State.idx = idx;
            Store.setActive(this, chans, idx);
        } else {
            if (idx >= chans.length) idx = 0;
            badSince = 0;
            reloads = 0;
            loadCurrent();
        }
        publishOffline();
    }

    private void advance(org.json.JSONArray why, boolean markOffline) {
        ErrLog.w(this, "WATCH", L.tl(this, "en", why));
        if (markOffline && !State.channel.isEmpty()) offlineAt.put(State.channel, System.currentTimeMillis());
        failStreak++;
        if (failStreak >= Math.max(2, chans.length * 2)) {
            // Hepsi denendi (ornegin yayinci yayini bitirdi): servisi DURDURMA; bekle ve yeniden dene.
            failStreak = 0;
            reloads = 0;
            badSince = 0;
            waitUntil = System.currentTimeMillis() + WAIT_MS;
            ErrLog.w(this, "WATCH-WAIT", "tum yayinlar denendi, 5 dk sonra yeniden denenecek");
            State.setMsg(L.r("msg.allWait", why));
            if (!waitNotified) {
                waitNotified = true;
                notifyAlert(L.t(this, "alert.waitTitle"), L.t(this, "msg.allWait", why));
            }
            return;
        }
        int n = chans.length;
        int next = -1;
        for (int k = 1; k <= n; k++) {
            int c = (idx + k) % n;
            if (!isOff(chans[c])) {
                next = c;
                break;
            }
        }
        if (next < 0) next = (idx + 1) % n; // hepsi cevrimdisi: sirayla yeniden dene
        boolean same = next == idx;
        idx = next;
        badSince = 0;
        reloads = 0;
        publishOffline();
        State.setMsg(L.r(same ? "msg.retry" : "msg.next", why));
        if (!same && Store.flag(this, "notifySwitch", true)) notifyAlert(L.t(this, "alert.switchTitle"), L.t(this, "alert.switchBody", why, chans[idx]));
        loadCurrent();
    }

    private void shutdown(boolean alert, org.json.JSONArray why) {
        if (alert) ErrLog.w(this, "WATCH-STOP", L.tl(this, "en", why));
        watching = false;
        h.removeCallbacksAndMessages(null);
        cleanup();
        if (State.running) Store.addTotal(this, State.verifiedMs);
        if (dPend > 0) {
            Store.addDaily(this, dPend);
            dPend = 0;
        }
        Store.clearActive(this);
        State.running = false;
        State.progressing = false;
        State.setMsg(why == null ? L.r("msg.stopped") : why);
        try {
            KickWeb.get(this).stopPlayback();
        } catch (Exception ignored) {
        }
        if (alert) notifyAlert(L.t(this, "alert.stopTitle"), L.t(this, why));
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    private void acquireLocks() {
        try {
            PowerManager pm = (PowerManager) getSystemService(POWER_SERVICE);
            wl = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "KickDrops:watch");
            wl.setReferenceCounted(false);
            wl.acquire();
        } catch (Exception ignored) {
        }
        try {
            WifiManager wm = (WifiManager) getApplicationContext().getSystemService(WIFI_SERVICE);
            wifi = wm.createWifiLock(WifiManager.WIFI_MODE_FULL_HIGH_PERF, "KickDrops:wifi");
            wifi.setReferenceCounted(false);
            wifi.acquire();
        } catch (Exception ignored) {
        }
    }

    private void registerNet() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
            try {
                Network an = cm.getActiveNetwork();
                NetworkCapabilities nc = an == null ? null : cm.getNetworkCapabilities(an);
                netUp = nc != null && nc.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET);
            } catch (Exception e) {
                netUp = true;
            }
            netAt = System.currentTimeMillis();
            netCb = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(Network n) {
                    netUp = true;
                    netAt = System.currentTimeMillis();
                    ErrLog.w(WatchService.this, "NET", "ag geri geldi");
                    dropsRetry = true;
                    h.post(() -> {
                        if (watching && !State.progressing
                                && System.currentTimeMillis() - State.startedAt > 15000L) {
                            badSince = 0;
                            State.setMsg(L.r("msg.netBack"));
                            KickWeb.get(WatchService.this).reloadStream();
                        }
                    });
                }

                @Override
                public void onLost(Network n) {
                    netUp = false;
                    netAt = System.currentTimeMillis();
                    ErrLog.w(WatchService.this, "NET", "ag kayboldu");
                    State.setMsg(L.r("msg.netLost"));
                }
            };
            cm.registerDefaultNetworkCallback(netCb);
        } catch (Exception ignored) {
            netCb = null;
        }
    }

    private void cleanup() {
        try {
            if (netCb != null) {
                ((ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE)).unregisterNetworkCallback(netCb);
            }
        } catch (Exception ignored) {
        }
        netCb = null;
        try {
            if (wl != null && wl.isHeld()) wl.release();
        } catch (Exception ignored) {
        }
        try {
            if (wifi != null && wifi.isHeld()) wifi.release();
        } catch (Exception ignored) {
        }
        wl = null;
        wifi = null;
    }

    @Override
    public void onDestroy() {
        watching = false;
        h.removeCallbacksAndMessages(null);
        cleanup();
        super.onDestroy();
    }

    // ---- bildirimler ----

    private boolean channelsMade;

    private void createChannels() {
        if (channelsMade) return;
        channelsMade = true;
        NotificationManager nm = getSystemService(NotificationManager.class);
        NotificationChannel w = new NotificationChannel(CH_WATCH, L.t(this, "notif.chWatch"), NotificationManager.IMPORTANCE_LOW);
        w.setShowBadge(false);
        nm.createNotificationChannel(w);
        NotificationChannel a = new NotificationChannel(CH_ALERT, L.t(this, "notif.chAlert"), NotificationManager.IMPORTANCE_DEFAULT);
        nm.createNotificationChannel(a);
    }

    private PendingIntent openIntent() {
        Intent i = new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        return PendingIntent.getActivity(this, 0, i, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    private Notification buildNotif(String text) {
        Intent stop = new Intent(this, WatchService.class).setAction(ACTION_STOP);
        PendingIntent sp = PendingIntent.getService(this, 1, stop, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        String title = State.channel.isEmpty() ? L.t(this, "app.title") : "Kick · " + State.channel;
        int nl = text.indexOf('\n');
        String shortText = nl > 0 ? text.substring(0, nl) + " · " + text.substring(nl + 1) : text;
        Notification.Builder nb = new Notification.Builder(this, CH_WATCH);
        // Oynatma surerken sure bildirim basliginda sistem tarafindan canli sayilir (uygulama her saniye guncellemez).
        // Taban dogrulanmis sureden kurulur; durum degisince (ya da dakikada bir) yeniden kurulur.
        if (State.progressing) nb.setUsesChronometer(true).setShowWhen(true).setWhen(System.currentTimeMillis() - State.verifiedMs);
        return nb
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(shortText)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setContentIntent(openIntent())
                .addAction(new Notification.Action.Builder(0, L.t(this, "btn.stop"), sp).build())
                .build();
    }

    private long dBase = -1, dPend = 0, dFlush = 0, bwAt = -1;
    private int evId = 10;

    private long lastTrim;

    /** Sistem bellek darliginda (kritik) akis sayfasini temiz yukler; en fazla 10 dakikada bir. */
    @Override
    public void onTrimMemory(int level) {
        super.onTrimMemory(level);
        if (level != TRIM_MEMORY_RUNNING_CRITICAL || !watching) return;
        long n = android.os.SystemClock.elapsedRealtime();
        if (n - lastTrim < 600000L) return;
        lastTrim = n;
        h.post(() -> KickWeb.get(this).reloadStream());
    }

    /** Gunluk dogrulanmis izleme suresini 30 sn'de bir kaydeder. */
    private void trackDaily() {
        long v = State.verifiedMs;
        if (dBase < 0 || v < dBase) dBase = v;
        dPend += v - dBase;
        dBase = v;
        long now = System.currentTimeMillis();
        if (dPend > 0 && now - dFlush > 30000) {
            Store.addDaily(this, dPend);
            dPend = 0;
            dFlush = now;
        }
    }

    /** Kick verisi yenilendiyse yeni rozet kampanyasi / tamamlanan rozet icin bildirim gonderir. */
    private void checkBadgeEvents() {
        try {
            KickWeb kw = KickWeb.get(this);
            if (kw.dropsAt == bwAt) return;
            bwAt = kw.dropsAt;
            java.util.List<BadgeWatch.Ev> evs = BadgeWatch.diff(this, kw.dropsJson);
            if (!Store.flag(this, "badgeAlerts", true)) return;
            for (BadgeWatch.Ev e : evs) {
                String title = L.t(this, e.done ? "alert.doneTitle" : "alert.newTitle");
                String text = e.done ? L.t(this, "alert.doneBody", e.badge, e.camp) : L.t(this, "alert.newBody", e.badge, e.camp);
                Notification n = new Notification.Builder(this, CH_ALERT)
                        .setSmallIcon(R.drawable.ic_stat)
                        .setContentTitle(title)
                        .setContentText(text)
                        .setStyle(new Notification.BigTextStyle().bigText(text))
                        .setAutoCancel(true)
                        .setContentIntent(openIntent())
                        .build();
                getSystemService(NotificationManager.class).notify(evId++, n);
                if (evId > 60) evId = 10;
            }
        } catch (Exception ignored) {
        }
    }

    private long rwAt = -1;

    /** Odul kutusu (gunluk/haftalik/sezonluk) acilmaya hazir olunca bir kez bildirim. Kutuyu uygulama ACMAZ. */
    private void checkRewardEvents() {
        try {
            KickWeb kw = KickWeb.get(this);
            if (kw.rewardsAt == rwAt) return;
            rwAt = kw.rewardsAt;
            if (!Store.flag(this, "rewardAlerts", true)) return;
            JSONArray rs = new JSONObject(kw.rewardsJson).optJSONArray("results");
            if (rs == null) return;
            String seen = Store.pref(this, "rwSeen", "");
            boolean first = Store.pref(this, "rwInit", "").isEmpty();
            for (int i = 0; i < rs.length(); i++) {
                JSONObject r = rs.getJSONObject(i);
                if (!r.optString("url").contains("/gamification/challenges") || r.optInt("status") != 200) continue;
                JSONArray ds = new JSONObject(r.optString("body")).optJSONArray("data");
                if (ds == null) continue;
                for (int j = 0; j < ds.length(); j++) {
                    JSONObject o = ds.getJSONObject(j);
                    JSONObject cond = o.optJSONObject("condition");
                    double prog = cond == null ? 0 : cond.optDouble("progress", 0);
                    double thr = cond == null ? 0 : cond.optDouble("threshold", 0);
                    String st = o.optString("status");
                    boolean ready = thr > 0 && prog >= thr && !"claimed".equals(st);
                    if (!ready) continue;
                    JSONObject w = o.optJSONObject("window");
                    String key = o.optString("id") + "|" + (w == null ? "" : w.optString("starts_at"));
                    if (seen.contains(key)) continue;
                    seen = seen.isEmpty() ? key : seen + "," + key;
                    String[] parts = seen.split(",");
                    if (parts.length > 24) {
                        StringBuilder sb = new StringBuilder();
                        for (int k = parts.length - 12; k < parts.length; k++) sb.append(sb.length() > 0 ? "," : "").append(parts[k]);
                        seen = sb.toString();
                    }
                    Store.setPref(this, "rwSeen", seen);
                    // ilk acilista zaten hazir olanlar icin degil, sonradan hazir olanlar icin bildir
                    if (first) continue;
                    String text = L.t(this, "alert.rewardBody", o.optString("name", "Reward"));
                    Notification n = new Notification.Builder(this, CH_ALERT)
                            .setSmallIcon(R.drawable.ic_stat)
                            .setContentTitle(L.t(this, "alert.rewardTitle"))
                            .setContentText(text)
                            .setStyle(new Notification.BigTextStyle().bigText(text))
                            .setAutoCancel(true)
                            .setContentIntent(openIntent())
                            .build();
                    getSystemService(NotificationManager.class).notify(evId++, n);
                    if (evId > 60) evId = 10;
                }
            }
            Store.setPref(this, "rwInit", "1");
        } catch (Exception ignored) {
        }
    }

    private long nbAt = -1;
    private String nbText = "";

    /** Kick'in ilerleme verisinden, ilerlemesi en yuksek (henuz bitmemis) rozet. Yalnizca Kick'in verdigi yuzdeyi gosterir. */
    private String nearestBadge() {
        try {
            KickWeb kw = KickWeb.get(this);
            if (kw.dropsAt == nbAt) return nbText;
            nbAt = kw.dropsAt;
            nbText = "";
            String raw = kw.dropsJson;
            if (raw == null || raw.isEmpty()) return nbText;
            JSONArray rs = new JSONObject(raw).optJSONArray("results");
            if (rs == null) return nbText;
            double best = 0;
            String bestName = null;
            long now = System.currentTimeMillis();
            for (int i = 0; i < rs.length(); i++) {
                JSONObject r = rs.optJSONObject(i);
                if (r == null || r.optInt("status") != 200 || !r.optString("url").contains("progress")) continue;
                JSONArray data = new JSONObject(r.optString("body")).optJSONArray("data");
                if (data == null) continue;
                for (int j = 0; j < data.length(); j++) {
                    JSONObject c = data.optJSONObject(j);
                    if (c == null) continue;
                    String ends = c.optString("ends_at", "");
                    if (!ends.isEmpty()) {
                        try {
                            if (java.time.Instant.parse(ends).toEpochMilli() < now) continue;
                        } catch (Exception ignored) {
                        }
                    }
                    JSONArray rw = c.optJSONArray("rewards");
                    if (rw == null) continue;
                    for (int k = 0; k < rw.length(); k++) {
                        JSONObject x = rw.optJSONObject(k);
                        if (x == null || !"badge".equals(x.optString("in_app_reward_type")) || x.optBoolean("claimed")) continue;
                        double p = x.optDouble("progress", 0);
                        if (p <= 1) p *= 100;
                        if (p > 0 && p < 99.95 && p > best) {
                            best = p;
                            bestName = x.optString("name", "");
                        }
                    }
                }
            }
            if (bestName != null && !bestName.isEmpty()) {
                nbText = L.t(this, "notif.badge", bestName, String.format(java.util.Locale.US, "%.1f", best));
            }
        } catch (Exception ignored) {
        }
        return nbText;
    }

    private void updateNotif() {
        checkBadgeEvents();
        checkRewardEvents();
        String text = L.t(this, "notif.text",
                State.progressing ? L.t(this, "msg.playing") : L.fromJson(this, State.msg),
                fmtM(State.verifiedMs), State.h > 0 ? " · " + State.h + "p" : "");
        String nb = nearestBadge();
        if (!nb.isEmpty()) text = text + "\n" + nb;
        if (text.equals(lastNotifText)) return;
        lastNotifText = text;
        getSystemService(NotificationManager.class).notify(ID_WATCH, buildNotif(text));
    }

    private void notifyAlert(String title, String text) {
        Notification n = new Notification.Builder(this, CH_ALERT)
                .setSmallIcon(R.drawable.ic_stat)
                .setContentTitle(title)
                .setContentText(text)
                .setStyle(new Notification.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(openIntent())
                .build();
        getSystemService(NotificationManager.class).notify(ID_ALERT, n);
    }

    static String fmtM(long ms) {
        long m = ms / 60000;
        return String.format(Locale.US, "%02d:%02d", m / 60, m % 60);
    }

    static String fmt(long ms) {
        long s = ms / 1000;
        return String.format(Locale.US, "%02d:%02d:%02d", s / 3600, (s % 3600) / 60, s % 60);
    }
}
