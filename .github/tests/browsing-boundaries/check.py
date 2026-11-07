"""Verify the owner's explicit player exclusion against the pre-redesign baseline."""
import hashlib
import json
from pathlib import Path
import subprocess

root = Path(__file__).resolve().parents[3]
baseline = json.loads((Path(__file__).parent / "player-baseline.json").read_text())
tracked = subprocess.check_output(["git", "ls-files"], cwd=root, text=True).splitlines()
player_files = {p for p in tracked if "/features/player/" in p or p.endswith("/PlayerDestination.kt")}
assert player_files == set(baseline), "Player files were added or removed during the browsing redesign"
changed = [p for p, digest in baseline.items() if hashlib.sha256((root / p).read_bytes()).hexdigest() != digest]
assert not changed, "Player content changed: " + ", ".join(changed)
print(f"All {len(baseline)} player files match the pre-redesign baseline.")
