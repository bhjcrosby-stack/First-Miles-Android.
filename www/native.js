/* Android app only: runs GPS in a background service so the workout keeps going
   with the screen off. Does nothing in a normal browser. */
(function () {
  var C = window.Capacitor;
  if (!C || !C.isNativePlatform || !C.isNativePlatform() || !C.registerPlugin) return;
  var BG = C.registerPlugin('BackgroundGeolocation'), id = null, want = false;
  var TTS = C.registerPlugin('TextToSpeech'), HP = C.registerPlugin('Haptics');
  window.FMNative = {
    say: function (t, cb) {
      try {
        var p = TTS.speak({ text: t, lang: navigator.language || 'en-GB', rate: 1.0, volume: 1.0 });
        if (p && p.then) p.then(function () { if (cb) cb(true); }, function () { if (cb) cb(false); });
        else if (cb) cb(false);
      } catch (e) { if (cb) cb(false); }
    },
    vibrate: function (pat) {
      try {
        var i = 0;
        (function step() {
          if (i >= pat.length) return;
          var d = pat[i], on = (i % 2 === 0); i++;
          if (on) { var p = HP.vibrate({ duration: d }); if (p && p.catch) p.catch(function () {}); }
          setTimeout(step, d);
        })();
      } catch (e) {}
    },
    start: function (onPos, onErr) {
      want = true;
      BG.addWatcher({
        backgroundTitle: 'First Miles',
        backgroundMessage: 'Workout running',
        requestPermissions: true,
        stale: false,
        distanceFilter: 3
      }, function (loc, err) {
        if (err) {
          if (err.code === 'NOT_AUTHORIZED') {
            onErr('Location is off for First Miles. Allow it in Settings so the workout can keep running with the screen off.', true);
            try { BG.openSettings(); } catch (e) {}
          } else onErr('Looking for a GPS signal\u2026', false);
          return;
        }
        if (loc) onPos(loc);
      }).then(function (wid) {
        if (want) id = wid; else BG.removeWatcher({ id: wid });
      }).catch(function () { onErr('Could not start background location.', true); });
    },
    stop: function () {
      want = false;
      if (id !== null) { var w = id; id = null; BG.removeWatcher({ id: w }).catch(function () {}); }
    }
  };
})();
