/* Android app only: background GPS, phone voice and vibration.
   Does nothing in a normal browser. */
(function () {
  var C = window.Capacitor;
  var plat = '';
  try { plat = C && C.getPlatform ? C.getPlatform() : ''; } catch (e) {}
  window.FMDebug = C
    ? 'Capacitor found, ' + (plat || 'platform unknown') + ', registerPlugin ' + (C.registerPlugin ? 'yes' : 'no') +
      ', plugins: ' + (C.Plugins ? Object.keys(C.Plugins).join('/') : 'none')
    : 'Capacitor not found';
  var native = false;
  try { native = !!(C && ((C.isNativePlatform && C.isNativePlatform()) || (plat && plat !== 'web'))); } catch (e) {}
  if (!native) return;

  // Plain JavaScript pages reach plugins through Capacitor.Plugins; registerPlugin is used when it exists.
  function plug(n) {
    try { if (C.registerPlugin) { var p = C.registerPlugin(n); if (p) return p; } } catch (e) {}
    try { if (C.Plugins && C.Plugins[n]) return C.Plugins[n]; } catch (e) {}
    return null;
  }
  var BG = plug('BackgroundGeolocation'), TTS = plug('TextToSpeech'), HP = plug('Haptics');
  window.FMDebug += ' · location ' + (BG ? 'ok' : 'missing') + ', voice ' + (TTS ? 'ok' : 'missing') + ', haptics ' + (HP ? 'ok' : 'missing');
  var ids = [], want = false;
  function clearAll() { var a = ids; ids = []; a.forEach(function (w) { try { var p = BG.removeWatcher({ id: w }); if (p && p.catch) p.catch(function () {}); } catch (e) {} }); }

  window.FMNative = {
    say: function (t, cb) {
      try {
        if (!TTS) { if (cb) cb(false); return; }
        var p = TTS.speak({ text: t, lang: navigator.language || 'en-GB', rate: 1.0, volume: 1.0 });
        if (p && p.then) p.then(function () { if (cb) cb(true); }, function () { if (cb) cb(false); });
        else if (cb) cb(false);
      } catch (e) { if (cb) cb(false); }
    },
    vibrate: function (pat) {
      try {
        if (!HP) { if (navigator.vibrate) navigator.vibrate(pat); return; }
        var i = 0;
        (function step() {
          if (i >= pat.length) return;
          var d = pat[i], on = (i % 2 === 0); i++;
          if (on) { var p = HP.vibrate({ duration: d }); if (p && p.catch) p.catch(function () {}); }
          setTimeout(step, d);
        })();
      } catch (e) {}
    },
    hush: function () { try { if (TTS && TTS.stop) { var p = TTS.stop(); if (p && p.catch) p.catch(function () {}); } } catch (e) {} },
    start: function (onPos, onErr, track) {
      if (BG) clearAll();
      want = true;
      if (!BG) { onErr('The background location plugin is missing from this build.', true); return; }
      try {
        BG.addWatcher({
          backgroundTitle: 'First Miles',
          backgroundMessage: 'Workout running',
          requestPermissions: true,
          stale: false,
          distanceFilter: 3
        }, function (loc, err) {
          if (err) {
            if (err.code === 'NOT_AUTHORIZED' && /disabled/i.test(err.message || '')) {
              onErr('Your phone’s Location is switched off. Turn it on from the quick settings, then start again.', false);
            } else if (err.code === 'NOT_AUTHORIZED') {
              if (track) {
                onErr('Location is off for First Miles. Allow it in Settings so the workout can keep running with the screen off.', true);
                try { BG.openSettings(); } catch (e) {}
              } else onErr('Allow location for First Miles in Settings so the timer keeps running with the screen off.', false);
            } else onErr('Looking for a GPS signal…', false);
            return;
          }
          if (loc) onPos(loc);
        }).then(function (wid) {
          if (want) ids.push(wid); else { var p = BG.removeWatcher({ id: wid }); if (p && p.catch) p.catch(function () {}); }
        }).catch(function () { onErr('Could not start background location.', true); });
      } catch (e) { onErr('Could not start background location.', true); }
    },
    stop: function () {
      want = false;
      if (BG) clearAll();
    }
  };
})();
