(function () {
  'use strict';
  var DATA = window.__API_DATA__ || {};
  var T0 = window.__CAPTURE_EPOCH__ || Date.now();

  var NativeDate = Date;
  function FrozenDate() {
    if (!(this instanceof FrozenDate)) return new NativeDate(T0).toString();
    if (arguments.length === 0) return new NativeDate(T0);
    return new (Function.prototype.bind.apply(NativeDate, [null].concat([].slice.call(arguments))))();
  }
  FrozenDate.prototype = NativeDate.prototype;
  FrozenDate.now = function () { return T0; };
  FrozenDate.parse = NativeDate.parse;
  FrozenDate.UTC = NativeDate.UTC;
  window.Date = FrozenDate;

  function normalize(input) {
    try {
      var u = new URL(input, window.location.href);
      return u.pathname + u.search;
    } catch (e) { return String(input || ''); }
  }

  function pick(method, path) {
    if (Object.prototype.hasOwnProperty.call(DATA, method + ' ' + path)) return DATA[method + ' ' + path];
    var base = path.split('?')[0];
    if (Object.prototype.hasOwnProperty.call(DATA, method + ' ' + base)) return DATA[method + ' ' + base];
    for (var k in DATA) {
      if (!Object.prototype.hasOwnProperty.call(DATA, k)) continue;
      if (k.indexOf(method + ' ') !== 0) continue;
      if (k.slice(method.length + 1).split('?')[0] === base) return DATA[k];
    }
    return null;
  }

  function reply(text) {
    return new Response(text, { status: 200, headers: { 'Content-Type': 'application/json;charset=UTF-8' } });
  }

  window.fetch = function (input, init) {
    var url = typeof input === 'string' ? input : (input && input.url) || '';
    var method = String((init && init.method) || (input && input.method) || 'GET').toUpperCase();
    var body = pick(method, normalize(url));
    if (body === null) body = JSON.stringify({ code: 200, msg: 'success', data: null });
    return Promise.resolve(reply(body));
  };

  var ROUTE = {
    '/': 'home.html', '/login': 'index.html', '/monitor': 'monitor.html', '/event': 'event.html',
    '/alert': 'alert.html', '/elder': 'elder.html', '/device': 'device.html', '/replay': 'replay.html',
    '/stat': 'stat.html', '/user': 'user.html', '/log': 'log.html'
  };
  function mapRoute(href) {
    if (!href) return null;
    if (Object.prototype.hasOwnProperty.call(ROUTE, href)) return ROUTE[href];
    var m = /^\/event\/(\d+)(?:\?.*)?$/.exec(href);
    if (m) return 'event-' + m[1] + '.html';
    return null;
  }
  document.addEventListener('click', function (e) {
    var el = e.target;
    var a = el && el.closest ? el.closest('a[href]') : null;
    if (!a) return;
    var mapped = mapRoute(a.getAttribute('href'));
    if (mapped) {
      e.preventDefault();
      window.location.href = mapped;
    }
  }, true);
})();
