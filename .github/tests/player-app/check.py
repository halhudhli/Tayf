"""Distribution and compatibility boundaries for the independent player; executed on GitHub."""
from pathlib import Path
import json,re,xml.etree.ElementTree as ET
root=Path(__file__).resolve().parents[3]
manifest=ET.parse(root/'playerApp/src/main/AndroidManifest.xml').getroot()
a='{http://schemas.android.com/apk/res/android}'
app=manifest.find('application');activity=app.find('activity')
assert activity.get(a+'name')=='com.nuvio.app.standalone.TayfPlayerActivity'
assert activity.get(a+'exported')=='true' and activity.get(a+'supportsPictureInPicture')=='true'
mimes={d.get(a+'mimeType') for d in activity.findall('./intent-filter/data')}
assert {'video/*','application/x-mpegURL','application/dash+xml'}<=mimes
schemes={d.get(a+'scheme') for d in activity.findall('./intent-filter/data')}
assert {'http','https','content'}<=schemes and 'file' not in schemes
build=(root/'playerApp/build.gradle.kts').read_text()
assert 'applicationId = "com.tayf.player"' in build and 'implementation(project(":composeApp"))' in build
main=(root/'androidApp/build.gradle.kts').read_text()
assert 'applicationId = "com.luxo.newapp"' in main and 'variant.applicationId.set("com.luxo.newapp.debug")' in main
assert 'TAYF_SIGNING_STORE_FILE' in build and 'TAYF_SIGNING_KEY_PASSWORD' in build
report=json.loads((root/'docs/mawj-round2-import.json').read_text())
source=(root/'composeApp/src/commonMain/kotlin/com/nuvio/app/features/luxo/LuxoFeatures.kt').read_text()
flags={k:v=='true' for k,v in re.findall(r'val (\w+): Boolean = (true|false)',source)}
assert all(flags.get(k)==v for k,v in report['preservedFeatureDefaults'].items()), 'Existing feature defaults changed'
assert len(report['files'])==report['sourceFileCount']==99
assert set(report['newFeatures'])<=set(flags)
assert (root/'playerApp/src/main/assets/LICENSE').read_bytes()==(root/'LICENSE').read_bytes(), 'Standalone license missing or altered'
print('Standalone package/intents/signing boundaries and existing feature defaults verified.')
