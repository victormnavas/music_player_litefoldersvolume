#!/usr/bin/env bash
set -euo pipefail

mkdir -p docs/screenshots
adb install src/app/build/outputs/apk/debug/app-debug.apk
adb shell pm grant com.atul.musicplayer android.permission.READ_MEDIA_AUDIO
adb shell mkdir -p "/sdcard/Music/Showcase/Album A/Disc 2" "/sdcard/Music/Showcase/Album B"
adb push "/tmp/showcase-media/Album A/." "/sdcard/Music/Showcase/Album A/"
adb push "/tmp/showcase-media/Album B/." "/sdcard/Music/Showcase/Album B/"
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file:///sdcard/Music/Showcase/Album%20A/Folder%20navigation%20demo.wav" >/dev/null
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file:///sdcard/Music/Showcase/Album%20A/Disc%202/Queue%20playback%20demo.wav" >/dev/null
adb shell am broadcast -a android.intent.action.MEDIA_SCANNER_SCAN_FILE -d "file:///sdcard/Music/Showcase/Album%20B/Volume%20control%20demo.wav" >/dev/null
sleep 8
adb shell am start -n com.atul.musicplayer/com.atul.musicplayer.MainActivity
sleep 10
adb exec-out screencap -p > docs/screenshots/01-library-real.png

size=$(adb shell wm size | sed -n 's/.*: \([0-9]*\)x\([0-9]*\).*/\1 \2/p' | tr -d '\r')
width=$(echo "$size" | awk '{print $1}')
height=$(echo "$size" | awk '{print $2}')
density=$(adb shell wm density | sed -n 's/.*: \([0-9]*\).*/\1/p' | tr -d '\r')
nav_px=$((density * 24 / 160))
tab_px=$((density * 45 / 160))
tab_y=$((height - nav_px - tab_px / 2))
adb shell input tap $((width * 7 / 10)) "$tab_y"
sleep 5
adb exec-out screencap -p > docs/screenshots/02-folders-real.png

# Open the first folder's three-dot menu.
adb shell input tap $((width - 80)) $((density * 82 / 160))
sleep 2
adb exec-out screencap -p > docs/screenshots/03-folder-actions-real.png

adb shell uiautomator dump /sdcard/window.xml >/dev/null
adb pull /sdcard/window.xml /tmp/window.xml >/dev/null
python3 - <<'PY'
import re, subprocess, xml.etree.ElementTree as ET
root=ET.parse('/tmp/window.xml').getroot()
for node in root.iter('node'):
    if node.attrib.get('text','').strip().lower() == 'play folder':
        m=re.search(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]',node.attrib.get('bounds',''))
        if m:
            x1,y1,x2,y2=map(int,m.groups())
            subprocess.run(['adb','shell','input','tap',str((x1+x2)//2),str((y1+y2)//2)],check=True)
            break
else:
    raise SystemExit('Play folder action was not visible in the real app UI')
PY
sleep 5
adb exec-out screencap -p > docs/screenshots/04-playing-folder-real.png

# Open the queue from the mini-player.
adb shell uiautomator dump /sdcard/window.xml >/dev/null
adb pull /sdcard/window.xml /tmp/window.xml >/dev/null
python3 - <<'PY'
import re, subprocess, xml.etree.ElementTree as ET
root=ET.parse('/tmp/window.xml').getroot()
for node in root.iter('node'):
    if node.attrib.get('content-desc','').strip().lower() == 'show queue':
        m=re.search(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]',node.attrib.get('bounds',''))
        if m:
            x1,y1,x2,y2=map(int,m.groups())
            subprocess.run(['adb','shell','input','tap',str((x1+x2)//2),str((y1+y2)//2)],check=True)
            break
else:
    raise SystemExit('Queue button was not visible in the real app UI')
PY
sleep 3
adb exec-out screencap -p > docs/screenshots/05-queue-real.png

# Tap a specific song in the queue and verify that it becomes the current track.
adb shell uiautomator dump /sdcard/window.xml >/dev/null
adb pull /sdcard/window.xml /tmp/window.xml >/dev/null
python3 - <<'PY'
import re, subprocess, xml.etree.ElementTree as ET
root=ET.parse('/tmp/window.xml').getroot()
for node in root.iter('node'):
    if node.attrib.get('text','').strip() == 'Queue playback demo':
        m=re.search(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]',node.attrib.get('bounds',''))
        if m:
            x1,y1,x2,y2=map(int,m.groups())
            subprocess.run(['adb','shell','input','tap',str((x1+x2)//2),str((y1+y2)//2)],check=True)
            break
else:
    raise SystemExit('Queue playback demo was not visible in the queue')
PY
sleep 2
adb exec-out screencap -p > docs/screenshots/06-queue-song-tap-real.png
adb shell input keyevent 4
sleep 1
adb shell uiautomator dump /sdcard/window.xml >/dev/null
adb pull /sdcard/window.xml /tmp/window.xml >/dev/null
python3 - <<'PY'
import xml.etree.ElementTree as ET
root=ET.parse('/tmp/window.xml').getroot()
for node in root.iter('node'):
    if node.attrib.get('resource-id','').endswith(':id/song_title'):
        if 'Queue playback demo' in node.attrib.get('text',''):
            break
        raise SystemExit('Tapping the queue item did not change the currently playing song')
else:
    raise SystemExit('Current-song title was not visible after queue selection')
PY

# Open the player sheet and capture the volume control already present in the app.
adb shell uiautomator dump /sdcard/window.xml >/dev/null
adb pull /sdcard/window.xml /tmp/window.xml >/dev/null
python3 - <<'PY'
import re, subprocess, xml.etree.ElementTree as ET
root=ET.parse('/tmp/window.xml').getroot()
for node in root.iter('node'):
    if node.attrib.get('resource-id','').endswith(':id/player_layout'):
        m=re.search(r'\[(\d+),(\d+)\]\[(\d+),(\d+)\]',node.attrib.get('bounds',''))
        if m:
            x1,y1,x2,y2=map(int,m.groups())
            subprocess.run(['adb','shell','input','tap',str((x1+x2)//2),str((y1+y2)//2)],check=True)
            break
else:
    raise SystemExit('Mini player was not visible after playback')
PY
sleep 2
adb exec-out screencap -p > docs/screenshots/07-volume-control-real.png
