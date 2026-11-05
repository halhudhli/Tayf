# تقرير نقل Luxo إلى New-app

## المصدر والنطاق

- المصدر: `halhudhli/Luxo`، فرع `main` عند الالتزام `f2b12c2ea6586ff54a938a1dc5e67c7d4966559d`.
- الوجهة: `halhudhli/New-app`، فرع العمل `migration/luxo-independent`، للمراجعة قبل الدمج إلى `main`.
- تاريخ Git مستقل: التزام تأسيسي فارغ، ثم التزام النقل؛ لا يحتوي تاريخ Luxo.
- اقتصر الوصول إلى المستودع الأصلي على القراءة. لم تُدفع إليه أي تغييرات.

## الملفات المنقولة والمقارنة

نُقل 2042 من أصل 2043 ملفًا متتبعًا في المصدر، مع المسارات وصلاحيات التنفيذ الأصلية، بما فيها الملفات المخفية. تشمل النسخة `androidApp` و`composeApp` و`iosApp` و`gradle` و`third_party` و`.github` وملفات الجذر، وموارد الصور والخطوط والترجمة، والمكتبات الثنائية المضمنة ومشغلات الفيديو والإضافات وتكامل Nuvio وSupabase وGemini والتوثيق. احتُفظ بملفات LICENSE وإشعارات الأطراف الثالثة دون تعديل.

- 2036 ملفًا مطابقًا بايتًا ببايت وببصمة Git blob.
- 6 ملفات معدلة كما هو موضح أدناه.
- ملف مستثنى واحد: `androidApp/luxo-debug.keystore` لأنه يحتوي مفتاح توقيع خاصًا.
- أُضيف هذا التقرير وسجل محاولة البناء `build-attempt.log` وملف `migration-file-manifest.json` لتوثيق المقارنة لكل مسار وبصمته وحالته. يشمل سجل المقارنة ملفات المصدر فقط.
- لم توجد ملفات في الوجهة قبل النقل، ولم يُحذف أي ملف سابق فيها.

## التعديلات المصرح بها

1. `androidApp/build.gradle.kts`: معرّف Android العادي أصبح `com.luxo.newapp`، ومعرّف debug أصبح `com.luxo.newapp.debug`، للسماح بتثبيت النسخة بجانب التطبيق القديم. بقيت أسماء حزم الكود وnamespace واسم التطبيق والشعارات والواجهات كما هي. معرّف iOS لم يتغير.
2. `composeApp/src/commonMain/kotlin/com/nuvio/app/features/updater/AppUpdaterRepository.kt`: أصبح مستودع التحديثات `halhudhli/New-app` بدل Luxo، بموافقة المالك. عنوان GitHub API الأساسي لم يتغير.
3. `composeApp/src/commonMain/kotlin/com/nuvio/app/features/player/LuxoSubtitleProviders.kt`: استُبدل مفتاح SubDL المضمن بقراءة `SubdlConfig.API_KEY` المولّد وقت البناء؛ لم تتغير عناوين خدمة الترجمة أو منطقها.
4. `composeApp/build.gradle.kts`: توليد `SubdlConfig` من `SUBDL_API_KEY` عبر `local.properties` أو متغير البيئة، وفق آلية إعدادات المشروع الحالية. يلزم توفير المفتاح لاستعادة نتائج مزوّد SubDL.
5. `.github/workflows/build-apk.yml`: تمرير `SUBDL_API_KEY` من GitHub Secrets إلى البناء. لم تتغير مشغلات أو خطوات النشر.
6. `.gitignore`: تجاهل ملفات مفاتيح التوقيع لمنع إدراجها مستقبلًا.

## الأسرار والإعدادات المطلوبة

لم تُنسخ أي قيم من GitHub Secrets، ولا يتيح GitHub قراءة قيمها بعد حفظها. لا يحتوي سجل Git الجديد على المفتاح المستثنى أو مفتاح SubDL الموجود في المصدر. مفتاح Supabase من نوع `sb_publishable_` مخصص للعميل وليس مفتاح service-role، لذلك بقي مع عناوين Nuvio العامة الأصلية. بقيت إعدادات الإضافات وتسجيل الدخول وعناوين الخدمات الأخرى دون تغيير.

أضف فقط الخدمات التي تحتاجها من Settings → Secrets and variables → Actions في New-app:

| الاسم | الاستخدام |
| --- | --- |
| `SUBDL_API_KEY` | ضروري لاستعادة مزوّد ترجمة SubDL المضمن بأمان. |
| `LUXO_UPDATE_TOKEN` | رمز قراءة Contents للمستودع الخاص New-app حتى يستطيع التطبيق قراءة التحديثات وتنزيلها. يجب أن يشمل New-app؛ رمز خاص بـLuxo وحده لا يكفي. |
| `LUXO_GEMINI_KEY` | تكامل Gemini. |
| `TMDB_API_KEY` | بيانات TMDB. |
| `MDBLIST_API_KEY`, `MDBLIST_CLIENT_ID` | تكامل MDBList. |
| `TRAKT_CLIENT_ID`, `TRAKT_CLIENT_SECRET` | تكامل Trakt. |
| `SIMKL_CLIENT_ID` | تكامل Simkl. |
| `OMDB_API_KEY` | تكامل OMDb. |
| `PREMIUMIZE_CLIENT_ID` | تكامل Premiumize. |
| `INTRODB_API_URL` | عنوان خدمة IntroDB الاختياري. |
| `CONTRIBUTIONS_URL` | عنوان المساهمات الاختياري. |
| `NUVIO_LOCAL_PROPERTIES_BASE64` | محتوى local.properties مشفّر Base64 لإجراءات PR وiOS والنشر القائمة؛ Base64 ليس تشفيرًا أمنيًا. يمكن وضع SUBDL_API_KEY وبقية إعدادات الخدمات فيه. |
| `NUVIO_RELEASE_KEYSTORE_BASE64` | مفتاح توقيع إصدار جديد، عند إعداد نشر رسمي لاحقًا؛ لم يُطلب نشر الآن. |

للبناء المحلي توضع القيم في `local.properties` المتجاهل من Git. يحتفظ المشروع أيضًا بدعم `NUVIO_SUPABASE_URL` و`NUVIO_SUPABASE_ANON_KEY` و`NUVIO_SUPABASE_FALLBACK_URL` و`SENTRY_DSN` و`SENTRY_AUTH_TOKEN` و`SENTRY_ORG` و`SENTRY_PROJECT` وغيرها من خياراته الأصلية. لا تستبدل مفتاح Supabase العام بمفتاح service-role.

توقيع release يقرأ من local.properties: `NUVIO_RELEASE_STORE_FILE` و`NUVIO_RELEASE_STORE_PASSWORD` و`NUVIO_RELEASE_KEY_ALIAS` و`NUVIO_RELEASE_KEY_PASSWORD`. لم يُنشأ مفتاح رسمي ولم يُنشر APK. عند غياب ملف توقيع debug يستخدم Android مفتاح debug المحلي الافتراضي؛ قد تختلف مفاتيح أجهزة البناء المؤقتة، لذا يلزم إدارة توقيع ثابت قبل الاعتماد على تحديثات debug المتتابعة.

## التبعيات والنواقص الموجودة في المصدر

- احتُفظ بكتالوج التبعيات وملفات Gradle وGradle Wrapper دون تغيير الإصدارات: Gradle 9.4.1، AGP 9.2.0، Kotlin 2.4.10، compileSdk 37 وtargetSdk 36. اكتمال تنزيل التبعيات غير مؤكد حتى نجاح البناء.
- لا توجد Git LFS pointers أو `.gitattributes` في الشجرة المنقولة؛ الملفات الثنائية موجودة كملفات Git عادية.
- `.gitmodules` يذكر `MPVKit` وعنوان `https://github.com/NuvioMedia/MPVKit.git` والفرع `Nuvio`، لكن المصدر لا يحتوي gitlink أو مسار MPVKit. بقي الوضع كما هو وفق موافقة المالك. تحقق الوصول إلى الفرع بنجاح، لكن لا يوجد التزام مثبت يمكن التحقق من مطابقته للمصدر.
- إجراءات المصدر تشير إلى سكربتات غير موجودة في شجرته: `scripts/build-ios-ipa.sh` و`scripts/generate-release-notes.sh` و`scripts/prepare-ios-dependencies.sh` و`scripts/release-metadata.sh` و`scripts/update-store-source.py`. لم تُختلق بدائل لها؛ قد تمنع بعض إجراءات iOS والنشر من العمل.
- بعض إجراءات PR الأصلية تستهدف الفرع `enhanced`؛ احتُفظ بذلك دون تغيير إعدادات النشر، ولذلك لا يُفترض أنها ستُختبر تلقائيًا على PR إلى main.
- إجراء `build-apk.yml` الأصلي ينشر إصدارًا عند الدفع إلى main. لم يُدفع إليه كود التطبيق ولم يُدمج PR أو يُشغّل النشر يدويًا. راجع هذا السلوك قبل أي دمج لاحق.
- روابط العودة لتسجيل الدخول مثل `nuvio://` و`stremio://` بقيت كما هي. مع تثبيت التطبيقين قد يظهر اختيار التطبيق عند فتح الروابط. نجاح الدخول الفعلي والتحقق من الروابط المرتبطة بالنطاق يتطلب اختبار جهاز وخدمات الحساب.

## التحقق

- المقارنة الكاملة للبصمات والمسارات وصلاحيات التنفيذ موثقة في ملف manifest.
- نجح تحليل 149 ملف XML و15 ملف YAML وكتالوج TOML.
- شُغّل Gitleaks 8.30.0 مع إخفاء القيم؛ بعد إزالة مفتاح SubDL واستثناء التوقيع لم تبق نتائج أسرار حساسة. استُثنيت نتيجتان راجعهما الفحص: مفتاح Supabase العام ومفتاح إعداد محلي اسمه `mawj_splash_applied_v1`، وهو ليس بيانات اعتماد.
- نتيجة محاولة بناء Android والاختبارات: تعذر البناء والاختبارات: Android SDK غير مثبت أو غير محدد (SDK location not found). لم يُنتج APK ولم تنفذ الاختبارات.
- أمر المحاولة: `:androidApp:assembleFullDebug :composeApp:allTests -Pnuvio.android.distribution=full -Pnuvio.ios.distribution=appstore -Pluxo.abi=arm64-v8a`، مع Java 21 وGradle 9.4.1، ومجلدات cache قابلة للكتابة وإعداد وكيل الشبكة. احتُفظ بالسجل في `build-attempt.log` دون بيانات اعتماد.

لا تثبت المقارنة وحدها نجاح التشغيل أو تسجيل الدخول على جهاز. تبقى اختبارات الجهاز والبناء الكامل مطلوبة قبل اعتبار النسخة مطابقة وظيفيًا وجاهزة لإصدار رسمي.
