# ledgerbook
Offline-first Debit/Credit ledger suite in vanilla HTML/JS. Manage single-person accounts and printable multi-page PDF/JPG statements (LedgerBook), analyze & aggregate folders of ledgers (LedgerSheet), and manage consolidated email & Google Calendar due reminders (Ledger DueHub + Apps Script).

# LedgerBook Suite

An **offline-first, zero-backend Credit / Debit ledger & analytics suite** built with vanilla HTML, CSS, and JavaScript. Track single-person or party accounts (*Debit · You Gave* vs *Credit · You Got*), generate customizable multi-page PDF/JPG statements, analyze entire folders of ledger files in an Excel-style grid, and sync consolidated email and Google Calendar due reminders using your own Google Apps Script deployment.

No build tools, frameworks, or servers are required—just open the `.html` files directly in a modern browser.

---

## 📦 What's Included

| File | Role |
| :--- | :--- |
| **`LedgerBook .html`** | Core Debit/Credit ledger app for recording entries, managing multiple ledgers in a single `.json` file, printing/sharing statements, and syncing due-date reminders. |
| **`LedgerSheet.html`** | Multi-file & folder analytics sheet. Imports multiple LedgerBook `.json`/`.csv` files or folder trees into a filterable, groupable, resizable grid with ZIP/Batch/CSV & statement export. |
| **`Ledger DueHub.html`** | Centralized Due Manager for Google Apps Script & Google Calendar. Links local `.json` files/folders to detect mismatches, bulk-edit/delete dues, and migrate connections. |
| **`Google Appscript Code.java`** | Google Apps Script backend (`Code.gs`) powering consolidated daily reminder emails, a dedicated `LedgerBook` Google Calendar, and the DueHub API. |

---

## ✨ Features by Module

### 1. `LedgerBook .html` — Account & Statement Manager
- **Multi-Ledger Workspace:** Create, edit, delete, merge-import, and reorder multiple accounts inside one `.json` file (drag-and-drop chips, quick **Swap** bar, or **Arrange** modal).
- **Entries & Settle Up:** Record **Debit (You Gave)** and **Credit (You Got)** transactions with custom Groups/Categories, Payment Modes, Dates, and Notes. Includes a **Settle Up** guard that requires typing the exact remaining balance to close an account to zero.
- **Direct Local File Saving:** Uses the **File System Access API** + **IndexedDB** for silent `Ctrl+S` overwrites to your linked `.json` file, visual unsaved/saved border indicators, and a guarded **Delete File** workflow (with automatic download/upload fallbacks on browsers without File System Access support).
- **Undo / Redo & Drafts:** Full history stack (`Ctrl+Z` / `Ctrl+Y`) and browser-stored **Drafts**.
- **Printable & Shareable Account Statements:**
  - Configurable Company & Account headers with custom identifier rows and handwritten-style signatory blocks.
  - Statement themes (**Light**, **Dark**, **Black**, and **Print B/W**).
  - Paper presets (**Default**, **A4**, **Letter**, **A5**, **A3**, and **Custom** presets) with zoom control and automatic **multi-page PDF pagination**.
  - Export or share as **JPG image** (via `html2canvas`), **PDF**, or pre-filled **WhatsApp / Web Share** reminder messages.
- **Per-Ledger Due Tracking & Auto-Sync:** Set a due date, calendar time, balance direction (`Both`, `Debit Only`, `Credit Only`), trigger threshold (`+` or `−`), and `Before` / `On Due Date` / `After` reminder days. Pending changes auto-sync to Google on `Ctrl+S`, with a **Live Match Check** button to verify alignment with Apps Script.

---

### 2. `LedgerSheet.html` — Multi-Account Analytics Sheet
- **Bulk & Folder Import:** Load individual `.json` files, batch backups, `.csv` files, or an entire folder tree (`webkitdirectory`) into browser **IndexedDB** storage (`fd_ledger_sheet_idb_v1`).
- **Multi-Level Pipeline Controls:**
  - **Grouping & Aggregates:** Multi-tier grouping with `Show Totals` and **Common** or **Separate** per-level aggregate chips (`Sum`, `Count`, `Min`, `Max`, `Average` across `Debit`, `Credit`, `Entry Amount`, `Net Balance Impact`, and `Running Balance`).
  - **Sorting & Filtering:** Multi-level sorting, rule-based filters (with context-aware `Auto` dropdowns), per-column Excel-style filter popups, and global quick search.
  - **Columns Control:** `Hide` or `Show` mode with drag-and-drop column rule reordering, drag-to-resize columns, and double-click / one-click **Fit Columns**.
- **Export & Reconstruction:**
  - Export filtered/loaded data back to **Individual LedgerBook `.json` files in a `.zip`** (preserving folder paths), **Single Batch `.json`**, or **Merged `.csv`**.
  - Save/load reusable **Table Presets** (`.fdpreset.json`) with direct file overwrite support.
- **Slip / Statement View Mode:** Turn the filtered/grouped table into a printable multi-page statement with Portrait/Landscape paper presets, independent **Labels Zoom** & **Table Zoom**, decimal precision (`0–6`), and **JPG / PDF / Print B/W / Message** export.

---

### 3. `Ledger DueHub.html` — Centralized Due & File Sync Hub
- **Apps Script + Local File Matching:** Fetches all scheduled records from your Apps Script deployment and matches them by ledger ID against imported local `.json` files or folders.
- **Mismatch Detection & Push Sync:** Flags differences between local `.json` files and Apps Script (balance, due date, calendar time, channels, rules, etc.) and pushes single, filtered, or all mismatched ledgers (`File → Script`).
- **Safety Lock Mode:** Starts **Locked** so only linked, writable local files can be modified or deleted—keeping disk files and Google synced. Unlocking unlinked records requires typing `CONFIRM`.
- **Single & Bulk Deletion:** Remove **Email only**, **Google Calendar event only**, or **Both** across single or filtered records (requires typing `DELETE`), automatically updating linked `.json` files on disk.
- **Local-Files Connection Migration:** Upload local LedgerBook `.json` files (and optional `LedgerBook_Google_Connection.json` files) to test a new Apps Script URL/Email/PIN, resync all tracked dues directly from local files, and update sync hashes + connection JSON files on disk (requires typing `MIGRATE`).

---

### 4. `Google Appscript Code.java` — Google Apps Script Backend
- **PIN-Protected JSON API:** Authenticates requests via `SECRET_KEY` (`doGet`, `doPost`) supporting `test`, `syncEmail`, `syncCalendar`, `listRecords`, `saveDueRecord`, and `deleteDueRecords`.
- **Dedicated Google Calendar:** Automatically creates and manages a separate **`LedgerBook`** calendar with 30-minute timed events, popup reminders at event time + configured `beforeDays`, and automatic cleanup of legacy default-calendar events.
- **Consolidated Daily Reminder Emails:** `dailyDueReminderCheck()` groups all matching **Overdue**, **Due Today**, and **Upcoming** ledgers by recipient email into **one consolidated HTML summary email per day** (with a same-day guard to prevent duplicates even on hourly triggers).
- **Smart Balance Rules:** Never sends reminders when balance is `0`; respects `direction` (`both`, `debit`, `credit`), `threshold`, and `autoStopAfterDue`.

---

## 🚀 Getting Started

### Basic Offline Usage
1. Clone or download this repository.
2. Open **`LedgerBook .html`** in **Google Chrome** or **Microsoft Edge** (recommended for full **File System Access API** silent saving and folder linking).
3. Create ledgers, record entries, and press **`Ctrl+S`** to link and save your `.json` file.
4. To analyze multiple ledger files or folders together, open **`LedgerSheet.html`** and import your files or folder.

### Optional: Google Apps Script Setup (Email & Calendar Sync)
1. Go to [script.google.com](https://script.google.com/) and create a **New Project**.
2. Open `Code.gs` and paste the contents of **`Google Appscript Code.java`**.
3. Change `SECRET_KEY` at the top of the script to your own private PIN/password and save (`Ctrl+S`).
4. Click **Deploy → New deployment → Select type: Web app**:
   - **Execute as:** `Me`
   - **Who has access:** `Anyone`
5. Copy the generated **Web App URL** (ending in `/exec`).
6. Set up the daily reminder trigger:
   - In Apps Script, open **Triggers** (clock icon) → **Add Trigger** → Function: `dailyDueReminderCheck`, Event source: `Time-driven`, Type: `Day timer` (or run `setCustomDailyTrigger(9, 0)` once from the editor).
   - Authorize the Gmail and Google Calendar permissions when prompted.
7. In **`LedgerBook .html`** (⚙️ icon in *Due Date & Reminders*) or **`Ledger DueHub.html`** (⚙️ icon in the header), enter your **Email**, **Secret Key / PIN**, and **Web App URL**, then click **Test Connection**.
   - Connection settings are saved in browser `localStorage` (`ledgerbook_google_cfg_v1`) and shared across `LedgerBook` and `Ledger DueHub`, or can be exported/imported as `LedgerBook_Google_Connection.json`.

---

## ⌨️ Keyboard Shortcuts

| App | Shortcut | Action |
| :--- | :--- | :--- |
| `LedgerBook` | `Ctrl / Cmd + S` | Save linked `.json` file & auto-sync pending Google reminders |
| `LedgerBook` / `LedgerSheet` | `Ctrl / Cmd + P` | Print / Save Statement as PDF |
| `LedgerBook` | `Ctrl / Cmd + Z` | Undo |
| `LedgerBook` | `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |

---

## 🌐 Browser & Compatibility Notes
- **Chrome / Edge (Desktop):** Full support for direct file/folder read-write linking (`showOpenFilePicker`, `showSaveFilePicker`, `showDirectoryPicker`).
- **Firefox / Safari / Mobile Browsers:** Supported using standard file upload & download fallbacks (read-only linking for folders/files in `Ledger DueHub`).
- **Offline Capability:** All core accounting, local storage, IndexedDB caching, and PDF printing work offline. Image export (`html2canvas`) and fonts load from CDN (`cdnjs.cloudflare.com` and `fonts.googleapis.com`) when online.

---

## 👤 Author

**Adnaan Kelawala**
