"""Prepare immutable, package-specific update assets from already signed APKs."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import shutil
import subprocess
import zipfile
import os

parser = argparse.ArgumentParser()
parser.add_argument("--directory", required=True)
parser.add_argument("--output", required=True)
parser.add_argument("--aapt2", required=True)
parser.add_argument("--channel", choices=["stable", "beta"], required=True)
args = parser.parse_args()
out = Path(args.output)
out.mkdir(parents=True, exist_ok=True)
identities = set()
assets = []
for apk in sorted(Path(args.directory).rglob("*.apk")):
    with zipfile.ZipFile(apk) as archive:
        dex_files = [name for name in archive.namelist() if re.fullmatch(r"classes[0-9]*\.dex", name)]
        dex = b"".join(archive.read(name) for name in dex_files)
        if not dex or b"LuxoUpdateConfig" in dex:
            raise SystemExit("Build a fresh APK with the token-free updater before publication")
        if re.search(rb"(?:gh[pousr]_[A-Za-z0-9]{20,255}|github[_]pat[_][A-Za-z0-9_]{30,255})", dex):
            raise SystemExit("Refusing an APK containing a GitHub credential; no credential values are logged")
        target_repo = os.environ.get("TARGET_REPOSITORY", "")
        if not target_repo or target_repo.encode() not in dex:
            raise SystemExit("APK update source does not match the configured public update repository")
    badging = subprocess.check_output([args.aapt2, "dump", "badging", str(apk)], text=True)
    package_line = next((line for line in badging.splitlines() if line.startswith("package:")), "")
    fields = dict(re.findall(r"(\w+)='([^']*)'", package_line))
    package = fields.get("name")
    code = int(fields.get("versionCode", "0"))
    name = fields.get("versionName", "")
    if package not in {"com.luxo.newapp", "com.luxo.newapp.debug"} or not 0 < code <= 2_100_000_000:
        raise SystemExit("Refusing an APK with an unexpected application id or version code")
    if not re.fullmatch(r"\d+\.\d+\.\d+(?:-[0-9A-Za-z.-]+)?(?:\+[0-9A-Za-z.-]+)?", name):
        raise SystemExit("APK versionName must use semantic versioning")
    base_name = name.split("+", 1)[0]
    if args.channel == "stable" and "-" in base_name:
        raise SystemExit("A prerelease APK cannot be published on the stable channel")
    if args.channel == "beta" and "-" not in base_name:
        base_name += "-beta"
    identities.add((package, code, name, base_name))
    native = next((line for line in badging.splitlines() if line.startswith("native-code:")), "")
    abis = re.findall(r"'([^']+)'", native)
    abi = abis[0] if len(abis) == 1 else "universal"
    if abi not in {"arm64-v8a", "armeabi-v7a", "x86_64", "x86", "universal"}:
        raise SystemExit("Unsupported ABI")
    filename = f"Tayf-{package}-{code}-{abi}.apk"
    target = out / filename
    if target.exists():
        raise SystemExit("Duplicate APK identity")
    shutil.copyfile(apk, target)
    assets.append({"name": filename, "sha256": hashlib.sha256(target.read_bytes()).hexdigest()})
if len(identities) != 1 or not assets:
    raise SystemExit("All update assets must represent one app package and one version")
package, code, name, base_name = identities.pop()
metadata = {"tag": f"v{base_name}+{code}", "applicationId": package, "versionCode": code, "versionName": name, "assets": assets}
(out / "release-metadata.json").write_text(json.dumps(metadata, indent=2) + "\n")
(out / "SHA256SUMS").write_text("".join(f"{asset['sha256']}  {asset['name']}\n" for asset in assets))
print(json.dumps({"tag": metadata["tag"], "applicationId": package, "versionCode": code}))
