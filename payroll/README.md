# payroll
Offline-first Payroll Ledger, Multi-Month Balance/Loan Tracker &amp; Analytics Sheet in vanilla HTML/JS. Generate multilingual (EN/HI/GU) multi-page PDF/JPG payslips with automatic carry-forward balances, and analyze entire folders of payroll ledgers in an Excel-style grid with ZIP/CSV/statement export.


# Payroll Suite

An **offline-first, zero-backend employee payroll, multi-month balance/loan tracker, and analytics suite** built with vanilla HTML, CSS, and JavaScript. Manage individual employee salary ledgers with automatic month-to-month carry-forward balances, generate multilingual (`EN` / `HI` / `GU`) multi-page PDF/JPG payslips, and aggregate entire folders of payroll files into an interactive Excel-style analytics sheet.

No build steps, servers, or databases to install—just open the `.html` files directly in a modern browser.

---

## 📦 What's Included

| File | Role |
| :--- | :--- |
| **`Payroll_Ledger.html`** *(Payroll Ledger & Payslip)* | Single-employee multi-month payroll ledger, loan/advance tracker, reconciliation view, and customizable payslip generator. |
| **`Payroll_Sheet.html`** *(Payroll Sheet)* | Multi-file & folder analytics workspace. Imports multiple payroll `.json`/`.csv` files or folder trees into a groupable, filterable, resizable grid with ZIP/Batch/CSV & statement export. |

---

## ✨ Features by Application

### 1. `Payroll_Ledger.html` — Employee Payroll & Payslip Generator
- **Multi-Month Timeline & Auto Carry-Forward:**
  - Manage multiple salary months inside a single `.json` file (`payrollLedger` v3.1), filterable by `FROM` / `TO` month range.
  - **Add Month** automatically chains `Closing Balance → Past Unpaid Balance (B/F)` and `Closing Loan → Opening Loan (Carried)`, inherits pay cycle type (`Monthly` or `Manual` shifted by 1 month), and copies the previous month's earnings structure.
  - **Delete Month** previews exact impact on the deleted month and the subsequent month's carried balances before recalculating the chain.
- **Pay Cycle & Attendance:**
  - Switch between **Monthly Cycle** (`1st – End` auto-calculated) and **Manual Cycle** (custom start/end dates with automatic day count).
  - Caps `Paid / Worked Days` against total cycle days and auto-computes `Loss of Pay (LOP)` days.
- **Earnings & Percentage Deductions:**
  - Dynamic earning and deduction components. Deductions support either fixed amounts or **percentage (`%`) of Gross Earnings** (auto-computed and locked from direct edits).
- **Disbursement, Loans & Validation Guards:**
  - **Payments & Advances Disbursed:** Track `+` / `−` payments with date (warns if outside the pay cycle), payment mode (`Bank`, `Cash`, `Cheque`, `UPI`, `Other`), and reference notes.
  - **Loan & Advance Tracker:** Tracks carried opening loan balances, new advances given (`+`), and loan recoveries (`−`), with toggleable visibility on the payslip.
  - **Cumulative Cap Validation & Session Lock:** Live row-level remaining cap hints for payments and recoveries, a hard `CONFIRM` guard before saving/exporting with exceeded limits, and a session-locked **Past Unpaid Balance** field (unlockable per session in ⚙️ Settings).
  - **Max Deduction Cap (`% of Gross`):** Optional configurable legal cap (e.g., `50%` or `10%`, `0` = disabled) with breach alerts in both the summary and on the payslip.
- **Summary & Reconciliation Statement:**
  - Live **Salary & Disbursement Summary** plus a two-part **Reconciliation Statement** (separate *Salary Ledger* and *Loan Ledger*).
- **Multilingual Payslips & Multi-Month Export:**
  - Independent **Page Language** and **Slip Language** in **English**, **हिंदी (Hindi)**, and **ગુજરાતી (Gujarati)**—including localized Indian-numbering amount-in-words (`Lakh`, `Crore`, configurable currency symbol, prefix, and fraction word) and optional translated digits.
  - Slip themes (**Light**, **Dark**, **Black**, **Print B/W**), custom company identifier subheadings, watermark (`CONFIDENTIAL` or custom), signature lines, paper presets (**Default**, **A4**, **Letter**, **A5**, **A3**, and **Custom**), zoom, and smart **multi-page PDF pagination**.
  - Export **Current Month** or **Multiple Months** (`FROM`–`TO`) as `.jpg` (or `.zip` of `.jpg`s), **Combined** or **Separate (one per month) PDFs**, or **WhatsApp / Web Share messages**.
  - **Mark as Sent to Employee** tracker per month with `Auto` (auto-unchecks on payslip edits) or `Manual` mode.
- **Direct Local File Saving & History:**
  - Uses the **File System Access API** + **IndexedDB** for silent `Ctrl+S` overwrites (`Grant Permission` / `Re-link File`), visual red/green save-state border (`UNCHANGED` / `UNSAVED` / `SAVED`), **Undo/Redo** (`Ctrl+Z` / `Ctrl+Y`), and browser **Session Autosave**.

---

### 2. `Payroll_Sheet.html` — Multi-Employee & Folder Analytics Sheet
- **Bulk & Folder Tree Import:**
  - Import individual `.json` ledgers, batch backups, `.csv` files, or entire nested folder trees (`webkitdirectory`) with live progress & throughput stats (`files/s`) persisted in **IndexedDB** (`fd_payroll_sheet_idb_v1`).
  - Includes an **Imported Payroll Files Manager** synced to active pipeline sorting/grouping/filtering to inspect or remove records.
- **Multi-Level Pipeline Controls:**
  - **Grouping & Aggregates:** Multi-tier grouping (`Company`, `Employee`, `Department`, `Designation`, `Salary Month`, `Voucher Date`, `Payment Status`, `Payment Method`, `Folder Path`) with `Show Totals` rows and **Common** or **Separate** per-level aggregates (`Sum`, `Count`, `Min`, `Max`, `Average` across 11 numeric metrics including `Gross`, `Deductions`, `Net Salary`, `Total Payable`, `Disbursed`, `Closing Balance`, `Loans`, and `Withheld %`).
  - **Sorting & Rule Filters:** Multi-level sorting, rule-based filters with context-aware `Auto` dropdowns, per-column Excel-style checkbox filter popups (`▼`), and global quick search.
  - **Columns Control:** `Hide` or `Show` mode with drag-and-drop column rule reordering, drag-to-resize headers, double-click / one-click **Fit Columns**, and chunked rendering (`2,000` rows per batch) for large datasets.
- **Rich Payroll Columns:**
  - Displays 43 fields including `Company Identifiers` (`company.customFields`), `Pay Cycle Type` & dates, attendance summary, stacked multi-line bubbles (`Master Summary`, `Master Payment`, `Opening Loan Details`, `Loan Recovery Details`), and `Withheld % of Gross` cap badges.
- **Export & Reusable Table Presets:**
  - Export as **Individual `.json` files in a `.zip`** (preserving folder paths), **Single Batch Backup `.json`**, or **Merged `.csv`**.
  - Export/Import **Table Presets** (`.fdpreset.json`) saving column widths and full pipeline rules, with direct file overwrite support.
- **Statement / Slip View Mode:**
  - Toggle **Slip / Statement View Mode** to render the filtered/grouped grid as a formatted multi-page statement with auto-fetched Company Identifiers, Portrait/Landscape paper presets, independent **Labels Zoom** & **Table Zoom**, `Tight fit` width matching, decimal precision (`0–6`), and **JPG / Multi-Page PDF / Print B/W / Message** export.

---

## 🚀 Getting Started

1. Clone or download this repository.
2. Open **`Payroll_Ledger.html`** in **Google Chrome** or **Microsoft Edge** (recommended for full **File System Access API** silent saving and folder imports).
3. Enter employer details (optionally save them as defaults), employee profile, attendance, and salary components, then press **`Ctrl+S`** to save and link your `.json` ledger file.
4. To view, group, filter, or export reports across multiple employees or months at once, open **`Payroll_Sheet.html`** and import your `.json` files, `.csv` files, or folder tree.

---

## ⌨️ Keyboard Shortcuts

| App | Shortcut | Action |
| :--- | :--- | :--- |
| `Payroll Ledger` | `Ctrl / Cmd + S` | Save / overwrite linked `.json` ledger file |
| `Payroll Ledger` / `Payroll Sheet` | `Ctrl / Cmd + P` | Print / Save Payslip or Statement as PDF |
| `Payroll Ledger` | `Ctrl / Cmd + Z` | Undo |
| `Payroll Ledger` | `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |
| `Payroll Ledger` | `Esc` | Close open month modals |

---

## 🌐 Browser & Offline Notes
- **Chrome / Edge (Desktop):** Full support for direct file read-write linking (`showOpenFilePicker`, `showSaveFilePicker`) and folder tree imports (`webkitdirectory`).
- **Firefox / Safari / Mobile Browsers:** Supported via standard file upload and download fallbacks.
- **Offline Usage:** All payroll calculations, IndexedDB storage, LocalStorage sessions, and PDF printing work offline. `html2canvas` (for JPG export) and Google Fonts (`Caveat` signature font) load from CDN when online.

---

## 👤 Author

**Adnaan Kelawala**
