# Release Notes — Paman Kasir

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
