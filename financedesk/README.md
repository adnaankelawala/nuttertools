# financedesk
Offline-first billing, invoicing &amp; financial analytics suite in pure HTML/JS. Create Sales Invoices &amp; Purchase Bills (Billbook), build modular Presets, process bulk &amp; combined payments with disk-level undo (Payment Engine), batch-export ZIP/PDF slips (Export Machine), track AR/AP (Insights), and analyze folders in an Excel-like grid (Sheet).

# FinanceDesk Suite

An **offline-first, zero-backend invoicing, payment reconciliation, batch export, and financial analytics suite** built with vanilla HTML, CSS, and JavaScript. Designed around portable `.json` invoice records, every tool runs directly in your browser with no frameworks, build steps, or servers required.

---

## 📦 Suite Overview

| File | Application | Purpose |
| :--- | :--- | :--- |
| **`Billbook Main.html`** | **FinanceDesk Billbook Main** | Create & edit **Sales Invoices** and **Purchase Bills** (*Product* / *Service*), calculate item-wise or overall taxes/discounts/charges, track payments & due dates, save directly to local `.json` files, and export JPG/PDF/B&W/WhatsApp slips. |
| **`Billbook Presets.html`** | **FinanceDesk Billbook Presets** | Visual editor for creating **Full Preset Bundles** or **Modular Section Presets** (Business, Invoice Defaults, Item Settings, Billing, Payments) to auto-fill `Billbook.html`. |
| **`Payment Configuration Engine.html`** | **Payment Configuration Engine** | Bulk payment manager for multiple `.json` bills. Allocate a single lump-sum **Combined Payment** across bills, edit payment histories, overwrite original `.json` files on disk (with file-level Undo/Redo), and batch-export payment receipt slips. |
| **`Export Machine.html`** | **FinanceDesk Export Machine** | Bulk slip renderer for folders or batches of Billbook `.json` files. Apply unified slip styling and export all slips as a **JPG `.zip`**, **Combined PDF**, or **Separate PDFs**. |
| **`Insights.html`** | **FinanceDesk Insights** | Executive **Accounts Receivable (Sales)**, **Accounts Payable (Purchases)**, Net Exposure, and Overdue analytics dashboard with multi-level grouping, aggregates, sorting, and filtering. |
| **`Sheet.html`** | **FinanceDesk Sheet** | High-capacity Excel-style data grid & statement builder. Import folders of JSON/CSV bills into IndexedDB, slice with multi-level grouping/aggregates, export ZIP/Batch/CSV, or print full tabular statements. |

---

## ✨ Detailed Features by Tool

### 1. `Billbook.html` — Invoice & Purchase Bill Creator
- **Document & Category Modes:** Switch between **Sales Invoice** / **Purchase Bill** and **Product** / **Service** with context-aware labels (*Bill To* / *Supplier* / *Service Provider*).
- **Flexible Numbering:** `Time Based`, `Increment Based` (persists last number per doc type), or `Manual`.
- **Item & Taxation Engine:**
  - Toggle between **Overall** and **Item-wise** tax/discount modes.
  - Supports Qty × Price or **Direct Total**, optional **HSN/SAC** column, and multi-line **Additional Descriptions**.
  - Per-item GST %, Cess %, Disc %, plus unlimited custom per-item `Charges/Discount` (`BT` Before Tax / `AT` After Tax) and lump-sum `Add/Less` rows.
  - Overall GST, Other Tax/Cess, Charges (`%`), Discounts (`BT`/`AT`), `ADD/LESS` adjustments, and **Auto Round-off**.
- **Payments & Due Tracking:** Track Paid / Unpaid / Partially Paid / Overpaid status, due dates with overdue alerts, payment history table, and `Mark as Sent` (`Auto` unchecks on edits or `Manual`).
- **Trilingual UI & Slips:** Independent **Page Language** and **Slip Language** (**English**, **Hindi (`हिंदी`)**, **Gujarati (`ગુજરાતી`)**) with Indian number-to-words (*Crore / Lakh / Thousand*), optional numeral translation, and customer signature line.
- **Direct File Linking & History:** Silent `Ctrl+S` overwrite via **File System Access API** + **IndexedDB**, visual unsaved/saved border indicator, **30-level Undo/Redo**, browser **Drafts**, **Session Autosave**, and **Preset Autofill**.
- **Slip Customization & Export:** Light / Dark / Black / Print B/W themes, Watermark, Date Format (`DMY`/`MDY`/`YMD`), Decimal Places (`0–6`), Paper Presets (`Default`, `A4`, `Letter`, `A5`, `A3`, + Custom Presets) in `mm`, **Column Size Adjustment**, Multi-page PDF pagination, JPG download (`html2canvas`), and WhatsApp / Web Share reminders.

---

### 2. `Billbook Presets.html` — Modular & Bundle Preset Builder
- **Full Bundle or Single-Section Exports:** Save an entire preset profile (`_FullBundle_FinanceDesk.json`) or export individual sections (`Business`, `Invoice Defaults`, `Item Settings`, `Billing`, `Payments`).
- **Extract from Existing Bills:** Import any `Billbook.html` `.json` invoice file via the **Import Preset Review** modal to turn its configuration into a reusable preset.
- **Direct Overwrite:** Link and overwrite existing preset files silently with `Ctrl+S`.

---

### 3. `Payment Configuration Engine.html` — Bulk Payment & Receipt Manager
- **Multi-File Import & Permission Manager:** Import multiple single or batch `.json` bills into IndexedDB with per-file write-permission status indicators.
- **Inline & Historical Payment Editing:** Enter `Pay Now` and `Reference` inline per row, or expand any bill to add, edit, or delete historical payment entries.
- **Combined Payment Allocator:** Enter one combined amount, date, and reference to automatically distribute payments across unpaid bills in either **Default** (chronological) or **Pipeline** (visible filtered/sorted) order, with live allocation previews and overpayment rollover.
- **50-Level Undo/Redo Including Disk Overwrites:** Safely undo or redo inline edits, combined allocations, and even **file overwrites on disk** (restores previous `.json` file contents).
- **Bulk Receipt Slip Export:** Preview and batch-export payment receipt slips as a **JPG `.zip`**, **Combined PDF**, **Separate PDFs**, or **Print B/W**.

---

### 4. `Export Machine.html` — Batch Slip Renderer
- **Folder & Multi-File Import:** Recursively load `.json` bills from folders (`webkitdirectory`) into IndexedDB and switch between them via a file chip strip.
- **Unified Slip Overrides:** Apply consistent Theme, Language, Currency, Watermark, Paper Size, Zoom, and Column Widths across all imported slips without altering the underlying `.json` files.
- **Batch Outputs:** Export all slips at once as a **JPG `.zip` archive**, **Combined PDF** (one print dialog containing all paginated slips), or **Separate PDFs** (sequential print dialogs per slip).

---

### 5. `Insights.html` — AR / AP & Overdue Analytics Dashboard
- **Financial Exposure Summary:** Displays **Net Financial Exposure** (*Receivables − Payables*) alongside dedicated **Accounts Receivable (Sales)** and **Accounts Payable (Purchases)** cards with settlement progress bars and overdue totals.
- **Persistent Sticky Summary Bar:** Live overdue count, receivable balance, payable balance, net exposure, and filtered record count.
- **Multi-Level Pipeline Controls:**
  - **Multi-Level Grouping** with **Common** or **Separate** per-level aggregate calculations (`Sum`, `Count`, `Min`, `Max`, `Average` on Balance Due, Grand Total, Subtotal, Total Paid, or Net Balance).
  - **Multi-Level Sorting & Cascading Filters** (context-aware `Auto` dropdowns + numeric/date operators) + Global Search.
  - **Save / Export / Override Pipeline Presets** (`financeDeskInsightsPipeline` `.json` format).
- **Detailed Cards:** Expand any record to inspect line items, tax/discount/charge breakdowns, payment history, and terms/policies.

---

### 6. `Sheet.html` — Spreadsheet Grid & Tabular Statement Builder
- **Multi-Format & Folder Import:** Load Individual JSON, Batch JSON, CSV files, or entire folder trees into IndexedDB (`motodesk_finance_idb_v2`) with parallel streaming and progress tracking.
- **40+ Analytical Columns:** Includes File Name, Folder Path, Doc Type, Category, Itemized columns, **Master Summary** & **Master Payment** multi-line cell stacks, Subtotal, Discounts, Charges, GST, Cess, Grand Total, Paid, Balance Due, and Status.
- **Pipeline & Grid Controls:**
  - **Grouping** with per-group `Σ` total rows (`Show Totals`) and **Multi-Aggregate Chips** (`A1`, `A2`, …) in Common or Separate mode.
  - **Columns Control** (`Hide` / `Show` mode with drag-to-reorder rules), resizable columns, double-click / one-click **Fit Columns**, and Excel-style per-column filter popups.
  - **Table Presets** (`.fdpreset.json`) with import, export, and direct overwrite support.
  - **Imported Files Manager:** View and remove records ordered by the active pipeline.
- **Statement / Slip View Mode:** Turn the filtered/grouped grid into a printable Portrait/Landscape statement with Company & Party headers, **Dual Zoom** (`Labels Zoom` & `Table Zoom`), tight-fit width, and **JPG / Multi-page PDF / Print B/W / Share Message** export.
- **Re-Export Data:** Export records back to **Individual JSON `.zip`** (preserving folder structure), **Single Batch `.json`**, or **Merged `.csv`**.

---

## 🚀 Getting Started

1. Clone or download this repository.
2. Open any `.html` file directly in a modern desktop or mobile browser (**Google Chrome** or **Microsoft Edge** recommended for full **File System Access API** silent saving and folder linking).
3. Start in **`Billbook.html`** to create invoices/bills (optionally configure defaults in **`Billbook Presets.html`**), then use **`Payment Configuration Engine.html`**, **`Export Machine.html`**, **`Insights.html`**, and **`Sheet.html`** on your saved `.json` files or folders.

---

## ⌨️ Keyboard Shortcuts

| Application | Shortcut | Action |
| :--- | :--- | :--- |
| `Billbook`, `Presets`, `Payment Engine` | `Ctrl / Cmd + S` | Save / overwrite linked `.json` file(s) |
| `Billbook`, `Payment Engine`, `Sheet` | `Ctrl / Cmd + P` | Export / Print Slip as PDF |
| `Billbook`, `Payment Engine` | `Ctrl / Cmd + Z` | Undo (including file overwrites in Payment Engine) |
| `Billbook`, `Payment Engine` | `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |
| `Billbook` | `Ctrl / Cmd + Enter` *(inside Items)* | Add new item row |

---

## 🌐 Browser & Offline Notes

- **Offline Usage:** All billing math, IndexedDB persistence, localStorage autosaves, multi-page PDF pagination, and `.zip` / `.csv` exports work completely offline.
- **Online Dependencies (CDN):** High-resolution JPG export (`html2canvas` via `cdnjs.cloudflare.com`) and the cursive signature font (`Caveat` via `fonts.googleapis.com`) require internet access when loading the pages.
- **Direct Disk Overwrite:** Uses the Chromium **File System Access API** (`showOpenFilePicker` / `showSaveFilePicker`); Firefox and Safari fall back gracefully to standard file upload and browser download.

---

## 👤 Author

**Adnaan Kelawala**
