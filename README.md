# Paman Kasir

An offline-first Android Point of Sale (POS) application built with **Jetpack Compose**, **Material Design 3**, **local SQLite3**, and **58mm Bluetooth ESC/POS thermal printing**.

## Download

Download the latest signed Android APK from [GitHub Releases](https://github.com/anditakaesar/pamankasir/releases/latest).

## Screenshots

| Sales Register | 58mm Receipt Preview |
| :---: | :---: |
| <img src="docs/features/01_Main_Sales.png" width="260" alt="Main Sales Screen" /> | <img src="docs/features/05_Print_Preview.png" width="260" alt="Receipt Print Preview" /> |

See all screens and workflows in **[FEATURES.md](FEATURES.md)**.

---

## Features

- **Sales Register**: 2-column product grid with live search, category filter chips (`All`, `Coffee`, `Tea`, `Bakery`), variant selection bottom sheet, and quick cart quantity controls.
- **Order Detail & Checkout**: Dine In / Takeaway selection, optional customer name and order note, per-line quantity adjustments, and Cash / QRIS / Card payment with quick-cash calculation and change due.
- **Orders History & Receipt Preview**: Searchable and filterable list of completed sales with a 32-column receipt preview dialog and one-tap **Print Receipt**.
- **Menu & Variant Management**:
  - Create, edit, delete, and toggle active status of menu items.
  - Local product image picker (`PickVisualMedia`) that downsamples, applies EXIF orientation, scales to max `512px`, compresses to JPEG, and stores images privately in app storage.
  - Reusable variant groups and options (`Cup Size`, `Milk Option`, `Sugar Level`, etc.) attachable to any menu item.
- **58mm Bluetooth Thermal Printing**:
  - Connects to paired Bluetooth Classic (SPP) thermal printers via RFCOMM (`00001101-0000-1000-8000-00805F9B34FB`) using raw ESC/POS commands.
  - Formats 32-character-wide receipts with Store Name, Order Date/Number, optional Customer Name and Note, itemized prices with indented variants, and Grand Total.
- **Store Configuration**: Editable store profile (`Store Name`, `Address`, `Phone`) displayed in the POS header and on printed receipts, plus in-app version and build timestamp display.

---

## Tech Stack

- **Language & UI**: Kotlin, Jetpack Compose, Material 3
- **Local Database**: Android `SQLiteOpenHelper` (`paman_kasir.db`, `PRAGMA foreign_keys = ON`)
- **Image Processing**: Android `BitmapFactory`, `ExifInterface`, `ActivityResultContracts.PickVisualMedia`
- **Printing**: Android `BluetoothManager` / `BluetoothSocket` (Bluetooth Classic SPP) + raw ESC/POS
- **Build System**: Gradle Kotlin DSL, AGP `9.4.1`, Kotlin `2.2.10`, `minSdk = 24`, `targetSdk = 37`

---

## Project Structure

```text
app/src/main/java/com/anditakaesar/pamankasir/
├── MainActivity.kt                  # App entry point & screen navigation
├── data/
│   ├── dao/
│   │   ├── CatalogDao.kt            # Categories, menus, and variant groups CRUD
│   │   ├── OrderDao.kt              # Draft cart, checkout, order history, receipt queries
│   │   └── StoreDao.kt              # Store profile queries
│   ├── db/
│   │   └── PamanKasirDbHelper.kt    # SQLite3 schema (10 tables) & initial seed data
│   ├── model/
│   │   └── PosModels.kt             # Domain models and enums
│   ├── printer/
│   │   ├── BluetoothPrinterManager.kt # Paired printer selection & RFCOMM printing
│   │   └── ReceiptFormatter.kt      # 32-column receipt text & ESC/POS byte builder
│   ├── repository/
│   │   └── PosRepository.kt         # StateFlow-backed repository on Dispatchers.IO
│   └── storage/
│       └── MenuImageStorage.kt      # Image minimization & local file cleanup
└── ui/
    ├── components/CommonComponents.kt
    ├── menu/                        # EditMenuScreen, EditMenuItemScreen, VariantsScreen, EditVariantScreen
    ├── more/                        # MoreScreen, StoreDetailScreen, PrinterSettingsScreen
    ├── order/                       # OrderDetailScreen, PaymentScreen
    ├── orders/                      # OrdersScreen (+ receipt preview & print dialog)
    ├── sales/                       # SalesScreen, SelectVariantSheet
    ├── state/PosAppState.kt         # UI state holder & actions
    └── theme/                       # Material 3 colors, theme, typography
```

---

## SQLite3 Database Schema

The local database (`paman_kasir.db`) includes 10 tables:
- `stores`
- `categories`
- `menus` (with `image_uri` and `is_active`)
- `variant_groups`, `variant_options`, `menu_variant_groups`
- `orders`, `order_items`, `order_item_variants`, `payments`

Past orders store immutable snapshots (`menu_name_snapshot`, `variant_summary`, `unit_price_idr`) so editing or deleting menu items never alters historical sales.

---

## Build & Test

### Run Unit Tests
```bash
./gradlew :app:testProdDebugUnitTest
```

### Build Dev Debug APK
```bash
./gradlew :app:assembleDevDebug
```

### Build Prod Release APK
App versioning (`appVersionCode`, `appVersionName`) and `BuildConfig.BUILD_TIME` are configured in `app/build.gradle.kts`, outputting under `app/build/outputs/apk/prod/release/`:

```bash
./gradlew :app:assembleProdRelease
```

Release builds can be signed via a gitignored `keystore.properties` file, environment variables (`ANDROID_KEYSTORE_*`), or automatically via GitHub Actions on `v*` tags.

---

## Thermal Printer Setup

1. Pair your 58mm Bluetooth thermal printer in Android **Settings → Bluetooth**.
2. Open **Paman Kasir → More → Thermal Printer (58mm)**.
3. Grant the Bluetooth permission when prompted, select your paired printer, and tap **Test Print**.

---

## License

Licensed under the **GNU Affero General Public License v3.0 (AGPLv3)** — see [LICENSE](LICENSE) and [EULA](EULA).
