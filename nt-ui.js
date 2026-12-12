/* NutterTools shared UI: two themes (light / black), one page width, one button style. */
(function () {
  var KEY = 'nt-theme', body = document.body;
  var PREFIXES = ['page-theme-', 'theme-mode-', 'gen-theme-', 'theme-'];
  var theme = 'light';
  try {
    var saved = localStorage.getItem(KEY) || (matchMedia('(prefers-color-scheme: dark)').matches ? 'black' : 'light');
    theme = saved === 'light' ? 'light' : 'black';
  } catch (e) {}

  var light = '--bg-page:#e6ecf5;--card-bg:#e6ecf5;--canvas-stage:#dde4ef;--text-page:#1e293b;--muted:#475569;' +
    '--accent:#0284c7;--heading-color:#0284c7;--shade:#c3ccd9;--shine:#fff;--line:rgba(0,0,0,.06)';
  var black = '--bg-page:#1b1f27;--card-bg:#1b1f27;--canvas-stage:#15181f;--text-page:#f1f5f9;--muted:#94a3b8;' +
    '--accent:#38bdf8;--heading-color:#38bdf8;--shade:#111419;--shine:#252a35;--line:rgba(255,255,255,.06)';
  var shared = '--inner-card:var(--card-bg);--elevated-bg:var(--card-bg);--input-bg:var(--card-bg);--app-bg:var(--card-bg);' +
    '--btn-secondary-bg:var(--card-bg);--text-muted:var(--muted);--muted-text:var(--muted);--primary-color:var(--accent);' +
    '--neu-out:7px 7px 14px var(--shade),-7px -7px 14px var(--shine);--neu-out-sm:4px 4px 9px var(--shade),-4px -4px 9px var(--shine);' +
    '--neu-in:inset 4px 4px 9px var(--shade),inset -4px -4px 9px var(--shine);--neu-in-sm:inset 2px 2px 5px var(--shade),inset -2px -2px 5px var(--shine)';
  var vars = function (list) { return (list + ';' + shared).replace(/;/g, '!important;') + '!important'; };
  var gen = '--gen-bg:var(--bg-page);--gen-card:var(--card-bg);--gen-inner:var(--card-bg);--gen-input:var(--card-bg);--gen-text:var(--text-page);--gen-muted:var(--muted)';

  var B = ':is(.btn,.btn-secondary,.btn-top-secondary,.btn-action,.btn-top-new,.tool-btn,.icon-btn,.neu-btn,.btn-helper,.chip-btn,.zoom-btn,.speed-btn,.btn-save-pref-action,.btn-reset-pref,.settings-save-btn,.settings-reset-btn,#nt-bar a,#nt-bar button)';
  var P = ':is(.btn-primary,.btn-main,.btn-save,.settings-save-btn)';
  var W = ':is(.app,.wrap,.app-shell,.app-container)';
  var css =
    'html body.nt-light{' + vars(light) + ';' + gen.replace(/;/g, '!important;') + '!important}' +
    'html body.nt-black{' + vars(black) + ';' + gen.replace(/;/g, '!important;') + '!important}' +
    '@media screen{' +
    'html body{background:var(--bg-page)!important;color:var(--text-page);font-family:"Segoe UI",system-ui,-apple-system,sans-serif!important;flex-direction:column!important;justify-content:flex-start!important}' +
    'html body:not(.nopad){margin:0!important;padding:16px!important}' +
    'body :is(button,input,select,textarea){font-family:inherit!important}' +
    'body :is(input:not([type=checkbox],[type=radio],[type=range],[type=color]),select,textarea){border-radius:10px!important}' +
    'body :is(.card,.panel,.action-card,.settings-panel){border-radius:16px!important}' +
    'body ' + B + '{border-radius:12px!important;border:1px solid var(--line)!important;font-weight:600!important;cursor:pointer;background:var(--card-bg)!important;color:var(--text-page)!important;box-shadow:var(--neu-out-sm)!important}' +
    'body ' + B + ':is(:active,.active){box-shadow:var(--neu-in-sm)!important;color:var(--accent)!important}' +
    'body ' + B + ':is(.btn-danger,.btn-danger-clear,.danger){color:#ef4444!important}' +
    'body ' + P + P + '{border-radius:12px!important;background:var(--accent)!important;color:#fff!important;font-weight:600!important}' +
    'body.nt-black ' + P + P + '{color:#030712!important}' +
    '#nt-bar{display:flex;justify-content:space-between;align-items:center;gap:12px;width:100%;max-width:1280px;box-sizing:border-box;margin:0 auto 16px;grid-column:1/-1;flex:0 0 auto}' +
    '#nt-bar a,#nt-bar button{display:inline-flex;align-items:center;justify-content:center;height:40px;padding:0 16px;text-decoration:none;font-size:14px}' +
    '#nt-bar button{width:44px;padding:0;font-size:18px}' +
    /* page-specific theme and size controls are replaced by the shared ones */
    '#themeBtn,#themeToggleBtn,.theme-pill,.neu-toggle-track:has(#btnThemeDark,#btnThemeBlack,#themeDarkBtn),' +
    ':is(#pageThemeSelect,#appThemeSelect,#genThemeSelect,#screenSizeSelect,#genSizeSelect),' +
    'label:has(+ :is(#pageThemeSelect,#appThemeSelect,#genThemeSelect,#screenSizeSelect,#genSizeSelect)),' +
    '.settings-row:has(> :is(#pageThemeSelect,#appThemeSelect,#screenSizeSelect)){display:none!important}' +
    '}' +
    '@media screen and (min-width:900px){html body ' + W + '{width:100%!important;max-width:1280px!important;margin-left:auto!important;margin-right:auto!important;box-sizing:border-box!important;padding:0!important;background:transparent!important;box-shadow:none!important;border:0!important}' +
    /* the wrapper has no padding here, so the sticky totals must not be pulled up over the back button */
    'html body .app>.sticky-total-bar{margin:0 0 20px!important;border-radius:16px!important}}' +
    /* phones: nested cards give up side space so the details keep their width */
    '@media screen and (max-width:600px){' +
    'html body:not(.nopad){padding:8px!important}' +
    'html body ' + W + '{width:100%!important;max-width:100%!important;margin-left:0!important;margin-right:0!important;padding-left:0!important;padding-right:0!important;background:transparent!important;box-shadow:none!important;border:0!important;box-sizing:border-box!important}' +
    'body :is(.card,.neu-card,.panel,.panel-card,.panel-body,.section,.action-card,.official-accordion-body,.item-card,.denom-card,.deduct-card,.price-box-wrapper,.editor-column-box,.item-row-flex,.rem-common-box,.rem-toolbar,.grid-toolbar,.filter-bar,.ledger-filter-bar,.flow-item,.custom-field-card,.adjustment-card,.header-box):not(.slip *){padding-left:8px!important;padding-right:8px!important;margin-left:0!important;margin-right:0!important}' +
    '}' +
    '@media print{#nt-bar{display:none!important}}';

  var style = document.createElement('style');
  style.textContent = css;
  document.head.appendChild(style);

  var bar = document.createElement('div');
  bar.id = 'nt-bar';
  bar.innerHTML = '<a href="../index.html">← NutterTools</a><button type="button" title="Light / Black" aria-label="Switch between light and black theme"></button>';
  body.insertBefore(bar, body.firstChild);
  var button = bar.querySelector('button');

  function apply() {
    var other = theme === 'light' ? 'black' : 'light';
    var add = PREFIXES.map(function (p) { return p + theme; }).concat('nt-' + theme);
    var drop = ['nt-' + other];
    PREFIXES.forEach(function (p) { drop.push(p + other, p + 'dark'); });
    (theme === 'black' ? add : drop).push('dark');
    // only touch classes that differ, so the observer below does not loop
    add.forEach(function (c) { if (!body.classList.contains(c)) body.classList.add(c); });
    drop.forEach(function (c) { if (body.classList.contains(c)) body.classList.remove(c); });
    button.textContent = theme === 'light' ? '🌙' : '☀️';
  }
  apply();
  new MutationObserver(apply).observe(body, { attributes: true, attributeFilter: ['class'] });

  button.addEventListener('click', function () {
    theme = theme === 'light' ? 'black' : 'light';
    try { localStorage.setItem(KEY, theme); } catch (e) {}
    apply();
  });
  addEventListener('storage', function (e) {
    if (e.key === KEY && e.newValue) { theme = e.newValue === 'light' ? 'light' : 'black'; apply(); }
  });

  // receipts saved with the removed "dark" style move to "black"
  addEventListener('load', function () {
    setTimeout(function () {
      document.querySelectorAll('#themeOption,#slipThemeSelect').forEach(function (s) {
        if (s.selectedIndex === -1 || document.querySelector('.slip.theme-dark')) {
          s.value = 'black';
          s.dispatchEvent(new Event('change'));
        }
      });
    }, 300);
  });
})();
