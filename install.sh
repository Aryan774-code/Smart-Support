#!/usr/bin/env bash
# Builds Smart Support and adds it to your app menu. Run it again after changing the code.
set -euo pipefail
cd "$(dirname "$(readlink -f "$0")")"

app="$HOME/.local/share/smart-support"
menu="$HOME/.local/share/applications"

[[ -d frontend/node_modules ]] || (cd frontend && npm ci --no-audit --no-fund)
(cd frontend && NG_CLI_ANALYTICS=false npx ng build)
(cd backend && ./gradlew --quiet --no-daemon bootJar)

mkdir -p "$app" "$menu"
install -m 644 backend/build/libs/smart-support.jar desktop/smart-support.svg "$app/"
install -m 755 desktop/smart-support "$app/"

cat > "$menu/smart-support.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=Smart Support
Comment=Chat with Claude
Exec="$app/smart-support"
Icon=$app/smart-support.svg
Categories=Utility;
StartupWMClass=brave-localhost__-Default
EOF
cat > "$menu/smart-support-key.desktop" <<EOF
[Desktop Entry]
Type=Application
Name=Smart Support: change API key
Exec="$app/smart-support" --change-key
Icon=$app/smart-support.svg
Categories=Utility;
EOF
echo "Installed. Open Smart Support from your app menu."
