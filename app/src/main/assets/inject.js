(function () {
  if (window.__kdh) return;
  window.__kdh = true;
  var pageStart = Date.now();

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
        var l = new URL(String(u), location.href); return /(^|\.)kick\.com$/i.test(l.hostname) && /\/api\//.test(l.pathname); } catch (e) { return false; }
    } };
    var nlog = function (u, st, m, body) {
      try { KickBridge.netlog(JSON.stringify({ u: String(u).slice(0, 300), s: st, m: m || 'GET', b: (body || '').slice(0, 900), t: Date.now() })); } catch (e) {}
    };
    var _f = window.fetch;
    if (_f) {
      window.fetch = function () {
        var a = arguments, u = '';
        try { u = (typeof a[0] === 'string') ? a[0] : ((a[0] && a[0].url) || ''); } catch (e) {}
        var p = _f.apply(this, a);
        if (RX.test(u)) {
          p.then(function (r) {
            r.clone().text().then(function (t) { nlog(u, r.status, (a[1] && a[1].method) || 'GET', t); }).catch(function () { nlog(u, r.status, 'GET', ''); });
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
            nlog(x.__u, x.status, x.__m, t);
          }
        } catch (e) {}
      });
      return _o.apply(this, arguments);
    };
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
      ['pointerdown', 'mousedown', 'pointerup', 'mouseup'].forEach(function (t) {
        var C = /^pointer/.test(t) && window.PointerEvent ? PointerEvent : MouseEvent;
        e.dispatchEvent(new C(t, { bubbles: true, cancelable: true, view: window }));
      });
    } catch (x) {}
    e.click();
  }
  function qdiag(txt) {
    try { KickBridge.netlog(JSON.stringify({ u: 'diag://kalite ' + String(txt).slice(0, 700), s: 0, m: 'Q', b: '', t: Date.now() })); } catch (x) {}
  }

  function findOpts() {
    return [].slice.call(document.querySelectorAll('[role^=menuitem],[role=option],button,li,div,span')).filter(function (i) {
      var t = (i.textContent || '').trim();
      return i.children.length < 3 && t.length < 16 && /^\d{3,4}p/.test(t);
    });
  }
  function leafDump() {
    return [].slice.call(document.querySelectorAll('body *')).filter(function (e) {
      var t = (e.textContent || '').trim();
      return !e.children.length && t.length > 0 && t.length < 20;
    }).slice(-30).map(function (e) { return e.textContent.trim(); }).join('|');
  }
  function choose(opts) {
    opts.sort(function (a, b) { return parseInt(a.textContent, 10) - parseInt(b.textContent, 10); });
    var pick = opts.filter(function (o) { return /^\s*160p/.test(o.textContent || ''); })[0] || opts[0];
    press(pick);
    qTarget = parseInt(pick.textContent, 10) || 0;
    qDone = (pick.textContent || '').trim().slice(0, 12);
    if (qTries <= 3) qdiag('secilen ' + qDone + ' secenekler: ' + opts.map(function (o) { return (o.textContent || '').trim().slice(0, 10); }).join('|'));
  }

  // 160p'yi sec; yoksa en dusuk. Menu once dogrudan secenekleri, yoksa "Kalite" satirini arar.
  function lowQuality() {
    qBusy = true; qTries++; qLast = Date.now();
    var rel = setTimeout(function () { qBusy = false; }, 4000);
    function end() { clearTimeout(rel); qBusy = false; }
    try {
      var btns = [].slice.call(document.querySelectorAll('button,[role=button]')).filter(function (b) {
        return /(settings|ayar|quality|kalite|gear|cog)/i.test((b.getAttribute('aria-label') || '') + ' ' + (b.title || '') + ' ' + (b.className && b.className.baseVal === undefined ? b.className : ''));
      });
      var v = document.querySelector('video');
      var box = v && v.parentElement && v.parentElement.parentElement;
      var s = (box && btns.filter(function (b) { return box.contains(b); })[0]) || btns[0];
      if (!s) { if (qTries <= 3) qdiag('ayar dugmesi yok'); end(); return; }
      press(s);
      setTimeout(function () {
        try {
          var o = findOpts();
          if (o.length) { choose(o); end(); return; }
          var cand = [].slice.call(document.querySelectorAll('button,[role^=menuitem],li,div,span')).filter(function (i) {
            var t = (i.textContent || '').trim();
            return /^(quality|kalite|resolution|çözünürlük|auto|otomatik)/i.test(t) && t.length < 30;
          });
          var q = cand.filter(function (i) { return !cand.some(function (x) { return x !== i && i.contains(x); }); })[0];
          if (!q) { if (qTries <= 3) qdiag('Kalite satiri yok; dugme=' + (s.getAttribute('aria-label') || s.title || '?') + ' metinler: ' + leafDump()); end(); return; }
          press(q);
          setTimeout(function () {
            try {
              var o2 = findOpts();
              if (o2.length) choose(o2);
              else if (qTries <= 3) qdiag('secenek yok; metinler: ' + leafDump());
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
      if (now - pageStart > 25000 && /offline|çevrimdışı|cevrimdisi/i.test((document.body && document.body.innerText) || '')) {
        r.offline = true;
      }
    }
    r.quality = qDone;
    try { KickBridge.report(JSON.stringify(r)); } catch (e) {}
    clickStart();
    // Oturum boyunca koru: secilemediyse ya da Kick otomatige dondurduyse (yukseklik hedefin ustunde) tekrar uygula.
    if (v && !qBusy && qTries < 40 && now - pageStart > 8000 && now - qLast > 15000 &&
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
