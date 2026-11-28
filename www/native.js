/* Android app only: runs GPS in a background service so the workout keeps going
   with the screen off. Does nothing in a normal browser. */
(function () {
  var C = window.Capacitor;
  if (!C || !C.isNativePlatform || !C.isNativePlatform() || !C.registerPlugin) return;
  var BG = C.registerPlugin('BackgroundGeolocation'), id = null, want = false;
  window.FMNative = {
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
