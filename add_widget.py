"""Copy the home-screen widget into the generated Android project (safe to run twice)."""
import os, shutil
HERE = os.path.dirname(os.path.abspath(__file__))
APP = os.path.join(HERE, 'android', 'app', 'src', 'main')
JAVA = os.path.join(APP, 'java', 'com', 'firstmiles', 'app')
os.makedirs(JAVA, exist_ok=True)
for f in os.listdir(os.path.join(HERE, 'widget', 'java')):
    shutil.copy(os.path.join(HERE, 'widget', 'java', f), os.path.join(JAVA, f))
for sub in sorted(os.listdir(os.path.join(HERE, 'widget', 'res'))):
    src = os.path.join(HERE, 'widget', 'res', sub)
    dst = os.path.join(APP, 'res', sub)
    os.makedirs(dst, exist_ok=True)
    for f in os.listdir(src):
        shutil.copy(os.path.join(src, f), os.path.join(dst, f))
man = os.path.join(APP, 'AndroidManifest.xml')
s = open(man, encoding='utf-8').read()
if 'FMWidgetProvider' not in s:
    rec = ('        <receiver android:name=".FMWidgetProvider" android:exported="false">\n'
           '            <intent-filter>\n'
           '                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />\n'
           '            </intent-filter>\n'
           '            <meta-data android:name="android.appwidget.provider" android:resource="@xml/fm_widget_info" />\n'
           '        </receiver>\n')
    i = s.rindex('</application>')
    s = s[:i] + rec + '    ' + s[i:]
    open(man, 'w', encoding='utf-8').write(s)
print('widget added')
