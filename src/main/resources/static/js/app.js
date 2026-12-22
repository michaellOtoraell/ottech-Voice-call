/* Wires the join screen, chat and voice modules together. */
(function () {
  const $ = id => document.getElementById(id);
  const NAME_RE = /^[a-z0-9_.-]{2,30}$/;
  const STORE_KEY = 'ottech.call.user';
  let noticeTimer = null;

  function show(node, visible) {
    node.classList.toggle('d-none', !visible);
  }

  function notify(message) {
    const box = $('notice');
    box.textContent = message;
    show(box, true);
    clearTimeout(noticeTimer);
    noticeTimer = setTimeout(() => show(box, false), 5000);
  }

  function joinError(message) {
    const box = $('joinError');
    box.textContent = message;
    show(box, !!message);
  }

  function remember(name) {
    try { localStorage.setItem(STORE_KEY, name); } catch (e) { /* storage unavailable */ }
  }
  function recall() {
    try { return localStorage.getItem(STORE_KEY); } catch (e) { return null; }
  }
  function forget() {
    try { localStorage.removeItem(STORE_KEY); } catch (e) { /* storage unavailable */ }
  }

  /* ---------- Join / leave ---------- */

  async function enter(name) {
    joinError('');
    try {
      const user = await Api.join(name);
      remember(user.username);
      start(user.username);
    } catch (err) {
      joinError(err.message);
    }
  }

  function start(name) {
    show($('joinView'), false);
    show($('appView'), true);
    $('meName').textContent = name;
    $('connStatus').textContent = 'Connecting';

    Chat.start(name, { notify: notify, onCall: placeCall, onPeerChange: refreshCallButton });
    Voice.connect(name, {
      onConnection: onConnection,
      onRejected: onRejected,
      onUsers: onUsers,
      onIncoming: onIncoming,
      onState: onState
    });
  }

  function leave() {
    Voice.disconnect();
    Chat.stop();
    forget();
    show($('appView'), false);
    show($('joinView'), true);
    show($('callBar'), false);
    show($('incoming'), false);
    $('usernameInput').value = '';
  }

  /* ---------- Voice events ---------- */

  function onConnection(status) {
    $('connStatus').textContent = status === 'open' ? 'Online' : 'Reconnecting';
  }

  function onRejected() {
    leave();
    joinError('This username is already online in another tab or device. Use a different name.');
  }

  function onUsers(list) {
    Chat.setOnline(list);
    refreshCallButton();
  }

  function onIncoming(from) {
    $('incomingText').textContent = from + ' is calling you';
    show($('incoming'), true);
  }

  function onState(state, who, note) {
    show($('incoming'), false);
    if (state === 'idle') {
      show($('callBar'), false);
    } else {
      const labels = {
        calling: 'Calling ' + who + '...',
        connecting: 'Connecting to ' + who + '...',
        connected: 'In call with ' + who
      };
      $('callText').textContent = labels[state];
      show($('callBar'), true);
    }
    if (note) notify(note);
    refreshCallButton();
  }

  function placeCall(peer) {
    Voice.call(peer);
  }

  function refreshCallButton() {
    const peer = Chat.currentPeer();
    $('callBtn').disabled = !peer || !Chat.isOnline(peer) || Voice.busy();
  }

  /* ---------- Events ---------- */

  $('joinForm').addEventListener('submit', e => {
    e.preventDefault();
    const name = $('usernameInput').value.trim().toLowerCase();
    if (!NAME_RE.test(name)) {
      joinError('Use 2 to 30 characters: letters, digits, dot, dash or underscore.');
      return;
    }
    enter(name);
  });

  $('leaveBtn').addEventListener('click', leave);
  $('acceptBtn').addEventListener('click', () => {
    show($('incoming'), false);
    Voice.accept();
  });
  $('declineBtn').addEventListener('click', () => Voice.decline());
  $('hangupBtn').addEventListener('click', () => Voice.hangup());

  const saved = recall();
  if (saved) enter(saved);
})();
