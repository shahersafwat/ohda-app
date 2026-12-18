# عهدة الشغل / Work Petty Cash

تطبيق أندرويد لتسجيل عهدة العمل ومصروفاتها. يعمل بالكامل بدون إنترنت، وكل البيانات محفوظة على الجهاز.

An Android app for tracking a work cash advance and the expenses spent from it. It works fully offline and keeps everything on the device.

---

## تحميل التطبيق / Download

آخر نسخة جاهزة للتثبيت: **v2.5** (versionCode 7) — من صفحة [Releases](../../releases).

Latest installable build: **v2.5** (versionCode 7) — from the [Releases](../../releases) page.

## بالعربي

### عن التطبيق

تطبيق بسيط لموظف بياخد عهدة من الشركة ويصرف منها. بيسجل كل مبلغ استلمه وكل مصروف، وبيحسب المتبقي أول بأول، ويطلع كشف PDF.

### المميزات

- شاشة واحدة: كارت الرصيد، زرارين «استلمت عهدة» و«صرفت»، وسجل الحركات.
- الرصيد الافتتاحي في الكارت، وتقدر تعدله بالضغط عليه.
- السجل بيعرض المصروفات والإضافات بس، مع فلترة (الكل / المصروفات / إضافات) وترتيب (الأحدث / الأقدم / الأعلى مبلغاً).
- تعديل أي حركة أو حذفها بالضغط عليها.
- شرائح سريعة للبند (تذاكر، صيدلية، صيانة، أخرى) ويمكن إضافة شيب خاص أو حذف شيب بضغطة مطولة.
- تصوير الفاتورة أو اختيارها من المعرض.
- تصدير كشف PDF ومشاركته.
- ثيم داكن وفاتح، واختيار لون التطبيق (ذهبي، أخضر، أزرق، بنفسجي، سماوي).
- عربي وإنجليزي، مع قلب اتجاه الواجهة، واسم التطبيق بيتبع لغة الجهاز.
- تنسيق التاريخ والوقت قابل للتغيير.

### البناء

محتاج JDK 17 و Android SDK 34.

```bash
./gradlew assembleDebug          # نسخة للتجربة
./gradlew assembleRelease        # نسخة الإصدار
```

نسخة الإصدار محتاجة مفتاح توقيع. تقدر تحدد مساره في متغير بيئة:

```bash
export PETTYCASH_KEYSTORE=/path/to/keystore.jks
export PETTYCASH_STORE_PASSWORD=...
export PETTYCASH_KEY_ALIAS=...
export PETTYCASH_KEY_PASSWORD=...
./gradlew assembleRelease
```

من غير مفتاح، نسخة الإصدار بتتوقع بمفتاح الديبج. الملف الناتج في `app/build/outputs/apk/`.

### الاختبارات ولقطات الشاشة

```bash
./gradlew testDebugUnitTest
```

فيها اختبار بيرسم الشاشات بـ Robolectric ويحفظ صور PNG في المجلد اللي في متغير `SHOT_DIR` (الافتراضي `/downloads`).

---

## In English

### What it does

A simple app for someone who receives a cash advance from their employer and spends from it. It records every amount received and every expense, keeps the remaining balance up to date, and exports a PDF statement.

### Features

- One screen: balance card, two buttons ("Advance received" and "Spent"), and the ledger.
- The opening balance sits in the card and is editable by tapping it.
- The ledger lists expenses and additions only, with filter chips (All / Expenses / Additions) and sorting (Newest / Oldest / Highest amount).
- Tap any row to edit or delete it.
- Quick chips for the purpose (Tickets, Pharmacy, Maintenance, Other); add your own with "+", delete one with a long-press.
- Attach a receipt by camera or from the gallery.
- Export the statement as a PDF and share it.
- Dark and light themes, plus an accent colour choice (gold, green, blue, purple, teal).
- Arabic and English with a live RTL/LTR flip; the launcher name follows the device language.
- Date and time formats are configurable.

### Build

You need JDK 17 and Android SDK 34.

```bash
./gradlew assembleDebug          # debug build
./gradlew assembleRelease        # release build
```

The release build needs a signing key. Point the environment at one:

```bash
export PETTYCASH_KEYSTORE=/path/to/keystore.jks
export PETTYCASH_STORE_PASSWORD=...
export PETTYCASH_KEY_ALIAS=...
export PETTYCASH_KEY_PASSWORD=...
./gradlew assembleRelease
```

Without a key the release build falls back to the debug signature. The APK lands in `app/build/outputs/apk/`.

### Tests and screenshots

```bash
./gradlew testDebugUnitTest
```

A Robolectric test renders the screens and writes PNGs to the directory in `SHOT_DIR` (defaults to `/downloads`).

---

### البنية / Structure

```
app/src/main/java/com/shaher/pettycash/
  MainActivity.kt   نقطة الدخول، الثيم والاتجاه / entry point, theme and direction
  Model.kt          البيانات والإعدادات / data model and settings
  Store.kt          الحفظ على الجهاز / persistence
  Theme.kt          الألوان والثيم / colours and theme
  UI.kt             الشاشات / screens
  Report.kt         كشف PDF / PDF statement
app/src/main/res/   الأيقونة والنصوص / icons and strings
```

### Stack

Kotlin · Jetpack Compose (Material 3) · minSdk 26 · targetSdk 34 · Gradle 8.7 · AGP 8.5.2

---

## الترخيص / License

MIT — شوف [LICENSE](LICENSE) / see [LICENSE](LICENSE).
