# Release Notes — Paman Kasir

---

## v1.6.0 (2026-12-07)

### What's New
- **AGPLv3 Licensing**:
  - Switched the project license from `CC BY-ND 4.0` to **GNU Affero General Public License v3.0 (AGPLv3)** across `LICENSE`, `EULA`, bundled `app/src/main/assets/` files, and the **More** menu subtitle (`values/strings.xml` and `values-in/strings.xml`).
- **Automated Release Builds**:
  - Added tag-driven GitHub Actions workflow (`.github/workflows/release.yml`) to run unit tests, build signed `prodRelease` APKs using GitHub Secrets, generate `SHA256SUMS.txt`, and publish GitHub Releases.
  - Added environment variable and `keystore.properties` `signingConfigs` support in `app/build.gradle.kts`.

### Bug Fixes
- **Fixed Legal Document Formatting**: Updated `LegalDocumentScreen` to parse plain-text legal documents into headings, unwrapped paragraphs, and bullet/lettered list items with hanging indents inside a `LazyColumn` so long licenses (like AGPLv3) and `EULA` wrap cleanly on mobile screens.

---

## v1.5.2 (2026-12-07)

### Bug Fixes
- **Improved Bluetooth Thermal Printing Reliability**: Added a post-connect settle delay (`100 ms`), chunked ESC/POS writes (`512` bytes with `20 ms` pacing), and a post-flush drain delay (`500 ms`) in `BluetoothPrinterManager` before closing the RFCOMM socket to prevent intermittent dropped prints where the app reported success.

---

## v1.5.1 (2026-12-07)

### Bug Fixes
- **Fixed crash when opening Edit Menu Item / Printer Settings**: Wrapped the Activity context with `wrapWithAppLocale` in `MainActivity` and provided `LocalActivityResultRegistryOwner` in `CompositionLocalProvider` so `rememberLauncherForActivityResult` (image picker and Bluetooth permission launcher) resolves the `ComponentActivity` properly after applying in-app localization.

---

## v1.5.0 (2026-12-07)

### What's New
- **Bahasa Indonesia & English Localization**:
  - Set **Bahasa Indonesia** as the default interface language while retaining full **English** support using idiomatic Android string resources (`values/strings.xml` and `values-in/strings.xml`).
  - Added an in-app **Bahasa / Language** selector in **Lainnya / More** (`MoreScreen`) with instant reactive switching and persistent preference storage (`AppLocaleManager`).
  - Localized thermal receipt output, print previews, WhatsApp order shares, and printer status messages to match the active app language.

---

## v1.4.0 (2026-12-06)

### What's New
- **WhatsApp Business Support**:
  - Added `<queries>` visibility for `com.whatsapp` and `com.whatsapp.w4b` on Android 11+.
  - Added an in-app **WhatsApp / WhatsApp Business** chooser dialog (with an *"Always use this app"* option) when both apps are installed and no default is configured.
  - Added a **Preferred WhatsApp App** setting (`Ask when both installed`, `WhatsApp`, `WhatsApp Business`) in **More → WhatsApp Template**.
- **2-Line Thermal Receipt Item Format**:
  - Updated 32-column (58mm) receipt formatting (`ReceiptFormatter`) to print word-wrapped menu names on the first line(s) and `xQty` + right-aligned price on a dedicated second line so long menu names never break price alignment.
  - Added clean 32-column word-wrapping for item variants, item notes, and long additional charge labels.

---

## v1.3.0 (2026-12-06)

### What's New
- **Sales Menu Readability & List View**:
  - Updated 2-column grid cards (`ProductCard`) to display up to 2 lines for menu names (`minLines = 2`, `maxLines = 2`).
  - Added a persisted **Grid / List view toggle** next to the Sales search bar, with a compact full-width `ProductListRow` layout for scanning long menu names at a glance.

---

## v1.2.0 (2026-12-06)

### What's New
- **Configurable Variant Selection Rules**: Added `min_select` and `max_select` rules per variant group (DB v4) with **Optional (0–1)**, **Required (1)**, **Multiple (0+)**, and **Custom (Min/Max)** presets in `EditVariantScreen`. Updated `SelectVariantBottomSheet` to require explicit taps for all groups, support deselecting optional groups, toggle distinct multi-select options, and scroll cleanly with keyboard padding.
- **Open / Variable Additional Charges**: Added **Open Amount (Rp)** (`DbChargeType.VARIABLE`) in `EditChargeScreen` for per-order pricing such as courier fees (`Ongkir`), with an in-order amount dialog on `OrderDetailScreen` and automatic reset of manual charges on **Clear Order**.
- **Share via WhatsApp & Message Template**:
  - Added **WhatsApp** share buttons on `OrderDetailScreen` and `PrintPreviewDialog` to send formatted order summaries/receipts directly via WhatsApp (with fallback to WhatsApp Business or system share sheet).
  - Added **More → WhatsApp Template** (`WhatsAppTemplateScreen`) to configure a reusable footer message (e.g., bank account details) automatically appended to shared orders.
- **Dev & Prod Build Flavors**: Added `dev` (`com.anditakaesar.pamankasir.dev` / `Paman Kasir Dev`) and `prod` (`com.anditakaesar.pamankasir`) product flavors for side-by-side testing.
- **Keyboard & Form Improvements**: Added IME-aware scrolling (`imePadding`) across form screens and the variant selection sheet.

---

## v1.1.0 (2026-12-06)

### What's New
- **Category Management**: Added **More → Menu Categories** (`CategoriesScreen`) to search, create, edit, sort, and delete menu categories with menu item counts and safe uncategorizing on delete.
- **Sales Cart Quick-View Sheet**: Made the `"x item(s)"` cart chip in the Sales top bar interactive, opening `CartListBottomSheet` to inspect items, adjust quantities (`+/-`), clear the cart, or jump to Order Detail.
- **Order Item Notes**: Added an optional `Item Note` field in `SelectVariantBottomSheet` (`order_items.note`, DB v2), displayed in the cart sheet, Order Detail, print previews, and printed receipts. Items with different notes are kept as separate cart lines.
- **Printable Print Preview**:
  - Extracted a shared 32-column monospaced `PrintPreviewDialog` used by both **Orders** and **Payment**.
  - Added an outlined **Print Preview** button above **Confirm Payment** on `PaymentScreen` that prints with a `*** UNSETTLED ***` status banner.
- **Enhanced Receipt Header & Footer**: Centered store name, street address, phone number, and status banner in the receipt header, and added a centered `Thank you!` footer.
- **Order Discount & Optional Additional Charges**:
  - Added an optional **Discount (Rp)** field on `OrderDetailScreen` (`orders.discount_idr`, DB v3).
  - Added **More → Additional Charges** (`AdditionalChargesScreen` & `EditChargeScreen`) supporting **Percentage (%)** (calculated from item subtotal, rounded to nearest IDR) and **Fixed Amount (Rp)** rules (e.g., Tax, Service Charge, Packaging Fee), with auto-apply defaults and per-order toggles on `OrderDetailScreen`.
- **In-App Legal Documents**: Added **License** (`CC BY-ND 4.0`) and **EULA** viewers under **More**, bundled offline in `app/src/main/assets/`.

---

## v1.0.0 (`16c5f82` — Initial Release)

### Features
- **Sales Register**: 2-column product grid with live search, category filter chips, variant selection bottom sheet, and quick cart quantity controls.
- **Order Detail & Checkout**: Dine In / Takeaway selection, optional customer name and order note, per-line quantity adjustments, and Cash / QRIS / Card payment with quick-cash calculation and change due.
- **Orders History & Receipt Preview**: Searchable and filterable list of completed sales with a 32-column receipt preview dialog and one-tap **Print Receipt**.
- **Menu & Variant Management**:
  - Create, edit, delete, and toggle active status of menu items.
  - Local product image picker (`PickVisualMedia`) with EXIF orientation, max `512px` scaling, and JPEG compression.
  - Reusable variant groups and options (`Cup Size`, `Milk Option`, `Sugar Level`, etc.) attachable to any menu item.
- **58mm Bluetooth Thermal Printing**: Bluetooth Classic (SPP) RFCOMM connection and 32-column raw ESC/POS receipt formatting.
- **Store Configuration**: Editable store profile (`Store Name`, `Address`, `Phone`), printer settings, and in-app version/build timestamp display.
