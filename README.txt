FIRST MILES - let GitHub build your Android app
===============================================
GitHub builds the app on its own computers. You only use the GitHub website and your phone.
This version has GPS and the timer that keep working with the screen off.

PART 1 - make a new repository (do not reuse your old one)
1. github.com > the + at the top right > New repository.
2. Name it first-miles-android. Keep it Public. Tap Create repository.

PART 2 - upload the files
1. Unzip this zip on your computer. Open the unzipped folder.
   You should see: .github, www, add_permissions.py, capacitor.config.json, package.json, README.txt
   (If you can't see .github, turn on hidden items: File Explorer > View > Show > Hidden items.)
2. On the new repository page tap "uploading an existing file".
3. Select EVERYTHING inside the folder (Ctrl+A) and drag it onto the page. Drag the contents, not
   the outer folder. Wait until every file has finished uploading. You should see
   .github/workflows/build-apk.yml and www/index.html in the list.
4. Tap Commit changes.

PART 3 - build the app
1. Tap the Actions tab. If GitHub asks, tap "I understand my workflows, go ahead and enable them".
2. On the left tap "Build Android app", then the "Run workflow" button, then the green Run workflow.
3. Wait about 5 to 10 minutes. A green tick means it worked. A red cross means it failed:
   tap the failed run, tap the red step, copy the last 20 lines and send them to me.

PART 4 - install on your phone
1. On your phone open the repository in Chrome, tap Releases (on the right of the Code tab,
   or add /releases to the address), and tap app-debug.apk under "First Miles build 1".
2. Open the downloaded file. Android will ask to allow installs from your browser: allow it, then Install.
   If Play Protect warns about an unknown app, choose Install anyway. It is your own app.

PART 5 - set up the phone before your first run
1. Open First Miles. Allow Notifications and Location when asked. Choose "Allow all the time"
   if offered, otherwise "While using the app".
2. Settings > Apps > First Miles > Battery > Unrestricted.
3. On the Timer tab turn Track with GPS On. Keep Screen-off cues On.
4. Try a 2 minute test workout with the screen locked before relying on it.

YOUR DATA
This app keeps its own saved data. In your old copy: Gear > Backup > Copy JSON, paste it into
Notes. In this app: Gear > Restore from JSON.

NOTES
- The Releases page is public on a public repository. The APK only contains the app, never your workouts.
- Updating later: replace www/index.html in the repository, then run the workflow again.
- I could not run this build from my side, so the first run might need a fix. Send me the error text.
