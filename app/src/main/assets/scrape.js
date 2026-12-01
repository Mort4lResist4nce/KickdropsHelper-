(function () {
  if (window.__kdhScrape) return;
  window.__kdhScrape = true;
  var RES = /^(categories|category|drops|search|browse|following|dashboard|community|settings|login|signup|terms-of-service|privacy-policy|api|clips|videos|subscriptions|support|about|gift|kicks|bounty|stats|events|livestreams|channels|home)$/i;
  var tries = 0;

  function collect() {
    var root = document.querySelector('main') || document;
    var seen = {}, out = [];
    [].slice.call(root.querySelectorAll('a[href]')).forEach(function (a) {
      var h = a.getAttribute('href') || '';
      var m = h.match(/^(?:https:\/\/kick\.com)?\/([A-Za-z0-9_\-]{2,40})\/?$/);
      if (!m || RES.test(m[1]) || seen[m[1].toLowerCase()]) return;
      seen[m[1].toLowerCase()] = 1;
      out.push({ slug: m[1], text: (a.innerText || '').replace(/\s+/g, ' ').trim().slice(0, 70) });
    });
    return out;
  }

  function done(list) {
    try {
      ScrapeBridge.streams(JSON.stringify({ list: list, url: location.href, title: document.title }));
    } catch (e) {}
  }

  function poll() {
    tries++;
    var l = collect();
    if (l.length >= 6 || tries >= 14) { done(l.slice(0, 30)); return; }
    setTimeout(poll, 1000);
  }
  setTimeout(poll, 1500);
})();
