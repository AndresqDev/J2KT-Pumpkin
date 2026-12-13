#!/usr/bin/env bash
# Install the J2KT player probe into a Pumpkin source checkout.
#
# Usage: ./install.sh /path/to/Pumpkin
#
# The probe uses Pumpkin's own protocol crate, so it must live inside the
# matching Pumpkin workspace. Tested against 0.3.0+26.4-26.70.
set -euo pipefail

pumpkin_dir="${1:?usage: install.sh /path/to/Pumpkin}"
here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
dest="$pumpkin_dir/tools/j2kt-external-bot"

if [[ ! -f "$pumpkin_dir/Cargo.toml" || ! -d "$pumpkin_dir/crates/pumpkin-protocol" ]]; then
    echo "error: $pumpkin_dir is not a Pumpkin source checkout" >&2
    exit 1
fi

mkdir -p "$dest/src"
cp "$here/Cargo.toml" "$dest/Cargo.toml"
cp "$here/src/main.rs" "$dest/src/main.rs"

python3 - "$pumpkin_dir/Cargo.toml" <<'PY'
import sys
from pathlib import Path

manifest = Path(sys.argv[1])
text = manifest.read_text()
member = '    "tools/j2kt-external-bot",\n'
if member not in text:
    anchor = '    "tools/pumpkin-headless-client-bot",\n'
    if anchor not in text:
        raise SystemExit("error: cannot find the tools member list anchor")
    text = text.replace(anchor, anchor + member, 1)
    manifest.write_text(text)
    print("added tools/j2kt-external-bot to the workspace")
else:
    print("tools/j2kt-external-bot is already a workspace member")
PY

echo "installed at $dest"
echo "build with: cargo build -p j2kt-external-bot"
