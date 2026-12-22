/*
 * Chat UI: people list, conversation, sending. Uses the REST endpoints and polling.
 * Options: notify(message), onCall(peer), onPeerChange(peer)
 */
const Chat = (() => {
  const $ = id => document.getElementById(id);

  let me = null;
  let peer = null;
  let lastId = 0;
  let users = [];
  let unread = {};
  let online = new Set();
  let listTimer = null;
  let threadTimer = null;
  let polling = false;
  let opts = {};

  function el(tag, cls, text) {
    const node = document.createElement(tag);
    if (cls) node.className = cls;
    if (text !== undefined) node.textContent = text;
    return node;
  }

  function start(username, options) {
    me = username;
    opts = options || {};
    $('messageForm').onsubmit = submit;
    $('backBtn').onclick = closeThread;
    $('callBtn').onclick = () => {
      if (peer && opts.onCall) opts.onCall(peer);
    };
    $('userSearch').oninput = renderUsers;
    refreshList();
    listTimer = setInterval(refreshList, 5000);
  }

  function stop() {
    clearInterval(listTimer);
    clearInterval(threadTimer);
    me = null;
    peer = null;
    lastId = 0;
    users = [];
    unread = {};
    online = new Set();
    $('userList').replaceChildren();
    $('messages').replaceChildren();
    $('userSearch').value = '';
    showThread(false);
  }

  /* ---------- People list ---------- */

  async function refreshList() {
    if (!me) return;
    try {
      const [all, counts] = await Promise.all([Api.users(), Api.unread(me)]);
      users = all.filter(u => u.username !== me);
      unread = counts;
      if (peer) unread[peer] = 0;
      renderUsers();
    } catch (e) {
      if (opts.notify) opts.notify(e.message);
    }
  }

  function renderUsers() {
    const term = $('userSearch').value.trim().toLowerCase();
    const list = users
      .filter(u => u.username.includes(term))
      .sort((a, b) => (online.has(b.username) - online.has(a.username)) || a.username.localeCompare(b.username));

    const box = $('userList');
    box.replaceChildren();

    list.forEach(u => {
      const isOnline = online.has(u.username);
      const item = el('button', 'user-item' + (u.username === peer ? ' active' : ''));
      item.type = 'button';
      item.appendChild(el('span', 'dot' + (isOnline ? ' on' : '')));

      const meta = el('div', 'user-meta');
      meta.appendChild(el('span', 'user-name', u.username));
      meta.appendChild(el('span', 'user-state', isOnline ? 'Online' : 'Offline'));
      item.appendChild(meta);

      const count = unread[u.username] || 0;
      if (count > 0) item.appendChild(el('span', 'count', String(count)));

      item.onclick = () => openThread(u.username);
      box.appendChild(item);
    });

    $('userEmpty').classList.toggle('d-none', users.length > 0);
  }

  function setOnline(list) {
    online = new Set(list);
    renderUsers();
    updatePeerStatus();
    // someone who just joined may not be in the people list yet
    if (list.some(n => n !== me && !users.some(u => u.username === n))) refreshList();
  }

  /* ---------- Conversation ---------- */

  function showThread(open) {
    $('appView').classList.toggle('thread-open', open);
    $('threadPane').classList.toggle('d-none', !open);
    $('threadPlaceholder').classList.toggle('d-none', open);
  }

  function updatePeerStatus() {
    $('peerStatus').textContent = peer ? (online.has(peer) ? 'Online' : 'Offline') : '';
  }

  function openThread(name) {
    clearInterval(threadTimer);
    peer = name;
    lastId = 0;
    polling = false;
    $('messages').replaceChildren();
    $('peerName').textContent = name;
    updatePeerStatus();
    showThread(true);
    renderUsers();
    poll();
    threadTimer = setInterval(poll, 2500);
    if (opts.onPeerChange) opts.onPeerChange(peer);
    if (window.matchMedia('(min-width: 768px)').matches) $('messageInput').focus();
  }

  function closeThread() {
    clearInterval(threadTimer);
    peer = null;
    showThread(false);
    renderUsers();
    if (opts.onPeerChange) opts.onPeerChange(null);
  }

  async function poll() {
    if (!peer || polling) return;
    polling = true;
    const target = peer;
    try {
      const msgs = await Api.conversation(me, target, lastId);
      if (target !== peer) return;
      const fresh = msgs.filter(m => m.id > lastId);
      if (fresh.length) {
        append(fresh);
        lastId = fresh[fresh.length - 1].id;
      }
      if (unread[target]) {
        unread[target] = 0;
        renderUsers();
      }
    } catch (e) {
      /* ignore transient polling errors */
    } finally {
      polling = false;
    }
  }

  function append(msgs) {
    const box = $('messages');
    const nearBottom = box.scrollHeight - box.scrollTop - box.clientHeight < 80;
    const wasEmpty = box.children.length === 0;

    msgs.forEach(m => {
      const row = el('div', 'msg ' + (m.sender === me ? 'mine' : 'theirs'));
      row.appendChild(el('div', 'bubble', m.content));
      row.appendChild(el('div', 'stamp', formatTime(m.createdAt)));
      box.appendChild(row);
    });

    if (wasEmpty || nearBottom || msgs.some(m => m.sender === me)) box.scrollTop = box.scrollHeight;
  }

  function formatTime(iso) {
    return new Date(iso).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  async function submit(e) {
    e.preventDefault();
    const input = $('messageInput');
    const text = input.value.trim();
    if (!text || !peer) return;
    input.value = '';
    try {
      await Api.send(me, peer, text);
      await poll();
    } catch (err) {
      input.value = text;
      if (opts.notify) opts.notify(err.message);
    }
  }

  return {
    start,
    stop,
    setOnline,
    currentPeer: () => peer,
    isOnline: name => online.has(name)
  };
})();
