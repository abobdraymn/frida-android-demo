# Frida Demo (Android)

تطبيق أندرويد صغير مدمج فيه **Frida Gadget** + سكربت يعترض دالة ويعيد قيمة مختلفة.

- بدون Frida: الشاشة تعرض `score = 1`.
- مع Frida Gadget: الـ`agent.js` يعترض `MainActivity.getScore()` ويعيد `1337`، فتعرض الشاشة `score = 1337`.

المشروع يبني نفسه في **GitHub Actions** (لا تحتاج كمبيوتر). الناتج `app-debug.apk` جاهز للتثبيت.

## البنية

```
app/src/main/
  AndroidManifest.xml
  java/com/example/fridademo/MainActivity.java
  jniLibs/arm64-v8a/libgadget.config.so   # إعداد Gadget (script)
agent/agent.js                             # كود Frida
.github/workflows/build.yml                # بناء APK سحابياً
scripts/fetch-gadget.sh                    # تنزيل Gadget محلياً
```

مهم: `libgadget.so` و`libagent.so` لا تُرفع للمستودع؛ الـworkflow ينزّل Gadget الرسمي
وينسخ `agent.js` باسم `libagent.so` (لأن أندرويد لا يستخرج إلا ملفات `lib*.so`).

## البناء عبر GitHub Actions (من الجوال)

1. أنشئ مستودعاً **public** جديداً على GitHub.
2. ارفع محتويات هذا المجلد (أو أرسلها/اطلب مني رفعها).
3. ادخل `Actions` → `Build APK` → `Run workflow` (أو يكفي push).
4. بعد نجاح البناء نزّل الـArtifact باسم `frida-demo-debug-apk`.
5. فك ضغط الـzip، ثبّت `app-debug.apk` (اسمح بتثبيت من مصدر غير معروف).

> المعمارية المدعومة: **arm64-v8a** فقط (معظم الجوالات الحديثة).

## كيف يعمل

- `MainActivity.onCreate` ينادي `System.loadLibrary("gadget")` قبل حساب النتيجة.
- Gadget يقرأ `libgadget.config.so` (وضع `script`) ويحمّل `libagent.so`.
- `agent.js` ينتظر `rpc.exports.init` ثم:
  `Java.use('...MainActivity').getScore.implementation = () => 1337`.
- بعدها `getScore()` يرجع 1337، والشاشة تعرضها. اضغط الشاشة لتحديث القيمة.

`useLegacyPackaging = true` في `app/build.gradle.kts` يضمن استخراج المكتبات
(ومنها ملفات الإعداد/السكربت) إلى مجلد `lib` وقت التثبيت، وهذا ما يعتمد عليه Gadget.

## بناء محلي (اختياري)

يحتاج JDK 17 + Android SDK (API 34) + Gradle 8.7:

```sh
./scripts/fetch-gadget.sh
gradle assembleDebug
```

## ملاحظات

- Frida المستخدمة: **16.7.19** (الجسر Java مدمج، فلا حاجة لـbundler).
- إن احتجت إصدار Frida 17 لاحقاً: استخدم `frida-compile` + `frida-java-bridge` لبناء السكربت.
- هذا مشروع تدريبي على تطبيقك فقط. لا تستخدمه على تطبيقات/ألعاب طرف ثالث.
