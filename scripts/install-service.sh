#!/bin/bash
# 앱을 빌드해 ~/home-inventory 에 설치하고, 로그인할 때 자동 시작되도록 launchd 에 등록한다.
# 다시 실행하면 새 버전으로 교체한다. PORT, BACKUP_DIR 로 값을 바꿀 수 있다.
set -euo pipefail

LABEL="com.mason.home-inventory"
PROJECT="$(cd "$(dirname "$0")/.." && pwd)"
APP_DIR="$HOME/home-inventory"
PORT="${PORT:-8080}"
BACKUP_DIR="${BACKUP_DIR:-$APP_DIR/backups}"
PLIST="$HOME/Library/LaunchAgents/$LABEL.plist"
JAVA_HOME="$(brew --prefix openjdk@21)/libexec/openjdk.jdk/Contents/Home"
export JAVA_HOME

(cd "$PROJECT" && ./gradlew bootJar --console=plain -q)

mkdir -p "$APP_DIR/logs" "$BACKUP_DIR" "$HOME/Library/LaunchAgents"
launchctl bootout "gui/$(id -u)/$LABEL" 2>/dev/null || true
cp "$PROJECT"/home-inventory-management/build/libs/home-inventory-management-*-SNAPSHOT.jar "$APP_DIR/app.jar"

cat > "$PLIST" <<EOF
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>Label</key><string>$LABEL</string>
    <key>ProgramArguments</key>
    <array>
        <string>$JAVA_HOME/bin/java</string>
        <string>-jar</string>
        <string>$APP_DIR/app.jar</string>
        <string>--server.port=$PORT</string>
        <string>--home.backup.dir=$BACKUP_DIR</string>
        <string>--spring.h2.console.enabled=false</string>
        <string>--spring.jpa.show-sql=false</string>
        <string>--logging.level.org.hibernate.SQL=WARN</string>
        <string>--logging.level.org.hibernate.type.descriptor.sql.BasicBinder=WARN</string>
        <string>--spring.output.ansi.enabled=never</string>
    </array>
    <key>WorkingDirectory</key><string>$APP_DIR</string>
    <key>RunAtLoad</key><true/>
    <key>KeepAlive</key><true/>
    <key>StandardOutPath</key><string>$APP_DIR/logs/app.log</string>
    <key>StandardErrorPath</key><string>$APP_DIR/logs/app.log</string>
</dict>
</plist>
EOF

launchctl bootstrap "gui/$(id -u)" "$PLIST"
echo "설치 완료: http://localhost:$PORT  (같은 와이파이의 폰: http://$(scutil --get LocalHostName).local:$PORT)"
