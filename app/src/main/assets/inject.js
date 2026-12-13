(function () {
  if (window.__kdh) return;
  window.__kdh = true;
  var pageStart = Date.now();

  // Farm sirasinda animasyon/gecisler kapali: ortak WebView surecinde bosa CPU harcanmasin.
  try {
    if (window.__kdhNet === false) {
      var sty = document.createElement('style');
      sty.textContent = '*,*::before,*::after{animation:none!important;transition:none!important}';
      (document.head || document.documentElement).appendChild(sty);
    }
  } catch (e) {}

  // Sayfa/betik hatalari uygulama hata gunlugune yazilsin.
  try {
    window.addEventListener('error', function (e) { try { KickBridge.log('JS ' + (e.message || '') + ' @' + String(e.filename || '').slice(-40) + ':' + (e.lineno || 0)); } catch (x) {} });
    window.addEventListener('unhandledrejection', function (e) { try { KickBridge.log('PROMISE ' + String(e.reason && (e.reason.message || e.reason)).slice(0, 200)); } catch (x) {} });
  } catch (e) {}

  // Sayfa "gizli" sanilip oynatici durdurulmasin (ekran kapali / arka plan).
  try {
    Object.defineProperty(document, 'hidden', { get: function () { return false; }, configurable: true });
    Object.defineProperty(document, 'visibilityState', { get: function () { return 'visible'; }, configurable: true });
    ['visibilitychange', 'webkitvisibilitychange'].forEach(function (n) {
      document.addEventListener(n, function (e) { e.stopImmediatePropagation(); }, true);
    });
  } catch (e) {}


  // Tanilama: sandik/odul/gunluk gibi ilgili ag isteklerini kaydet (yalnizca URL, durum, kisa govde).
  try {
    // Yalnizca Kick'in kendi API cagrilari (analitik/reklam istekleri elenir).
    var RX = { test: function (u) {
      try {
        if (window.__kdhNet === false) return false; // Farm calisirken govde kopyalama yok (pil/bellek)
        var l = new URL(String(u), location.href); return /(^|\.)kick\.com$/i.test(l.hostname) && !/(\/_next\/static\/|\.(js|css|png|jpe?g|webp|gif|svg|ico|woff2?|ttf|m3u8|ts|mp4|map)(\?|$))/i.test(l.pathname); } catch (e) { return false; }
    } };
    var nlog = function (u, st, m, body) {
      try { KickBridge.netlog(JSON.stringify({ u: String(u).slice(0, 300), s: st, m: m || 'GET', b: (body || '').slice(0, /"recurrence"|"current_streak"|"drop_table"/.test(body || '') ? 9000 : 2200), t: Date.now() })); } catch (e) {}
    };
    var _f = window.fetch;
    if (_f) {
      window.fetch = function () {
        var a = arguments, u = '';
        try { u = (typeof a[0] === 'string') ? a[0] : ((a[0] && a[0].url) || String(a[0] || '')); } catch (e) {}
        var p = _f.apply(this, a);
        if (RX.test(u)) {
          p.then(function (r) {
            var ru = r.url || u; r.clone().text().then(function (t) { nlog(ru, r.status, (a[1] && a[1].method) || 'GET', t); }).catch(function () { nlog(ru, r.status, 'GET', ''); });
          }).catch(function () {});
        }
        return p;
      };
    }
    var _o = XMLHttpRequest.prototype.open;
    XMLHttpRequest.prototype.open = function (m, u) {
      var x = this;
      x.__u = u; x.__m = m;
      x.addEventListener('loadend', function () {
        try {
          if (RX.test(String(x.__u))) {
            var t = (x.responseType === '' || x.responseType === 'text') ? x.responseText : '';
            nlog(x.responseURL || x.__u, x.status, x.__m, t);
          }
        } catch (e) {}
      });
      return _o.apply(this, arguments);
    };
  } catch (e) {}

  // Tanilama: "Daily Reward" paneli ekranda ise metnini kaydet (seri, odul adlari, sifirlanma saati). Yalnizca okuma.
  try {
    var dpLast = '';
    setInterval(function () {
      try {
        if (window.__kdhNet === false) return;
        var all = document.querySelectorAll('body *'), hit = null;
        for (var i = 0; i < all.length; i++) {
          var e = all[i];
          if (!e.children.length && /daily reward/i.test(e.textContent || '')) { hit = e; break; }
        }
        if (!hit) return;
        var n = hit; for (var j = 0; j < 5 && n.parentElement && n.parentElement !== document.body; j++) n = n.parentElement;
        var t = (n.innerText || n.textContent || '').replace(/\s+/g, ' ').trim().slice(0, 900);
        if (t && t !== dpLast) { dpLast = t; KickBridge.netlog(JSON.stringify({ u: 'diag://dailypanel ' + t, s: 0, m: 'D', b: '', t: Date.now() })); }
      } catch (e) {}
    }, 2500);
  } catch (e) {}

  var last = { t: -1, ts: 0 };
  // Her yeni oturum/sayfa yuklemesi sifirdan baslar: onceki kalite tercihi dikkate alinmaz.
  try {
    Object.keys(localStorage).forEach(function (k) { if (/quality/i.test(k)) localStorage.removeItem(k); });
  } catch (e) {}
  var qTries = 0, qDone = '', qTarget = 0, qBusy = false, qLast = 0;

  function clickStart() {
    try {
      var bs = document.querySelectorAll('button');
      for (var i = 0; i < bs.length; i++) {
        var tx = (bs[i].textContent || '').trim();
        if (/^(start watching|izlemeye başla|izlemeye basla)$/i.test(tx)) { bs[i].click(); return; }
      }
    } catch (e) {}
  }

  // 160p'yi sec; yoksa listedeki en dusuk cozunurluk (sirali secim ilk = en dusuk). Kick arayuzu degisirse
  // basarisiz olabilir; gercek cozunurluk rapor edilir ve tutmazsa tekrar denenir.
  function press(e) {
    try {
      var o = { bubbles: true, cancelable: true, view: window, button: 0, buttons: 1, pointerType: 'mouse', isPrimary: true };
      ['pointerdown', 'mousedown', 'pointerup', 'mouseup'].forEach(function (t) {
        var C = /^pointer/.test(t) && window.PointerEvent ? PointerEvent : MouseEvent;
        e.dispatchEvent(new C(t, o));
      });
    } catch (x) {}
    e.click();
  }
  function qdiag(txt) {
    try { KickBridge.netlog(JSON.stringify({ u: 'diag://kalite ' + String(txt).slice(0, 700), s: 0, m: 'Q', b: '', t: Date.now() })); } catch (x) {}
  }
  function leaves() {
    return [].slice.call(document.querySelectorAll('body *')).filter(function (e) {
      var t = (e.textContent || '').trim();
      return !e.children.length && t.length > 0 && t.length < 40;
    });
  }
  function txt(e) { return (e.textContent || '').trim(); }
  function optsOf(list) { return list.filter(function (e) { return /^\d{3,4}p/.test(txt(e)); }); }
  function choose(opts) {
    opts.sort(function (a, b) { return parseInt(txt(a), 10) - parseInt(txt(b), 10); });
    var pick = opts.filter(function (o) { return /^160p/.test(txt(o)); })[0] || opts[0];
    press(pick);
    qTarget = parseInt(txt(pick), 10) || 0;
    qDone = txt(pick).slice(0, 12);
    if (qTries <= 3) qdiag('secilen ' + qDone + ' secenekler: ' + opts.map(function (o) { return txt(o).slice(0, 10); }).join('|'));
  }
  // Kalite dugmesi: once tam "Kalite/Quality" etiketi; sohbet ayarlari asla.
  function findQualityButton() {
    var btns = [].slice.call(document.querySelectorAll('button,[role=button]'));
    function lab(b) { return ((b.getAttribute('aria-label') || '') + ' ' + (b.title || '')).trim(); }
    var good = btns.filter(function (b) { return !/sohbet|chat/i.test(lab(b)); });
    var v = document.querySelector('video');
    var box = v && v.parentElement && v.parentElement.parentElement;
    function first(re) {
      var m = good.filter(function (b) { return re.test(lab(b)); });
      return (box && m.filter(function (b) { return box.contains(b); })[0]) || m[0];
    }
    return first(/^\s*(quality|kalite)\s*$/i) || first(/quality|kalite|resolution|çözünürlük/i) || first(/settings|ayar|gear|cog/i);
  }

  // 160p'yi sec; yoksa en dusuk. Dugmeye basinca YENI beliren metinlere bakar (menu nerede olursa olsun).
  function lowQuality() {
    qBusy = true; qTries++; qLast = Date.now();
    var rel = setTimeout(function () { qBusy = false; }, 5000);
    function end() { clearTimeout(rel); qBusy = false; }
    try {
      var s = findQualityButton();
      if (!s) { if (qTries <= 3) qdiag('kalite dugmesi yok'); end(); return; }
      var before = leaves();
      press(s);
      setTimeout(function () {
        try {
          var now = leaves();
          var fresh = now.filter(function (e) { return before.indexOf(e) < 0; });
          var o = optsOf(fresh);
          if (!o.length) o = optsOf(now);
          if (o.length) { choose(o); end(); return; }
          var row = fresh.filter(function (e) { return /^(quality|kalite|resolution|çözünürlük|auto|otomatik)/i.test(txt(e)); })[0];
          if (!row) {
            if (qTries <= 3) qdiag('menude secenek yok; dugme=' + (s.getAttribute('aria-label') || s.title || '?') + ' yeni metinler: ' + fresh.slice(0, 40).map(txt).join('|'));
            end(); return;
          }
          var b2 = leaves();
          press(row);
          setTimeout(function () {
            try {
              var n2 = leaves();
              var f2 = n2.filter(function (e) { return b2.indexOf(e) < 0; });
              var o2 = optsOf(f2);
              if (!o2.length) o2 = optsOf(n2);
              if (o2.length) choose(o2);
              else if (qTries <= 3) qdiag('secenek yok; yeni metinler: ' + f2.slice(0, 40).map(txt).join('|'));
            } catch (e) {}
            end();
          }, 700);
        } catch (e) { end(); }
      }, 700);
    } catch (e) { end(); }
  }

  function tick() {
    var v = document.querySelector('video');
    var now = Date.now();
    var r = { found: !!v, url: location.href };
    if (v) {
      try { v.muted = true; v.volume = 0; } catch (e) {}
      if (v.paused && v.readyState >= 2) {
        try { var p = v.play(); if (p && p.catch) p.catch(function () {}); } catch (e) {}
      }
      r.paused = v.paused;
      r.t = v.currentTime;
      r.w = v.videoWidth;
      r.h = v.videoHeight;
      if (v.ended) r.offline = true; // yayin bitti: sirada sonraki kanala gecilsin
      // Gercek ilerleme: currentTime, gecen duvar saatinin en az yarisi kadar artmis olmali.
      r.progressing = !v.paused && last.t >= 0 && (v.currentTime - last.t) >= ((now - last.ts) / 1000) * 0.5;
      last.t = v.currentTime;
      last.ts = now;
    } else {
      r.paused = true;
      r.progressing = false;
      last.t = -1;
      // Yalnizca ana alandaki "... is offline"/"cevrimdisi" metni; kenar cubugundaki "Offline" etiketleri ve internet kesintisi sayilmaz.
      if (now - pageStart > 25000 && navigator.onLine !== false) {
        try {
          var offl = [].slice.call(document.querySelectorAll('main *')).some(function (e) {
            if (e.children.length || (e.closest && e.closest('aside,nav'))) return false;
            var tx = e.textContent || '';
            return tx.length < 120 && /\bis offline\b|çevrimdışı|cevrimdisi/i.test(tx);
          });
          if (offl) r.offline = true;
        } catch (e) {}
      }
    }
    r.quality = qDone;
    try { KickBridge.report(JSON.stringify(r)); } catch (e) {}
    clickStart();
    // Oturum boyunca koru: secilemediyse ya da Kick otomatige dondurduyse (yukseklik hedefin ustunde) tekrar uygula.
    // Kalite Java tarafinda (ana liste) zorlandiysa menu tiklamalarina gerek yok.
    if (v && !window.__kdhForced && !qBusy && qTries < 40 && now - pageStart > 8000 && now - qLast > 15000 &&
        (!qDone || (qTarget && v.videoHeight > qTarget + 10))) lowQuality();
  }
  setInterval(tick, 5000);
  setTimeout(tick, 1500);

  // Giris yapan hesabin adini oku (yalnizca Ayarlar ekraninda gostermek icin).
  window.__kdhUser = function () {
    var tok = '';
    try { var m = document.cookie.match(/(?:^|; )session_token=([^;]*)/); if (m) tok = decodeURIComponent(m[1]); } catch (e) {}
    var hd = { 'Accept': 'application/json' };
    if (tok) hd['Authorization'] = 'Bearer ' + tok;
    fetch('https://kick.com/api/v1/user', { credentials: 'include', headers: hd })
      .then(function (r) { return r.ok ? r.json() : null; })
      .then(function (j) {
        if (j && (j.username || j.email)) KickBridge.user(JSON.stringify({ username: j.username || '', email: j.email || '' }));
      }).catch(function () {});
  };
  // Hesap adini 6 saatte bir ve yalnizca gerekirse iste (her yayin yenilemesinde degil).
  try {
    var lu = +localStorage.getItem('kdh_u') || 0;
    if (Date.now() - lu > 21600000) { localStorage.setItem('kdh_u', String(Date.now())); setTimeout(window.__kdhUser, 3000); }
  } catch (e) {}


  // Gunluk/haftalik/sezonluk odul kutulari (yalnizca okuma; Kick'in kendi API'si, oturum cerezleri ile).
  window.__kdhRewards = function () {
    var tok = '';
    try {
      var m = document.cookie.match(/(?:^|; )session_token=([^;]*)/);
      if (m) tok = decodeURIComponent(m[1]);
    } catch (e) {}
    var eps = [
      'https://web.kick.com/api/v1/gamification/challenges',
      'https://web.kick.com/api/v1/gamification/streak?window_size=7'
    ];
    function get(u, n) {
      var hd = { 'Accept': 'application/json' };
      if (tok && n !== 1) hd['Authorization'] = 'Bearer ' + tok;
      return fetch(u, { credentials: 'include', headers: hd }).then(function (r) {
        return r.text().then(function (t) { return { url: u, status: r.status, body: t.slice(0, 60000) }; });
      }).catch(function (e) {
        if (n >= 2) return { url: u, status: 0, error: String(e) };
        return new Promise(function (ok) { setTimeout(ok, n === 0 ? 300 : 2000); }).then(function () { return get(u, n + 1); });
      });
    }
    Promise.all(eps.map(function (u) { return get(u, 0); })).then(function (res) {
      try { KickBridge.rewards(JSON.stringify({ at: Date.now(), results: res })); } catch (e) {}
    });
  };

  // Kick'in kendi API'sinden kampanya / ilerleme verisi (oturum cerezleri ile).
  window.__kdhDrops = function () {
    var tok = '';
    try {
      var m = document.cookie.match(/(?:^|; )session_token=([^;]*)/);
      if (m) tok = decodeURIComponent(m[1]);
    } catch (e) {}
    var eps = [
      'https://web.kick.com/api/v1/drops/progress',
      'https://web.kick.com/api/v1/drops/campaigns'
    ];
    // Ag hatasinda (sayfa yenilenirken/gecici kesinti/preflight reddi) yeniden dene:
    // 1) Bearer + cerez  2) yalnizca cerez  3) tekrar Bearer (2 sn sonra)
    function get(u, n) {
      var useTok = tok && n !== 1;
      var hd = { 'Accept': 'application/json' };
      if (useTok) hd['Authorization'] = 'Bearer ' + tok;
      return fetch(u, { credentials: 'include', headers: hd }).then(function (r) {
        return r.text().then(function (t) { return { url: u, status: r.status, body: t.slice(0, 200000) }; });
      }).catch(function (e) {
        if (n >= 2) return { url: u, status: 0, error: String(e) };
        return new Promise(function (ok) { setTimeout(ok, n === 0 ? 300 : 2000); }).then(function () { return get(u, n + 1); });
      });
    }
    Promise.all(eps.map(function (u) {
      return get(u, 0);
    })).then(function (res) {
      try { KickBridge.drops(JSON.stringify({ at: Date.now(), results: res })); } catch (e) {}
    });
  };
})();
