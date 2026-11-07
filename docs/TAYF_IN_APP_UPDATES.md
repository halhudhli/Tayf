# التحديث من داخل طيف · Taif

مصدر الفحص والتنزيل هو Releases في المستودع الخاص `halhudhli/Tayf`.
لا تستخدم النسخة Actions Artifacts أو مسودات Releases كمصدر للتحديث.

## إعداد المالك

1. GitHub → Settings → Developer settings → Personal access tokens → Fine-grained tokens → Generate new token.
2. Resource owner: halhudhli، ثم Only select repositories واختر Tayf فقط.
3. Repository permissions → Contents: Read-only، مع Metadata: Read-only الافتراضية. اختر تاريخ انتهاء مناسبًا.
4. أنشئ الرمز دون مشاركته في المحادثات.
5. مستودع Tayf → Settings → Secrets and variables → Actions → New repository secret.
6. Name: `TAYF_UPDATE_TOKEN`، ثم ألصق قيمة الرمز في Secret واضغط Add secret.
7. احتفظ بـ`TAYF_SIGNING_BUNDLE` الحالية دون إعادة توليدها أو تغيير الهوية.
8. بعد نجاح Build Taif APK and Release على main، نزّل APK المناسب من Releases وثبّت النسخة الأولى يدويًا.
9. ادفع تغييرًا آخر إلى main، ثم افتح الإعدادات ← التحقق من التحديثات. سيعرض التطبيق الإصدار الأحدث وملاحظاته ويحمّله؛ يطلب مثبت أندرويد تأكيد التثبيت.

الاسم الموجود عند المالك هو `TAYF_UPDATE_TOKEN`. تربطه إجراءات GitHub بمتغير البناء الداخلي `TAIF_UPDATE_TOKEN` دون إعادة تسمية السر أو نقل قيمته إلى Git.

## دورة البناء

ينشئ build-apk.yml مسودة v1.0.<run_number> ثم يبني ملفي arm64-v8a وarmeabi-v7a-TV على GitHub.
يتحقق كل بناء من وجود الرمز المتوقع في ملف الإعداد المولد داخل build وفي APK دون عرض قيمته، ثم يتحقق من شهادة التوقيع الدائمة ويرفع APK مباشرة إلى المسودة.
لا يُنشر الإصدار ويصبح latest حتى ينجح البناءان ورفع الملفين.
أسماء الملفات: Taif-1.0.<run_number>-arm64-v8a.apk وTaif-1.0.<run_number>-armeabi-v7a-TV.apk.
لا يتوقف التسليم على حصة Actions Artifacts.

versionName يساوي 1.0.<run_number>. يبقى versionCode عداد الثواني منذ 2020، مشتركًا بين المعماريتين،
لأن نسخ المالك المثبتة تجاوزت 216138511 ولا يمكن خفضه إلى 1000 + run_number دون كسر التحديث فوقها.
تمرير taif.versionName وtaif.versionCode يضبط الموديولين ونسخة الواجهة وبيانات APK معًا.

## العميل

قناة stable تستدعي /repos/halhudhli/Tayf/releases/latest، وbeta تستدعي قائمة Releases.
تُقارن الأرقام دلاليًا، ويُختار ملف المعمارية ثم الملف العام أو أول APK بالتسمية المتفق عليها.
التحميل يستخدم assets[].url مع Accept: application/octet-stream؛ لا يعتمد browser_download_url.
الاعتماد يرسل إلى API للمستودع المحدد فقط؛ يحذفه OkHttp عند الانتقال إلى مضيف أو منفذ آخر.
العميل بلا interceptors تعيد إضافة الاعتماد أو تسجل الترويسات، وبلا تخزين HTTP على القرص.
الفحص التلقائي محدود بفاصل ست ساعات محفوظ بين تشغيلات التطبيق؛ الفحص اليدوي يتجاوز المهلة.
توجد رسائل لحالة الرمز غير الصالح/المنتهي و404 وحد الطلبات، ولا يؤدي الرمز الفارغ إلى تعطل.

يحفظ APK في cacheDir/updates، ويُتحقق من معرّف الحزمة وشهادة التوقيع وزيادة versionCode قبل التثبيت.
REQUEST_INSTALL_PACKAGES وFileProvider ومسار updates موجودة؛ مسارات المشاركة والترجمة الأخرى محفوظة.

## حدود الأمان والتحقق

تُولد TayfUpdateConfig.kt داخل composeApp/build/generated/runtime-config/kotlin فقط، ولا تدخل Git.
لا تدخل قيمة الرمز في رسائل commits أو logs. الاسم الداخلي TayfUpdateConfig والحزم والمعرّفات لم تتغير.
لكن الرمز يكون داخل APK ويمكن استخراجه؛ من يحصل على النسخة قد يستطيع قراءة هذا المستودع الخاص.
استخدم رمز قراءة لهذا المستودع وحده ولنسختك الشخصية، ولا تنشر APK إلى مستودع عام.
أُوقف workflow التوزيع العام القديم لمنع نشر هذا العميل عبر مسار عام عرضًا.

يفحص CI صلاحية قراءة آخر Release وتنزيل أول1024 بايت من APK عبر API باستخدام السر الموجود، دون عرض قيمته أو رابط التحويل الموقّع. تُحذف Authorization عند تغير الأصل ويُرفض التحويل غير المشفر. عند غياب السر أو فشل المصادقة يتوقف الإجراء قبل إنشاء إصدار جديد.
الاختبارات المستقلة تغطي اختيار الملف، النسخ، الثقة في العناوين، الفاصل الزمني، وإسقاط Authorization عند التحويل.
نجاح البناء واختبارات الشبكة لا يعوض تجربة التنزيل والتثبيت على جهاز المالك؛ لا ندّعي إتمامها دون نتيجته.
