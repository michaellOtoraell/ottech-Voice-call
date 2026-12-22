/* Thin wrapper around the REST endpoints. Every endpoint returns { success, message, data }. */
const Api = (() => {
  const enc = encodeURIComponent;

  async function request(path, options) {
    const res = await fetch(path, Object.assign({ headers: { 'Content-Type': 'application/json' } }, options));
    let body = null;
    try {
      body = await res.json();
    } catch (e) {
      /* non JSON response */
    }
    if (!res.ok || !body || body.success === false) {
      throw new Error((body && body.message) || 'Request failed (' + res.status + ')');
    }
    return body.data;
  }

  return {
    join: username => request('/api/chat/users/join', { method: 'POST', body: JSON.stringify({ username }) }),
    users: () => request('/api/chat/users'),
    send: (sender, recipient, content) =>
      request('/api/chat/messages', { method: 'POST', body: JSON.stringify({ sender, recipient, content }) }),
    conversation: (viewer, peer, afterId) =>
      request('/api/chat/messages?viewer=' + enc(viewer) + '&peer=' + enc(peer) + '&afterId=' + afterId),
    unread: user => request('/api/chat/messages/unread?user=' + enc(user)),
    online: () => request('/api/voice/online'),
    voiceConfig: () => request('/api/voice/config')
  };
})();
