# motodesk
Offline-first vehicle dealership &amp; deal ledger suite in vanilla HTML/JS. Manage vehicle deals, cash flows, and multi-page PDF/JPG slips (MotoDesk Dealbook), analyze recursive folders of records with ZIP/batch export (MotoDesk Sheet), and monitor overdue payments &amp; RC transfers (MotoDesk Monitor).


# MotoDesk Suite

An **offline-first, zero-backend vehicle deal ledger, analytics, and deadline-monitoring suite** built with vanilla HTML, CSS, and JavaScript. Designed for automobile dealers, brokers, and vehicle resellers to track vehicle purchases, upgrades/expenses, sales, profit/loss, RC transfers, and payment due dates—completely in the browser with no servers or build steps required.

---

## 📦 What's Included

| File | Role |
| :--- | :--- |
| **`Dealbook Main.html`** | **MotoDesk Dealbook** — Create and edit individual vehicle deal files (`.json`), track multi-installment purchase/selling payments & cash-flow entries, and generate printable multi-page Deal Slips. |
| **`Sheet.html`** | **MotoDesk Sheet** — Bulk analytics grid for importing individual `.json` files, batch backups, `.csv` files, or entire recursive folder trees with multi-level grouping, filtering, ZIP/Batch/CSV export, and statement printing. |
| **`Monitor.html`** | **MotoDesk Monitor** — Focused alert dashboard that scans multiple `.json` vehicle files to highlight **Overdue** due dates, **Due Soon** (`≤ 3 days`) deadlines, and **RC Pending** transfers. |

---

## ✨ Features by Module

### 1. `Dealbook Main.html` — MotoDesk Dealbook (v2.0 Schema)
- **Vehicle & RC Details:** Record Vehicle Name, Model/Year, Registration Number, Registration Date, Odometer (KM), Fuel Type, Transmission, and RC Transfer Status (`Not Sold`, `Pending`, `In Progress`, `Completed`, `NOC Issued`).
- **Contacts & Business Branding:**
  - Expandable **Buyer & Seller** cards (Name, Address, Mobile, plus custom detail rows).
  - **Business / Branding** section (Firm Name, Address, Authorised Signatory Name, and Business Identifiers like GST/PAN/Licence) with one-click baseline persistence (`💾 Save Business`) across new forms.
- **Cash Flow & Profit/Loss Tracking:**
  - Multi-row **Purchase Payments** and **Selling Payments** with dates and payment references.
  - Itemized **Expense / Income** entries with expandable notes and per-row **Due Date** tracking.
  - Real-time **Pending Deadlines & Paperwork** badge & drawer flagging RC status and overdue/upcoming due dates.
  - Multi-block **Vehicle Notes & Details** section.
- **Live Deal Slip & Export:**
  - **Light / Dark / Black / Print B/W** slip themes and optional custom **Watermark** (e.g., `DRAFT`).
  - Independent **Page Language** and **Slip Language** in **English**, **हिंदी (Hindi)**, and **ગુજરાતી (Gujarati)** (including localized script digits on slips).
  - Paper presets (**Default**, **A4**, **Letter**, **A5**, **A3**, and **Custom** presets with save/rename/remove), dimensions in `mm`, font zoom (`+/-`), border toggle, and automatic **multi-page PDF pagination**.
  - Export or share as **JPEG Image** (`html2canvas`), **PDF**, **Print B/W**, or **WhatsApp / Web Share summary message**.
- **Direct File Linking & Safety:**
  - Links directly to local `.json` files via the **File System Access API** + **IndexedDB** (`🔗 LINKED` / `⚠ UNLINKED` / `✦ NEW` indicator + `Grant Permission` / `Re-link File`), with download/upload fallbacks for unsupported browsers.
  - Visual left/right screen border for save state (`Unsaved` red / `Saved` green), **Session Autosave** across refreshes, **Drafts Manager**, **Undo / Redo** (`Ctrl+Z` / `Ctrl+Y`), and an internal `auditLog`.

---

### 2. `Sheet.html` — MotoDesk Sheet (Analytics & Bulk Export)
- **Parallel & Folder-Tree Import:**
  - Import single `.json` records, batch backups (`motoDeskDealbookBatch`), `.csv` files, or **entire recursive folder trees** (`📁 Import Folder — JSON` / `📁 Import Folder — CSV`) with chunked progress feedback and **IndexedDB** persistence (`motodesk_sheet_idb`).
- **Multi-Level Pipeline Controls:**
  - **Grouping & Aggregates:** Multi-tier hierarchical grouping with **Common** or **Separate** per-level aggregates (`Sum`, `Count`, `Min`, `Max`, `Average` across `Net Profit/Loss`, `Total Purchase`, `Total Selling`, `Total Expenses`, `Total Income`, `Total Inflow`, `Total Outflow`, `Odometer`, and `Custom IDs`).
  - **Sorting & Filtering:** Multi-level sorting, rule-based filters (with context-aware `Auto` dropdowns, numeric comparisons, and relative date operators like `Today`, `Yesterday`, `This week`, `Last month`), per-column Excel-style filter popups, and Quick Search.
  - **Columns Control:** `Hide` or `Show` specific columns, drag-to-resize widths, double-click width reset, and sticky column totals footer.
- **Lossless v2.0 Export:**
  - **Individual Files (.zip):** Built-in ZIP generator (preserving folder paths and every v2.0 field—`seller`, `buyer`, `business`, `customFields`, `auditLog`).
  - **Single Batch File (.json):** Consolidated `motoDeskDealbookBatch` backup.
  - **Merged CSV (.csv):** Complete spreadsheet summary export.
- **Slip & Print View Mode:**
  - Turn any filtered/grouped grid into a customizable multi-page statement with Company/Party headers, **Portrait / Landscape** paper presets, independent **Labels Zoom** & **Table Zoom**, tight-fit width toggle, and **JPG / PDF / Print B/W / Message** export.

---

### 3. `Monitor.html` — MotoDesk Monitor (Deadlines & RC Dashboard)
- **Multi-File Monitoring:** Upload one or multiple `.json` deal files (individual, array, or batch format) to inspect all pending obligations in one place.
- **Severity Triage:**
  - Automatically filters to vehicles with `RC Pending` / `In Progress` or active entry due dates.
  - Color-coded cards and severity-first sorting: **Red** (Overdue), **Yellow** (Due Today or `≤ 3 days`), **Blue** (Upcoming).
- **Interactive Filtering:** Filter chips and clickable stat tiles for **All**, **Overdue**, **Due Soon**, and **RC Pending**, paired with a sticky summary bar.
- **Full v2.0 Context & Localization:** Displays Odometer, Fuel/Transmission, Seller & Buyer names + mobile numbers, Business & Signatory tags, Business Identifiers, and itemized due entries in **English**, **हिंदी**, or **ગુજરાતી** with **Light / Dark / Black** themes and desktop width presets.

---

## 🚀 Getting Started

1. Clone or download this repository.
2. Open **`Dealbook Main.html`** in **Google Chrome** or **Microsoft Edge** (recommended for full **File System Access API** direct file linking and folder imports).
3. Enter vehicle, contact, payment, and entry details, then press **`Ctrl+S`** to save your `.json` file.
4. Open **`Sheet.html`** to analyze multiple `.json` files or folders in a spreadsheet view and export `.zip` / batch / `.csv` reports.
5. Open **`Monitor.html`** whenever you want a quick check of overdue payments and pending RC transfers across your `.json` files.

---

## ⌨️ Keyboard Shortcuts

| App | Shortcut | Action |
| :--- | :--- | :--- |
| `MotoDesk Dealbook` | `Ctrl / Cmd + S` | Save / overwrite linked `.json` file |
| `Dealbook` / `Sheet` | `Ctrl / Cmd + P` | Print / Save Slip as PDF |
| `MotoDesk Dealbook` | `Ctrl / Cmd + Z` | Undo |
| `MotoDesk Dealbook` | `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |
| `MotoDesk Dealbook` | `Ctrl / Cmd + Enter` *(inside tracking row)* | Add new cash-flow row |
| `MotoDesk Monitor` | `Esc` | Close settings panel |

---

## 🌐 Browser & Offline Notes
- **Desktop Chrome / Edge:** Full support for silent file overwrites (`showOpenFilePicker` / `showSaveFilePicker`) and recursive folder imports (`webkitdirectory`).
- **Firefox / Safari / Mobile:** Supported with standard file upload/download fallbacks.
- **Offline Usage:** All calculations, IndexedDB storage, ZIP creation, and PDF printing work offline. `html2canvas` (for JPEG export) and Google Fonts (`Caveat`) load via CDN when online.

---

## 👤 Author

**Adnaan Kelawala**
