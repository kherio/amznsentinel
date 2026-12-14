(function () {
  if (!window.AmznKiller) window.AmznKiller = {};
  if (window.AmznKiller.blockAds) return;

  var BADGE_ID = 'amznkiller-badge';
  var RECOUNT_DELAY_MS = 600;
  var observer = null;
  var timer = null;

  function matches(rules) {
    var found = new Set();
    var perRule = [];
    rules.forEach(function (rule) {
      var nodes;
      try {
        nodes = document.querySelectorAll(rule);
      } catch (e) {
        return;
      }
      if (!nodes.length) return;
      perRule.push(nodes.length + ' \u00d7 ' + rule);
      nodes.forEach(function (node) { found.add(node); });
    });
    // a match inside another match is the same block on screen
    var outermost = 0;
    found.forEach(function (node) {
      for (var p = node.parentElement; p; p = p.parentElement) {
        if (found.has(p)) return;
      }
      outermost++;
    });
    return { total: outermost, perRule: perRule };
  }

  function badge() {
    var b = document.getElementById(BADGE_ID);
    if (b) return b;
    b = document.createElement('div');
    b.id = BADGE_ID;
    b.style.cssText = 'position:fixed;left:8px;bottom:72px;z-index:2147483647;max-width:90%;max-height:50%;' +
      'overflow:auto;padding:8px 12px;border-radius:16px;background:#111;color:#fff;' +
      'font:13px/1.5 sans-serif;white-space:pre-wrap;word-break:break-all';
    b.addEventListener('click', function (e) {
      e.preventDefault();
      e.stopPropagation();
      b.setAttribute('data-open', b.getAttribute('data-open') === '1' ? '0' : '1');
      update(b._rules, b._label);
    });
    document.body.appendChild(b);
    return b;
  }

  function update(rules, label) {
    if (!document.body) return;
    var b = badge();
    b._rules = rules;
    b._label = label;
    var result = matches(rules);
    var text = label.replace('%d', result.total);
    if (b.getAttribute('data-open') === '1') text += '\n' + result.perRule.join('\n');
    // writing only on change keeps the observer from feeding itself
    if (b.textContent !== text) b.textContent = text;
  }

  function stopCounting() {
    if (observer) observer.disconnect();
    observer = null;
    clearTimeout(timer);
    timer = null;
    var b = document.getElementById(BADGE_ID);
    if (b) b.remove();
  }

  function startCounting(rules, label) {
    stopCounting();
    function schedule() {
      if (timer) return;
      timer = setTimeout(function () {
        timer = null;
        update(rules, label);
      }, RECOUNT_DELAY_MS);
    }
    // pages keep loading sections as you scroll
    observer = new MutationObserver(schedule);
    observer.observe(document.documentElement, { childList: true, subtree: true });
    update(rules, label);
  }

  window.AmznKiller.blockAds = function (args) {
    var css = args.css || '';
    var expected = args.expectedRules || 0;
    var hash = String(args.hash || 0);
    var validate = !!args.validate;

    var s = document.getElementById('amznkiller');
    if (!s) {
      s = document.createElement('style');
      s.id = 'amznkiller';
      (document.head || document.documentElement).appendChild(s);
    }
    var prev = s.getAttribute('data-amznkiller-hash');
    if (prev !== hash) {
      s.setAttribute('data-amznkiller-hash', hash);
      s.textContent = css;
    }

    if (args.highlight) {
      startCounting(args.rules || [], args.label || '%d');
    } else {
      stopCounting();
    }

    if (!validate) return null;

    try {
      var parsed = 0;
      if (s.sheet && s.sheet.cssRules) parsed = s.sheet.cssRules.length;
      return {
        ok: parsed === expected,
        expected: expected,
        parsed: parsed,
        delta: expected - parsed
      };
    } catch (e) {
      return { ok: false, expected: expected, error: String(e) };
    }
  };
})();
