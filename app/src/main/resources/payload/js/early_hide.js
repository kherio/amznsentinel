(function (args) {
  if (window !== window.top) return;
  if (!/(^|\.)amazon\.(com?\.)?[a-z]{2,3}$/.test(location.hostname)) return;

  function apply() {
    var root = document.head || document.documentElement;
    if (!root) return false;
    if (!document.getElementById('amznkiller')) {
      var s = document.createElement('style');
      s.id = 'amznkiller';
      s.setAttribute('data-amznkiller-hash', String(args.hash));
      s.textContent = args.css;
      root.appendChild(s);
    }
    return true;
  }

  if (apply()) return;
  var observer = new MutationObserver(function () {
    if (apply()) observer.disconnect();
  });
  observer.observe(document, { childList: true });
})