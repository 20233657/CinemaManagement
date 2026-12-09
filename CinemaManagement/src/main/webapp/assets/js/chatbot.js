/* Chatbot Cinema Đông Á: giao diện phía trình duyệt, gửi câu hỏi tới /chatbot */
(function () {
  var root = document.getElementById('cb-root');
  if (!root) return;
  var ctx = root.getAttribute('data-ctx') || '';
  var KEY = 'cinemadaChat';

  root.innerHTML =
    '<div class="cb-panel" id="cbPanel" role="dialog" aria-label="Chatbot hỗ trợ">' +
      '<div class="cb-head"><div class="cb-avatar">🎬</div><div><div class="cb-title">Trợ lý Cinema Đông Á</div><div class="cb-sub">Trả lời tự động 24/7</div></div>' +
      '<button type="button" class="cb-close" id="cbClose" aria-label="Đóng">&times;</button></div>' +
      '<div class="cb-body" id="cbBody"></div>' +
      '<div class="cb-chips" id="cbChips"></div>' +
      '<form class="cb-form" id="cbForm" autocomplete="off"><input type="text" id="cbInput" maxlength="300" placeholder="Nhập câu hỏi hoặc phản ánh của bạn...">' +
      '<button type="submit" aria-label="Gửi"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M3 20.5 21 12 3 3.5v6.7l11 1.8-11 1.8z"/></svg></button></form>' +
    '</div>' +
    '<button type="button" class="cb-fab" id="cbFab" aria-label="Mở chatbot"><svg viewBox="0 0 24 24" fill="currentColor"><path d="M4 3h16a2 2 0 0 1 2 2v11a2 2 0 0 1-2 2H9l-5 4v-4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2zm4 6v2h8V9zm0 4v2h5v-2z"/></svg><span class="cb-dot"></span></button>';

  var panel = document.getElementById('cbPanel'), body = document.getElementById('cbBody'),
      chips = document.getElementById('cbChips'), form = document.getElementById('cbForm'), input = document.getElementById('cbInput');
  var history = [];
  var pending = false;

  function save() { try { sessionStorage.setItem(KEY, JSON.stringify(history.slice(-40))); } catch (e) {} }
  function load() { try { return JSON.parse(sessionStorage.getItem(KEY) || '[]'); } catch (e) { return []; } }

  function addMsg(text, who, noSave) {
    var d = document.createElement('div');
    d.className = 'cb-msg ' + who;
    d.textContent = text;           // textContent: không chèn HTML từ người dùng / server
    body.appendChild(d);
    if (!noSave) { history.push({ t: 'm', who: who, text: text }); save(); }
    body.scrollTop = body.scrollHeight;
  }
  function addLinks(links, noSave) {
    if (!links || !links.length) return;
    var w = document.createElement('div'); w.className = 'cb-links';
    links.forEach(function (l) {
      var a = document.createElement('a'); a.className = 'cb-link'; a.textContent = l[0]; a.href = l[1];
      w.appendChild(a);
    });
    body.appendChild(w);
    if (!noSave) { history.push({ t: 'l', links: links }); save(); }
    body.scrollTop = body.scrollHeight;
  }
  function setChips(list) {
    chips.innerHTML = '';
    (list || []).forEach(function (s) {
      var b = document.createElement('button'); b.type = 'button'; b.className = 'cb-chip'; b.textContent = s;
      b.onclick = function () { send(s); };
      chips.appendChild(b);
    });
  }
  function typing(on) {
    var el = document.getElementById('cbTyping');
    if (on && !el) {
      el = document.createElement('div'); el.id = 'cbTyping'; el.className = 'cb-typing'; el.innerHTML = '<i></i><i></i><i></i><span style="margin-left:8px;font-size:12px;opacity:.7">Đang tra cứu dữ liệu…</span>';
      body.appendChild(el); body.scrollTop = body.scrollHeight;
    } else if (!on && el) el.remove();
  }

  function render(r) {
    addMsg(r.reply, 'bot');
    addLinks(r.links);
    setChips(r.suggestions);
    try { sessionStorage.setItem(KEY + 'Chips', JSON.stringify(r.suggestions || [])); } catch (e) {}
  }

  function send(text) {
    text = (text || '').trim();
    if (!text || pending) return;   // đang chờ trả lời thì không gửi chồng câu hỏi
    pending = true;
    addMsg(text, 'user');
    input.value = '';
    setChips([]);
    typing(true);
    var t0 = Date.now();
    var ctrl = window.AbortController ? new AbortController() : null;
    var abortTimer = setTimeout(function () { if (ctrl) ctrl.abort(); }, 130000);
    fetch(ctx + '/chatbot', {
      method: 'POST',
      signal: ctrl ? ctrl.signal : undefined,
      headers: { 'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8' },
      body: 'message=' + encodeURIComponent(text)
    }).then(function (res) { return res.json(); })
      .then(function (r) { clearTimeout(abortTimer); setTimeout(function () { typing(false); pending = false; render(r); }, Math.max(0, 450 - (Date.now() - t0))); })
      .catch(function () {
        clearTimeout(abortTimer);
        typing(false);
        pending = false;
        addMsg('Xin lỗi, mình đang không kết nối được. Bạn thử lại sau hoặc gọi hotline 1900 2606 nhé.', 'bot');
      });
  }

  function open() {
    panel.classList.add('open');
    if (!body.childElementCount) {
      var old = load();
      if (old.length) {
        old.forEach(function (h) { if (h.t === 'm') addMsg(h.text, h.who, true); else addLinks(h.links, true); });
        history = old;
        try { setChips(JSON.parse(sessionStorage.getItem(KEY + 'Chips') || '[]')); } catch (e) {}
      } else {
        fetch(ctx + '/chatbot').then(function (r) { return r.json(); }).then(render)
          .catch(function () { addMsg('Xin chào! Mình có thể giúp gì cho bạn?', 'bot'); });
      }
    }
    setTimeout(function () { input.focus(); }, 50);
    body.scrollTop = body.scrollHeight;
  }

  document.getElementById('cbFab').onclick = function () { panel.classList.contains('open') ? panel.classList.remove('open') : open(); };
  document.getElementById('cbClose').onclick = function () { panel.classList.remove('open'); };
  form.onsubmit = function (e) { e.preventDefault(); send(input.value); };
})();
