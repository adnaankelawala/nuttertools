# fitfeed
Offline-first workout tracking suite in vanilla HTML/JS. Log sets with timings, Each/Total weights, RPE &amp; warmups with live file auto-save (FitFeed), analyze &amp; merge multi-file workout logs in an Excel-style grid (FitFeed Sheet), and compile live disk-synced JSON training payloads for AI coaching (FitFeed with AI).

# FitFeed Suite

An **offline-first, zero-backend workout tracking, analytics, and AI-export suite** built with pure HTML, CSS, and JavaScript. Log sets directly to local `.json` files with IndexedDB storage, analyze and merge multiple workout files in an Excel-style grid, and compile live disk-synced training logs with exact timings for AI coaching.

No servers, accounts, or build steps required—open any `.html` file directly in a modern browser.

---

## 📦 What's Included

| App | Purpose |
| :--- | :--- |
| **`FitFeed.html`** *(FitFeed — Workout Log)* | Core workout logger for recording sets, managing body parts & exercises, tracking timings/RPE/warmups, and auto-saving directly to a linked `.json` file. |
| **`FitFeed Sheet.html`** *(FitFeed Sheet)* | Multi-file read-only analytics grid. Links multiple workout `.json` files, applies multi-level grouping/sorting/filtering, deduplicates records, and exports merged JSON or CSV files. |
| **`FitFeed with AI.html`** *(FitFeed with AI)* | Live disk-reading AI context builder. Reads your linked `.json` workout logs directly from disk, attaches your physical/training profile and coaching instructions, and compiles a structured JSON payload. |

*(Adjust filenames above if you store the `.html` files under custom names in your repository.)*

---

## ✨ Features by App

### 1. `FitFeed` — Workout Log (`v2.16`)
- **3-Step Logging Workflow:**
  1. **Body Parts:** Select or enter inline edit mode (`✎`) to add, rename (cascades across historical entries in IndexedDB), delete, or drag-and-drop reorder (`⠿`).
  2. **Exercises:** Live exercise search (`🔍`), tile badges showing last logged weight/reps/mode/date + sets in current range, plus inline edit mode with rename cascade and drag-and-drop reordering.
  3. **Log Entry:** Record **Weight**, **Each (`×2`) vs Total (`×1`)** weight mode, **Reps**, **RPE**, **Warmup Set** flag, **Notes**, and **Date**.
- **Optional Time Tracking (`⏱`):** Toggle time recording on/off and switch between **Auto** (captures current `HH:MM` on save) or **Manual** (`HH:MM` quick numeric entry).
- **Exercise Summary & Epley Est. 1RM:** Displays Days, Sets, Best Weight, Estimated 1RM (Epley formula), and Total Volume (`Weight × Reps × Mode Multiplier`).
- **History & Recent Log Tables:**
  - Toggle exercise history between **In Range** (`7d`, `30d`, `90d`, `1y`) and **All Time**, grouped by date with weekday labels.
  - Tap edit mode (`✎`) on either table to open the **Entry Editor Modal** for editing any field or deleting a set.
- **High-Speed Storage & Streaming Auto-Save:**
  - Powered by **IndexedDB** (`fitfeed_idb`) with automatic migration from legacy `localStorage` data, chunked large-file imports, and streamed JSON file writes.
  - Links directly to a local `.json` file via the **File System Access API** (with automatic permission re-link on user interaction and `Ctrl+S` shortcut) plus a live sticky progress indicator.
- **Smart Export (inside Settings → File):**
  - **Export Range (`From` / `To`):** Choose **Data Only** (trims unused body parts & exercises) or **Preserve Labels** (keeps your entire body part and exercise library intact).
  - **Export Fresh Labeled File:** Export your entire body part & exercise structure with `0` entries to start a clean log file.
- **Customization:** `Light`, `Dark`, and `Black` themes, `kg` / `lb` units, **Screen Size** presets (`Auto`, `Compact`, `Standard`, `Wide`, `Extra Wide`, `Full HD`), and a **Highlight Warmup Sets** toggle.

---

### 2. `FitFeed Sheet` — Multi-File Analytics & Merger
- **Multi-File Linking:** Link one or multiple FitFeed `.json` (or `.txt` `DATA_PAYLOAD:`) files at once. Each file is indexed separately in IndexedDB (`fitfeed_sheet_idb`) so you can unlink individual files (`🔓 Unlink`) or all files (`🔓 Unlink All`) without touching files on disk.
- **Flexible Date Ranges:** View `7d`, `30d`, `90d`, `1y`, `2y`, or `3y` of entries with counts showing entries inside vs outside the active window.
- **Multi-Level Pipeline Controls:**
  - **Grouping:** Unlimited nested grouping (`Date`, `Body Part`, `Exercise`, `Mode`, `Warmup`) with per-group set count, total volume, and best weight.
  - **Sorting:** Multi-tier ascending/descending sorting across any numeric or text field.
  - **Filters:** Multi-rule filtering with context-aware **Auto** cascaded dropdowns plus rich numeric (`=`, `≠`, `>`, `<`, `≥`, `≤`, `between`, `empty`) and relative/exact date operators (`today`, `yesterday`, `this week`, `last month`, `between`, etc.).
  - **Columns Control:** `Hide` or `Show` specific columns, plus drag-to-resize headers and **Reset Widths**.
  - **Warmup Highlight Toggle:** Toggle amber highlighting on warmup rows on or off.
- **Excel-Style Interactive Grid:**
  - Displays `Date`, `Time`, `Body Part`, `Exercise`, `Set`, `Weight`, `Mode`, `Reps`, `Volume`, `Est. 1RM`, `RPE`, `Warmup`, and `Notes`.
  - Click headers to sort, use per-column checkbox filter popups (`▼`), search globally, and view live sticky totals (`Reps`, `Volume`, set count) with progressive rendering (`2,000` rows per step).
- **Duplicate Handling & Merged Exports:**
  - **Merge Duplicates** (collapses exact duplicate IDs & data signatures across overlapping exports) or **Keep All** (re-keys colliding IDs to preserve every row).
  - Optional `From` / `To` export date range.
  - Export **Master Log — Merged JSON (`.json`)** (re-importable back into `FitFeed`) or **CSV — Merged (`.csv`)** with UTF-8 BOM.

---

### 3. `FitFeed with AI` — Live Disk-Synced AI Context Exporter
- **Live Disk Sync (No Stale Cache):**
  - Stores file handles in IndexedDB (`fitfeed_ai_tool_db`) via the **File System Access API** and reads files **live from disk** on page focus, manual **🔄 Refresh**, and every payload generation/share/download.
  - Shows per-file status badges (`● Live`, `🔐 Access needed`, `⚠︎ Unreadable`, `Session`) and a sticky status bar (`🟢 LIVE` / `🔴 OFFLINE`, latest logged date, and set count).
- **Recent Log Preview:** Browse live entries from linked files with date filtering and warmup/time/note details.
- **AI Coach Configuration:**
  - **Physical Profile:** Weight, Height, plus unlimited custom metric rows (`+ Add Physical Field`).
  - **Training Profile & Timeline:** `Data Start Date` (filters included logs), `Program Start Date`, `Workout Routine`, `Performance Goal`, and custom preference rows (`+ Add Training Preference`).
  - **Instructions:** Write custom AI directions or pick from 6 built-in presets (*Progressive Overload*, *Variety & New Exercises*, *Hypertrophy / Muscle Gain*, *Fat Loss & Definition*, *Endurance & Conditioning*, *Injury Rehab / Deload*).
- **Compiled JSON Payload:** Generates a structured JSON summary (`profile`, `parameters`, `instructions`, and `workoutLogs` with exact timings, `weightMode`, `rpe`, `isWarmup`, and `notes`) with one-click **📋 Share** (clipboard + Web Share API) and **📥 Download File**.

---

## 🚀 Getting Started

1. Clone or download this repository.
2. Open **`FitFeed.html`** in **Google Chrome** or **Microsoft Edge** (recommended for full **File System Access API** read/write file linking and live disk sync).
3. Add your body parts and exercises, log your sets, and save to a local `.json` file (`Ctrl+S` or Settings → 📁 File → **🔗 Link File**).
4. Open **`FitFeed Sheet.html`** to link multiple `.json` backups for multi-year analysis, filtering, and CSV/Master JSON merging.
5. Open **`FitFeed with AI.html`** to link your active `.json` log file and generate a live JSON context payload to paste or upload into your AI assistant.

---

## 🌐 Browser & Compatibility Notes

- **Chrome / Edge (Desktop & Android where supported):** Full support for persistent file handles, silent background auto-saving (`FitFeed`), and live disk re-reading (`FitFeed with AI`).
- **Firefox / Safari / Other Browsers:** Fully usable via standard file upload/download fallbacks (file links remain session-only and require re-linking after reload in `FitFeed with AI`, and manual download saving in `FitFeed`).
- **Privacy:** 100% client-side. All workout logs and settings remain strictly on your device in IndexedDB, `localStorage`, and your chosen local `.json` files.

---

## 👤 Author

**Adnaan Kelawala**
