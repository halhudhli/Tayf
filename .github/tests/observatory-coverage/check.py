"""Route/settings coverage; run on GitHub alongside the existing player/artwork guards."""
import json
import re
from pathlib import Path

root = Path(__file__).resolve().parents[3]
base = root / 'composeApp/src/commonMain/kotlin/com/nuvio/app'
manifest = json.loads((root / 'docs/tayf-observatory-coverage.json').read_text())
route_source = (base / 'navigation/Routes.kt').read_text()
routes = set(re.findall(r'data\s+(?:class|object)\s+(\w+Route)\b', route_source)) - {'PlayerRoute'}
assert routes == set(manifest['routes']), f'Navigation coverage mismatch: {routes ^ set(manifest["routes"])}'
settings_source = (base / 'features/settings/SettingsModels.kt').read_text().split('internal enum class SettingsPage(', 1)[1]
settings = set(re.findall(r'^    ([A-Z]\w*)\(', settings_source, re.M))
assert settings == set(manifest['settingsPages']), f'Settings coverage mismatch: {settings ^ set(manifest["settingsPages"])}'
for entry in manifest['entryPoints']:
    path = root / entry['path']
    assert path.is_file(), entry['path']
    source = path.read_text()
    for name in entry['composables']:
        assert re.search(r'fun\s+(?:\w+\.)?' + re.escape(name) + r'\s*\(', source), name
print(f'Coverage inventory: {len(routes)} browsing routes, {len(settings)} settings pages; all listed UI entry points exist.')
