/* Elite Intel site behaviour.
   Everything here is progressive enhancement: with JavaScript off, every word of every page is
   still in the HTML, so search engines see exactly what people see. */
(function () {
  'use strict';
  document.documentElement.classList.add('js');
  var reduced = window.matchMedia('(prefers-reduced-motion: reduce)').matches;
  var body = document.body;

  /* ── header: glass once you scroll; reading progress on docs pages ── */
  var header = document.querySelector('.site-header');
  var progress = document.querySelector('.progress');
  function onScroll() {
    if (header) header.classList.toggle('scrolled', window.scrollY > 24);
    if (progress) {
      var h = document.documentElement.scrollHeight - window.innerHeight;
      progress.style.width = (h > 0 ? (window.scrollY / h) * 100 : 0) + '%';
    }
  }
  window.addEventListener('scroll', onScroll, { passive: true });
  onScroll();

  /* ── mobile menu: the main nav on the home page, the docs drawer elsewhere ── */
  var menuBtn = document.querySelector('.menu-btn');
  var scrim = document.createElement('div');
  scrim.className = 'nav-scrim';
  body.appendChild(scrim);
  function closeMenu() {
    document.querySelectorAll('.main-nav.open, .docs-nav.open').forEach(function (n) { n.classList.remove('open'); });
    scrim.classList.remove('on');
  }
  if (menuBtn) menuBtn.addEventListener('click', function () {
    var target = document.querySelector(menuBtn.getAttribute('data-target'));
    if (!target) return;
    var open = target.classList.toggle('open');
    scrim.classList.toggle('on', open && target.classList.contains('docs-nav'));
  });
  scrim.addEventListener('click', closeMenu);
  document.querySelectorAll('.main-nav a, .docs-nav a').forEach(function (a) { a.addEventListener('click', closeMenu); });

  /* ── language menu closes when you click elsewhere ── */
  document.addEventListener('click', function (e) {
    document.querySelectorAll('.lang-menu[open]').forEach(function (d) { if (!d.contains(e.target)) d.removeAttribute('open'); });
  });

  /* ── download button names the visitor's OS ── */
  var ua = navigator.userAgent;
  var os = /Android/.test(ua) ? null : /Linux|X11/.test(ua) ? 'Linux' : /Windows/.test(ua) ? 'Windows' : null;
  var forOs = body.getAttribute('data-download-for');
  if (os && forOs) document.querySelectorAll('[data-os-label]').forEach(function (el) { el.textContent = forOs.replace('{os}', os); });

  /* ── reveal on scroll ── */
  var reveals = document.querySelectorAll('.reveal');
  if ('IntersectionObserver' in window) {
    var io = new IntersectionObserver(function (es) {
      es.forEach(function (e) { if (e.isIntersecting) { e.target.classList.add('in'); io.unobserve(e.target); } });
    }, { rootMargin: '0px 0px -8% 0px' });
    reveals.forEach(function (el) { io.observe(el); });
  } else {
    reveals.forEach(function (el) { el.classList.add('in'); });
  }

  /* ── HERO BACKDROP: the channel banner's room. Holo floor rushing toward you, rings turning
        overhead, dust rising, a sweep line. Port of YouTubeVocalizer's Backdrop.kt. ── */
  var cv = document.getElementById('backdrop');
  if (cv && cv.getContext) {
    var ctx = cv.getContext('2d');
    var W = 0, H = 0, running = true, t0 = performance.now();
    var motes = [], seed = 4447;
    function rnd() { seed = (seed * 16807) % 2147483647; return seed / 2147483647; }
    for (var i = 0; i < 110; i++) motes.push({ x: rnd(), y: rnd(), s: 4 + rnd() * 14, r: .5 + rnd() * 1.2, p: 3 + rnd() * 6, ph: rnd() });
    function size() {
      var dpr = Math.min(window.devicePixelRatio || 1, 2);
      W = cv.clientWidth; H = cv.clientHeight;
      cv.width = W * dpr; cv.height = H * dpr;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    }
    function wave(t, period, phase) { return .5 + .5 * Math.sin((t / period + phase) * Math.PI * 2); }
    var C = '0,229,255';
    function frame(now) {
      var t = (now - t0) / 1000;
      ctx.clearRect(0, 0, W, H);
      var horizon = H * 0.62, cx = W * 0.5;

      var g = ctx.createRadialGradient(cx, horizon, 0, cx, horizon, W * .5);
      g.addColorStop(0, 'rgba(' + C + ',.16)'); g.addColorStop(1, 'rgba(' + C + ',0)');
      ctx.fillStyle = g; ctx.fillRect(0, 0, W, H);

      ctx.lineWidth = 1;
      for (var k = -16; k <= 16; k++) {
        var x = cx + k * W * .09, a = .2 * (1 - Math.abs(k) / 18), ex = x * 1.8 - W * .4;
        var lg = ctx.createLinearGradient(cx, horizon, ex, H);
        lg.addColorStop(0, 'rgba(' + C + ',0)'); lg.addColorStop(1, 'rgba(' + C + ',' + a + ')');
        ctx.strokeStyle = lg; ctx.beginPath(); ctx.moveTo(cx, horizon); ctx.lineTo(ex, H); ctx.stroke();
      }
      for (var n = 0; n < 14; n++) {
        var f = (n + (t * .28) % 1) / 14, z = Math.pow(f, 2.6), y = horizon + (H - horizon) * z;
        ctx.strokeStyle = 'rgba(' + C + ',' + (.24 * z) + ')';
        ctx.lineWidth = .6 + z * 1.2;
        ctx.beginPath(); ctx.moveTo(0, y); ctx.lineTo(W, y); ctx.stroke();
      }
      ctx.lineWidth = 1; ctx.strokeStyle = 'rgba(' + C + ',.35)';
      ctx.beginPath(); ctx.moveTo(0, horizon); ctx.lineTo(W, horizon); ctx.stroke();

      for (var ring = 0; ring < 3; ring++) {
        var rx = W * (.36 + ring * .12), ry = H * (.46 + ring * .12);
        var turn = t * (ring % 2 ? -4 : 6) * Math.PI / 180, segs = 5 + ring * 2;
        ctx.lineWidth = 1.2 + ring * .5;
        for (var s = 0; s < segs; s++) {
          var st = turn + s * Math.PI * 2 / segs;
          ctx.strokeStyle = 'rgba(' + C + ',' + (.08 + .07 * wave(t, 7 + ring, s / segs)) + ')';
          ctx.beginPath(); ctx.ellipse(cx, horizon - H * .08, rx, ry, 0, st, st + Math.PI * 2 / segs * .55); ctx.stroke();
        }
      }

      for (var m = 0; m < motes.length; m++) {
        var mo = motes[m], my = ((mo.y * H - t * mo.s) % H + H) % H;
        ctx.fillStyle = 'rgba(184,246,255,' + (.08 + .32 * wave(t, mo.p, mo.ph)) + ')';
        ctx.beginPath(); ctx.arc(mo.x * W, my, mo.r, 0, Math.PI * 2); ctx.fill();
      }

      var sy = (t % 9) / 9 * H, sg = ctx.createLinearGradient(0, sy - 50, 0, sy);
      sg.addColorStop(0, 'rgba(' + C + ',0)'); sg.addColorStop(1, 'rgba(' + C + ',.05)');
      ctx.fillStyle = sg; ctx.fillRect(0, sy - 50, W, 50);
      ctx.strokeStyle = 'rgba(' + C + ',.12)'; ctx.beginPath(); ctx.moveTo(0, sy); ctx.lineTo(W, sy); ctx.stroke();

      var vg = ctx.createRadialGradient(cx, H / 2, Math.min(W, H) * .3, cx, H / 2, Math.max(W, H) * .75);
      vg.addColorStop(0, 'rgba(2,5,9,0)'); vg.addColorStop(1, 'rgba(2,5,9,.85)');
      ctx.fillStyle = vg; ctx.fillRect(0, 0, W, H);

      if (running && !reduced) requestAnimationFrame(frame);
    }
    size();
    window.addEventListener('resize', function () { size(); if (reduced) requestAnimationFrame(frame); });
    // Stop drawing when the hero is off screen: no fan noise for a web page.
    if ('IntersectionObserver' in window) {
      new IntersectionObserver(function (es) {
        var vis = es[0].isIntersecting;
        if (vis && !running && !reduced) { running = true; requestAnimationFrame(frame); }
        running = vis;
      }).observe(cv);
    }
    requestAnimationFrame(frame);
  }

  /* ── comms readout: VEGA talking, line by line ── */
  var comms = document.querySelector('.comms-body');
  if (comms) {
    var lines = comms.querySelectorAll('.comms-line');
    if (reduced) lines.forEach(function (l) { l.classList.add('shown'); });
    else {
      var idx = 0;
      (function next() {
        if (idx >= lines.length) {
          setTimeout(function () { lines.forEach(function (l) { l.classList.remove('shown'); }); idx = 0; setTimeout(next, 700); }, 5200);
          return;
        }
        var line = lines[idx++], say = line.querySelector('.say');
        var full = say.getAttribute('data-say') || say.textContent;
        say.setAttribute('data-say', full);
        line.classList.add('shown');
        if (line.classList.contains('vega')) {
          var c = 0, caret = document.createElement('span');
          caret.className = 'caret'; say.textContent = '';
          (function type() {
            say.textContent = full.slice(0, ++c); say.appendChild(caret);
            if (c < full.length) setTimeout(type, 18 + Math.random() * 22);
            else { caret.remove(); setTimeout(next, 1100); }
          })();
        } else { say.textContent = full; setTimeout(next, 900); }
      })();
    }
  }

  /* ── clips: silent loops that play while in view; a click pauses, and less motion means they wait for one ── */
  document.querySelectorAll('video.clip').forEach(function (v) {
    var wanted = !reduced, inView = false;
    v.muted = true;
    function update() {
      if (wanted && inView) { var p = v.play(); if (p) p.catch(function () {}); } else v.pause();
    }
    if (v.controls) {
      // The player bar has its own buttons: remember what the visitor chose, so scrolling back does not undo it.
      v.addEventListener('play', function () { wanted = true; });
      v.addEventListener('pause', function () { if (inView) wanted = false; });
    } else {
      v.addEventListener('click', function (e) { e.preventDefault(); wanted = v.paused; inView = true; update(); });
    }
    if (!('IntersectionObserver' in window)) { inView = true; update(); return; }
    new IntersectionObserver(function (es) { inView = es[es.length - 1].isIntersecting; update(); }, { threshold: .25 }).observe(v);
  });

  /* ── videos: a thumbnail link until clicked, then the player (youtube-nocookie) ── */
  document.querySelectorAll('a.yt[data-id]').forEach(function (a) {
    a.addEventListener('click', function (e) {
      e.preventDefault();
      var f = document.createElement('iframe');
      f.src = 'https://www.youtube-nocookie.com/embed/' + a.getAttribute('data-id') + '?autoplay=1';
      f.title = a.getAttribute('aria-label') || 'YouTube video';
      f.allow = 'autoplay; encrypted-media; picture-in-picture; fullscreen';
      f.allowFullscreen = true;
      a.replaceWith(f);
    });
  });

  /* ── docs: copy buttons, language tags, question callouts, contents scrollspy ── */
  var md = document.querySelector('.md');
  if (md) {
    var copyLbl = body.getAttribute('data-copy') || 'Copy', copiedLbl = body.getAttribute('data-copied') || 'Copied';
    md.querySelectorAll('pre').forEach(function (pre) {
      var code = pre.querySelector('code');
      var lang = code && (code.className.match(/language-(\w+)/) || [])[1];
      if (lang) { var tag = document.createElement('span'); tag.className = 'lang-tag'; tag.textContent = lang; pre.appendChild(tag); }
      if (!navigator.clipboard) return;
      var btn = document.createElement('button');
      btn.className = 'copy'; btn.type = 'button'; btn.textContent = copyLbl;
      btn.addEventListener('click', function () {
        navigator.clipboard.writeText((code || pre).innerText).then(function () {
          btn.textContent = copiedLbl; btn.classList.add('done');
          setTimeout(function () { btn.textContent = copyLbl; btn.classList.remove('done'); }, 1600);
        });
      });
      pre.appendChild(btn);
    });
    // A callout that opens with a bold question ("Game and model on one PC?") is a tip, not a warning.
    md.querySelectorAll('blockquote').forEach(function (q) {
      var s = q.querySelector('p:first-child > strong:first-child');
      if (s && /[?？]$/.test(s.textContent.trim())) q.classList.add('tip');
    });
    var tocLinks = document.querySelectorAll('.docs-toc a');
    if (tocLinks.length && 'IntersectionObserver' in window) {
      var spy = new IntersectionObserver(function (es) {
        es.forEach(function (e) {
          if (e.isIntersecting) tocLinks.forEach(function (l) { l.classList.toggle('on', l.getAttribute('href') === '#' + e.target.id); });
        });
      }, { rootMargin: '0px 0px -70% 0px' });
      md.querySelectorAll('h2[id], h3[id]').forEach(function (h) { spy.observe(h); });
    }
  }

  /* ── sidebar filter ── */
  var filter = document.querySelector('.nav-filter');
  if (filter) filter.addEventListener('input', function () {
    var q = filter.value.trim().toLowerCase();
    document.querySelectorAll('.docs-nav details').forEach(function (d) {
      var any = false;
      d.querySelectorAll('.grp a').forEach(function (a) {
        var hit = !q || a.textContent.toLowerCase().indexOf(q) >= 0;
        a.classList.toggle('hide', !hit); any = any || hit;
      });
      d.classList.toggle('hide', !any);
      if (q && any) d.open = true;
    });
  });

  /* ── SEARCH (Ctrl/⌘+K or /): page titles and every h2/h3, from search-index.js ── */
  var pal = document.querySelector('.palette-scrim');
  if (pal) {
    var input = pal.querySelector('input'), list = pal.querySelector('ul');
    var sel = 0, hits = [], entries = null, sections = {};
    function esc(s) { return s.replace(/[&<>"]/g, function (c) { return { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' }[c]; }); }
    function load(done) {
      if (entries) return done();
      var sc = document.createElement('script');
      sc.src = pal.getAttribute('data-index');
      sc.onload = function () {
        var idx = window.SEARCH_INDEX || { pages: [], sections: {} };
        sections = idx.sections; entries = [];
        idx.pages.forEach(function (p) {
          entries.push({ t: p.t, u: p.u, s: p.s, page: true });
          p.h.forEach(function (h) { entries.push({ t: p.t + ' › ' + h[0], u: p.u + '#' + h[1], s: p.s }); });
        });
        done();
      };
      sc.onerror = function () { entries = []; done(); };
      document.head.appendChild(sc);
    }
    // One pass over the raw text, escaping each piece, so a word never matches inside a tag.
    function mark(text, words) {
      words = words.filter(Boolean);
      if (!words.length) return esc(text);
      var re = new RegExp('(' + words.map(function (w) { return w.replace(/[.*+?^${}()|[\]\\]/g, '\\$&'); }).join('|') + ')', 'ig');
      return text.split(re).map(function (part, i) { return i % 2 ? '<mark>' + esc(part) + '</mark>' : esc(part); }).join('');
    }
    function render() {
      var q = input.value.trim().toLowerCase(), words = q.split(/\s+/);
      hits = (entries || []).filter(function (e) {
        if (!q) return e.page;
        var t = e.t.toLowerCase();
        return words.every(function (w) { return t.indexOf(w) >= 0; });
      });
      hits.sort(function (a, b) { return (b.page ? 1 : 0) - (a.page ? 1 : 0); });
      hits = hits.slice(0, 14);
      sel = Math.min(sel, Math.max(hits.length - 1, 0));
      list.innerHTML = hits.map(function (e, i) {
        return '<li class="' + (i === sel ? 'sel' : '') + '"><a class="sec-' + e.s + '" href="' + esc(e.u) + '">' +
          mark(e.t, q ? words : []) + '<span class="sec-tag">' + esc(sections[e.s] || '') + '</span></a></li>';
      }).join('') || '<li><a>' + esc(pal.getAttribute('data-empty') || '') + '</a></li>';
    }
    function open() {
      pal.classList.add('open'); input.value = ''; sel = 0; input.focus();
      load(render);
    }
    function close() { pal.classList.remove('open'); }
    document.querySelectorAll('[data-palette]').forEach(function (b) { b.addEventListener('click', open); });
    pal.addEventListener('click', function (e) { if (e.target === pal) close(); });
    list.addEventListener('click', function (e) { if (e.target.closest('a[href]')) close(); });
    input.addEventListener('input', function () { sel = 0; render(); });
    document.addEventListener('keydown', function (e) {
      var typing = /INPUT|TEXTAREA|SELECT/.test(document.activeElement.tagName);
      if ((e.key === 'k' && (e.ctrlKey || e.metaKey)) || (e.key === '/' && !typing)) { e.preventDefault(); open(); return; }
      if (e.key === 'Escape') { close(); closeMenu(); return; }
      if (!pal.classList.contains('open')) return;
      if (e.key === 'ArrowDown') { sel = Math.min(sel + 1, hits.length - 1); render(); e.preventDefault(); }
      else if (e.key === 'ArrowUp') { sel = Math.max(sel - 1, 0); render(); e.preventDefault(); }
      else if (e.key === 'Enter' && hits[sel]) { location.href = hits[sel].u; close(); }
    });
  }
})();
