#!/usr/bin/env python3
"""Verify that a Kiosk Satellite checkout vendors this exact SDK."""
from pathlib import Path
import sys

root = Path(__file__).resolve().parents[1]
if len(sys.argv) != 2:
    raise SystemExit('Usage: python3 tools/check-sdk.py /path/to/kiosk-satellite')
app = Path(sys.argv[1]) / 'app/android/app/src/main/java/me/jxl/kiosk/plugins'
vendored = root / 'sdk/src/me/jxl/kiosk/plugins'
names = {path.name for path in vendored.glob('*.java')}
upstream = {path.name for path in app.glob('*.java')}
if names != upstream:
    raise SystemExit(f'SDK file sets differ. Only here: {sorted(names - upstream)}; only upstream: {sorted(upstream - names)}')
for name in sorted(names):
    if (vendored / name).read_bytes() != (app / name).read_bytes():
        raise SystemExit(f'SDK mismatch: {name}')
if (root / 'LICENSE').read_bytes() != (app / 'LICENSE').read_bytes():
    raise SystemExit('SDK license mismatch')
print('SDK interfaces and license match the application.')
