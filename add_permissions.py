import re, sys
p = "android/app/src/main/AndroidManifest.xml"
s = open(p, encoding="utf-8").read()
need = ["ACCESS_COARSE_LOCATION","ACCESS_FINE_LOCATION","POST_NOTIFICATIONS","WAKE_LOCK","FOREGROUND_SERVICE","FOREGROUND_SERVICE_LOCATION","VIBRATE"]
add = ""
for n in need:
    if ("android.permission." + n) not in s:
        add += '    <uses-permission android:name="android.permission.%s" />\n' % n
if add:
    if "</manifest>" not in s:
        sys.exit("AndroidManifest.xml has no </manifest>")
    s = s.replace("</manifest>", add + "</manifest>", 1)
    open(p, "w", encoding="utf-8").write(s)
print("permissions added:", [n for n in need if ("android.permission." + n) in s])
