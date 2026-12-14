(function () {
  if (!window.AmznKiller) window.AmznKiller = {};
  if (window.AmznKiller.disableVideoAutoplay) return;

  window.AmznKiller.disableVideoAutoplay = function (args) {
    var enabled = !!(args && args.enabled);
    if (!enabled) {
      window.AmznKiller._autoplayOff = false;
      return null;
    }
    if (window.AmznKiller._autoplayOff) return null;
    window.AmznKiller._autoplayOff = true;

    var GESTURE_MS = 1000;
    var TAP_SLOP = 10;
    var CONTROL = '[class*="video" i],[aria-label*="video" i],[aria-label*="play" i]';
    var down = null;
    var tap = null;

    function record(e) {
      tap = { at: Date.now(), x: e.clientX, y: e.clientY, target: e.target };
    }
    // a scroll ends in pointercancel or moves past the slop, so it never records a tap
    document.addEventListener('pointerdown', function (e) {
      down = { x: e.clientX, y: e.clientY };
    }, true);
    document.addEventListener('pointercancel', function () { down = null; }, true);
    document.addEventListener('pointerup', function (e) {
      if (down && Math.abs(e.clientX - down.x) <= TAP_SLOP &&
          Math.abs(e.clientY - down.y) <= TAP_SLOP) record(e);
      down = null;
    }, true);
    document.addEventListener('click', record, true);
    document.addEventListener('keydown', function (e) {
      if (e.key === 'Enter' || e.key === ' ') tap = { at: Date.now(), target: e.target };
    }, true);

    // the tap must land on the video, or on something labelled as a video control
    function userInitiated(v) {
      if (!tap || Date.now() - tap.at >= GESTURE_MS) return false;
      var t = tap.target;
      if (t === v || (t && t.closest && t.closest(CONTROL))) return true;
      var r = v.getBoundingClientRect();
      return tap.x >= r.left && tap.x <= r.right && tap.y >= r.top && tap.y <= r.bottom;
    }

    function tame(v) {
      try {
        v.autoplay = false;
        v.removeAttribute('autoplay');
        if (!v.paused && !v.__amznkillerUserPlayed) v.pause();
      } catch (e) {}
    }
    function scan() {
      var vids = document.querySelectorAll('video');
      for (var i = 0; i < vids.length; i++) tame(vids[i]);
    }

    document.addEventListener('play', function (e) {
      var v = e.target;
      if (!v || v.tagName !== 'VIDEO') return;
      if (userInitiated(v)) v.__amznkillerUserPlayed = true;
      else if (!v.__amznkillerUserPlayed) v.pause();
    }, true);

    scan();
    new MutationObserver(scan).observe(
      document.body || document.documentElement,
      { childList: true, subtree: true },
    );
    return null;
  };
})();
