# AGENTS.md — Paman Kasir

Offline-first Android Point of Sale (POS) app (`com.anditakaesar.pamankasir`) built with Kotlin, Jetpack Compose, Material 3, local SQLite3 (`SQLiteOpenHelper`), and 58mm Bluetooth Classic (SPP) ESC/POS thermal printing.

## Build & Test

- **Unit tests:** `./gradlew :app:testProdDebugUnitTest`
- **Dev debug APK:** `./gradlew :app:assembleDevDebug` (adds `.dev` `applicationIdSuffix` for side-by-side testing)
- **Prod release APK:** `./gradlew :app:assembleProdRelease`
- Versioning (`appVersionCode`, `appVersionName`) and `dev` / `prod` flavors live in `app/build.gradle.kts`.

## Project Structure

Code root: `app/src/main/java/com/anditakaesar/pamankasir/`

- `MainActivity.kt` — Navigation routes, locale wrapping, `LocalActivityResultRegistryOwner` setup
- `data/db/PamanKasirDbHelper.kt` — SQLite schema (`DATABASE_VERSION = 4`, `PRAGMA foreign_keys = ON`) and migrations
- `data/dao/` — `CatalogDao.kt`, `OrderDao.kt`, `StoreDao.kt` (raw SQLite queries; no Room/ORM)
- `data/repository/PosRepository.kt` — `StateFlow`-backed repository running on `Dispatchers.IO`
- `data/printer/` — `BluetoothPrinterManager.kt` (RFCOMM SPP) and `ReceiptFormatter.kt` (32-column / 58mm ESC/POS)
- `data/storage/MenuImageStorage.kt` — Local product image scaling/compression
- `ui/state/PosAppState.kt` — Central UI state holder and actions
- `ui/` — Compose screens (`sales/`, `order/`, `orders/`, `menu/`, `more/`, `components/`, `theme/`)
- `docs/pos-mobile.dbml` — Database schema model (DBML)
- `.agents/skills/` — Project-local agent skills (`android-dev`, `astyanm-dbml`, `concise-planning`)

## Conventions & Guardrails

- **Localization:** Bahasa Indonesia (`app/src/main/res/values-in/strings.xml`) is the default locale alongside English (`app/src/main/res/values/strings.xml`). Add any new user-facing or receipt strings to **both** files. Avoid hardcoded UI strings.
- **Database changes:** When modifying tables or columns in `PamanKasirDbHelper.kt`, increment `DATABASE_VERSION`, write a non-destructive `onUpgrade` migration, and update `docs/pos-mobile.dbml`. Past orders rely on immutable snapshots (`menu_name_snapshot`, `variant_summary`, `unit_price_idr`)—never break historical order integrity.
- **Thermal receipts:** `ReceiptFormatter.kt` targets 32-column (58mm) width. Update or add unit tests in `app/src/test/java/com/anditakaesar/pamankasir/` (`ReceiptFormatterTest.kt`, `LocalizationAndReceiptTest.kt`) whenever formatting changes.
- **License & legal assets:** This project is licensed under **AGPLv3** (`LICENSE`, `EULA`). Keep `app/src/main/assets/LICENSE` and `app/src/main/assets/EULA` identical to the root files.
- **Secrets & signing:** Never commit `*.jks`, `*.keystore`, or `keystore.properties` to the repository.
- **Verification:** Run `./gradlew :app:testProdDebugUnitTest` after code or resource changes before finishing a task.
