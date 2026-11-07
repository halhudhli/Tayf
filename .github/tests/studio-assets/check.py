"""Check that the shipped artwork is exactly the pair approved by the owner."""
import hashlib
import json
from pathlib import Path
import struct

root = Path(__file__).resolve().parents[3]
assets = json.loads((Path(__file__).parent / "approved.json").read_text())
for path, digest in assets.items():
    data = (root / path).read_bytes()
    assert data[:8] == b"\x89PNG\r\n\x1a\n", f"Not PNG: {path}"
    width, height = struct.unpack(">II", data[16:24])
    assert width == 941 and 1671 <= height <= 1672, f"Artwork dimensions changed: {path}"
    assert hashlib.sha256(data).hexdigest() == digest, f"Approved artwork changed: {path}"
print("Both approved Tayf artworks are present and byte-for-byte unchanged.")
