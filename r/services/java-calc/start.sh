#!/bin/sh
set -eu

export DISPLAY=:1

Xvfb :1 -screen 0 1280x800x24 &
XVFB_PID=$!

for _ in $(seq 1 50); do
  if [ -S /tmp/.X11-unix/X1 ]; then
    break
  fi
  sleep 0.2
done

openbox &
OPENBOX_PID=$!

java -jar /opt/app/calc.jar &
APP_PID=$!

x11vnc -display :1 -forever -shared -nopw -listen 0.0.0.0 -rfbport 5900 &
X11VNC_PID=$!

websockify --web=/usr/share/novnc/ 6080 localhost:5900 &
WEBSOCKIFY_PID=$!

cleanup() {
  kill "$WEBSOCKIFY_PID" "$X11VNC_PID" "$APP_PID" "$OPENBOX_PID" "$XVFB_PID" 2>/dev/null || true
}

trap cleanup INT TERM

wait "$APP_PID"
