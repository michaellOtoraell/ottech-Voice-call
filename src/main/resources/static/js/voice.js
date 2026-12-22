/*
 * Voice calls: WebRTC for the audio, the Spring Boot WebSocket (/ws) for signaling.
 * Handlers: onConnection(status), onRejected(), onUsers(list), onIncoming(from), onState(state, who, note)
 * States: idle, calling, connecting, connected
 */
const Voice = (() => {
  let ws = null;
  let me = null;
  let handlers = {};
  let manualClose = false;
  let retryTimer = null;
  let queue = Promise.resolve();

  let pc = null;
  let peer = null;
  let localStream = null;
  let pendingOffer = null;
  let pendingIce = [];
  let remoteSet = false;
  let iceConfig = null;

  const audio = () => document.getElementById('remoteAudio');

  /* ---------- WebSocket ---------- */

  function connect(username, h) {
    me = username;
    handlers = h || {};
    manualClose = false;
    open();
  }

  function open() {
    const proto = location.protocol === 'https:' ? 'wss://' : 'ws://';
    const socket = new WebSocket(proto + location.host + '/ws?user=' + encodeURIComponent(me));
    ws = socket;

    socket.onopen = () => handlers.onConnection && handlers.onConnection('open');

    socket.onmessage = e => {
      let msg;
      try {
        msg = JSON.parse(e.data);
      } catch (err) {
        return;
      }
      queue = queue.then(() => handle(msg)).catch(err => console.error(err));
    };

    socket.onclose = e => {
      if (ws !== socket) return;
      handlers.onConnection && handlers.onConnection('closed');
      endCall('Disconnected from the server');
      if (manualClose) return;
      if (e.code === 1008) {
        handlers.onRejected && handlers.onRejected();
        return;
      }
      retryTimer = setTimeout(open, 3000);
    };
  }

  function disconnect() {
    manualClose = true;
    clearTimeout(retryTimer);
    hangup();
    if (ws) {
      ws.onclose = null;
      ws.close();
      ws = null;
    }
  }

  function send(msg) {
    if (ws && ws.readyState === WebSocket.OPEN) ws.send(JSON.stringify(msg));
  }

  /* ---------- Incoming signaling ---------- */

  async function handle(m) {
    switch (m.type) {
      case 'users':
        handlers.onUsers && handlers.onUsers(m.data);
        break;

      case 'offer':
        if (busy()) {
          send({ type: 'hangup', to: m.from }); // already in a call
          break;
        }
        pendingOffer = m;
        pendingIce = [];
        handlers.onIncoming && handlers.onIncoming(m.from);
        break;

      case 'answer':
        if (pc && m.from === peer) {
          await pc.setRemoteDescription(m.data);
          remoteSet = true;
          await flushIce();
          handlers.onState && handlers.onState('connecting', peer);
        }
        break;

      case 'ice':
        if (m.from === peer || (pendingOffer && pendingOffer.from === m.from)) {
          pendingIce.push(m.data);
          if (pc && remoteSet) await flushIce();
        }
        break;

      case 'hangup':
        if (m.from === peer || (pendingOffer && pendingOffer.from === m.from)) {
          endCall(m.from + ' ended the call');
        }
        break;
    }
  }

  async function flushIce() {
    while (pendingIce.length && pc) {
      try {
        await pc.addIceCandidate(pendingIce.shift());
      } catch (e) {
        console.warn('ICE candidate rejected', e);
      }
    }
  }

  /* ---------- Call control ---------- */

  function busy() {
    return !!pc || !!pendingOffer;
  }

  async function createPeer() {
    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      throw new Error('Microphone is not available. Open the app over https or on localhost.');
    }
    if (!iceConfig) iceConfig = await Api.voiceConfig();

    localStream = await navigator.mediaDevices.getUserMedia({ audio: true });

    const conn = new RTCPeerConnection({ iceServers: iceConfig.iceServers });
    pc = conn;
    localStream.getTracks().forEach(t => conn.addTrack(t, localStream));

    conn.ontrack = e => {
      audio().srcObject = e.streams[0];
      audio().play().catch(() => {});
    };
    conn.onicecandidate = e => {
      if (e.candidate && peer) send({ type: 'ice', to: peer, data: e.candidate });
    };
    conn.onconnectionstatechange = () => {
      if (pc !== conn) return;
      if (conn.connectionState === 'connected') {
        handlers.onState && handlers.onState('connected', peer);
      } else if (conn.connectionState === 'failed') {
        send({ type: 'hangup', to: peer });
        endCall('Connection failed. A TURN server may be needed for this network.');
      }
    };
  }

  function describe(e) {
    if (e && e.name === 'NotAllowedError') return 'Microphone permission was denied.';
    if (e && e.name === 'NotFoundError') return 'No microphone was found.';
    return (e && e.message) || 'Could not start the call.';
  }

  async function call(to) {
    if (busy()) return;
    peer = to;
    pendingIce = [];
    remoteSet = false;
    try {
      await createPeer();
      const offer = await pc.createOffer();
      await pc.setLocalDescription(offer);
      send({ type: 'offer', to, data: offer });
      handlers.onState && handlers.onState('calling', to);
    } catch (e) {
      endCall(describe(e));
    }
  }

  async function accept() {
    if (!pendingOffer) return;
    const offerMsg = pendingOffer;
    pendingOffer = null;
    peer = offerMsg.from;
    remoteSet = false;
    try {
      await createPeer();
      await pc.setRemoteDescription(offerMsg.data);
      remoteSet = true;
      await flushIce();
      const answer = await pc.createAnswer();
      await pc.setLocalDescription(answer);
      send({ type: 'answer', to: peer, data: answer });
      handlers.onState && handlers.onState('connecting', peer);
    } catch (e) {
      send({ type: 'hangup', to: peer });
      endCall(describe(e));
    }
  }

  function decline() {
    if (!pendingOffer) return;
    send({ type: 'hangup', to: pendingOffer.from });
    endCall(null);
  }

  function hangup() {
    if (pendingOffer) {
      decline();
      return;
    }
    if (peer) send({ type: 'hangup', to: peer });
    endCall(peer ? 'Call ended' : null);
  }

  function endCall(note) {
    const hadCall = !!pc || !!peer || !!pendingOffer;
    if (pc) {
      pc.ontrack = null;
      pc.onicecandidate = null;
      pc.onconnectionstatechange = null;
      pc.close();
    }
    if (localStream) localStream.getTracks().forEach(t => t.stop());
    audio().srcObject = null;
    pc = null;
    peer = null;
    localStream = null;
    pendingOffer = null;
    pendingIce = [];
    remoteSet = false;
    handlers.onState && handlers.onState('idle', null, hadCall ? note : null);
  }

  return { connect, disconnect, call, accept, decline, hangup, busy };
})();
