# goods-room-manager
Offline-first 2D cold-storage &amp; warehouse grid manager in a single HTML file. Map room rows, columns &amp; crate stacks, track goods/batch notes, run gas/fumigation countdowns with group exposure %, log stock movements, archive emptied rooms, and export 300-DPI PNG room maps—saving directly to local JSON files.

# Goods Room Manager

An **offline-first, single-file warehouse & cold-storage room grid manager** built with vanilla HTML, CSS, and JavaScript. Visually map storage rooms as interactive 2D grids (horizontal rows × vertical columns × crate stack height), assign goods and batch notes to lines, track gas/fumigation countdown timers with per-group exposure percentages, log stock movements, archive emptied rooms, and export 300-DPI PNG layouts—with direct local `.json` file saving.

No installation, backend, or build step required—just open **`Goods Room Manager.html`** in a modern browser.

---

## ✨ Key Features

### 🏢 Multi-Room 2D Grid & Capacity Tracking
- **Multiple Rooms:** Add, switch, edit, and delete storage rooms inside a single `.json` ledger (deletion guarded by typing `DELETE`).
- **Custom Grid Dimensions:** Configure **Horizontal Lines (Rows `0–50`)**, **Vertical Lines (Cols `0–50`)**, and **Crates Stacked Per Line (`0–30`)** per room, with automatic warnings if shrinking a grid would remove occupied lines.
- **Live Capacity Stats:** Tracks **Room Lines Occupied** (with percentage progress bar) and **All Rooms Total** crates vs. maximum capacity.

### 🗺️ Interactive Room Grid, Selection Modes & Fullscreen
- **Color-Coded Cells:** Occupied lines are automatically color-coded by **Goods Name** and display coordinates (`R,C`), crate count, goods label, and a note indicator dot.
- **Three Interaction Modes:**
  - **`⬚` Drag Select:** Click and drag rectangular areas with smooth edge auto-scrolling (clicking an already-selected cell toggles it off).
  - **`⇄` Range Tap:** Tap a start corner and opposite corner to select a rectangular block—ideal for touch/mobile devices.
  - **`✋` Pan Mode:** Smooth scrolling/panning without accidental selection.
- **Zoom, Search & Quick Select:** Cycle size modes (`Fit`, `S`, `M`, `L`), fine-zoom (`−` / `+` / `Reset`), select `Occupied` / `Empty` / `All` lines, or search goods/notes (`🔍`) and click **SELECT** to select all matching lines at once.
- **Long-Press Line Details:** Long-press any grid cell for 1 second to pop up a quick info card (toggleable in Settings).
- **Fullscreen Workspace (`⛶`):** Expands the grid and inspector to full viewport with a **draggable split resizer** on desktop and a slide-up bottom sheet inspector on mobile.

### 🔒 Edit Lock, Auto-Lock & Undo/Redo
- **Safety Lock (`🔒` / `🔓`):** Grid selection and editing start locked by default to prevent accidental changes.
- **Configurable Auto-Lock:** Automatically re-locks **Assign Goods & Notes** after a chosen number of minutes of inactivity (default: `5` min) and on page refresh.
- **Undo / Redo:** Full 30-step undo/redo history (`Ctrl+Z` / `Ctrl+Y`).

### 📋 Goods & Notes Directory
- Inspect stored inventory grouped by **Notes** or **Goods**, scoped to **This Room** or **All Rooms**, with live search filtering.
- Automatically merges adjacent coordinates into compact ranges (e.g., `R1–R3·C2–C4`)—click any location chip to jump directly to that room and highlight those lines.

### 💨 Gas Spray / Fumigation Timer & Exposure Tracking
- **Countdown Timer & Presets:** Start a gas spray with an editable start timestamp, duration (`Days / Hours / Minutes`), optional treatment note, and reusable **Custom Gas Presets** (`+ Add`, rename, delete).
- **Live Badges & Ribbon:** Active countdowns appear directly on room chips and in a collapsible **Gas Sprayed** status ribbon with **Mark Free Now** (early stop logging).
- **Gas History Editor (`🕒`):** Edit start/end times, statuses (`Completed`, `Stopped Early`, `Reset / Replaced`, `Running`), or add manual past spray periods.
- **Automatic Exposure Calculation:** Calculates the exact percentage of each gas spray duration (`% spray time`) that each goods group was present in the room.

### 🧾 Stock Movement & Gas Group Log
- Automatically assigns a numbered group (`Group 1`, `Group 2`, …) whenever goods are placed, recording **ADDED** and **REMOVED** events with crate/line counts and editable timestamps.
- Filterable by `All`, `Added`, `Removed`, and `Gas`, with a guarded `CLEAR LOG` mode for removing individual group or gas cards.

### 📜 Room Empty History, Auto-Retention & Snapshot Viewer
- **Empty Room (`🧹`):** Archives the room's full grid, goods, notes, stock movements, and gas spray logs into **Room Empty History** and offers an instant `.json` snapshot export (`History_<Room>_<timestamp>.json`).
- **Auto-Delete Retention:** Optionally set a retention period in days (`0` = keep forever) to automatically purge expired room histories.
- **Snapshot Viewer:** Inspect auto-saved empty rooms or import external `.json` history/ledger files with an interactive read-only grid peek bar, gas spray log, stock movement timeline, and directory.

### 🖼️ 300-DPI PNG Room Map Export
- **Export Image:** Renders any active room grid or archived history snapshot as a high-resolution **300-DPI PNG** (with embedded `pHYs` DPI metadata) paired with a **Color-Matched Goods & Notes Details** legend below the map.

### 💾 Direct Local File Saving & Themes
- **File System Access API + IndexedDB:** Link a local `.json` file for silent **`Ctrl+S`** overwrites, with visual red/green left & right screen-edge save indicators (`UNSAVED` / `SAVED` / `UNCHANGED`) and automatic download/upload fallbacks on unsupported browsers.
- **Browser Session Autosave:** Optionally restore your active rooms and preferences automatically across refreshes.
- **Themes:** **Light**, **Dark**, and **Black** page themes.

---

## 🚀 Getting Started

1. Download **`Goods Room Manager.html`**.
2. Open it in **Google Chrome** or **Microsoft Edge** (recommended for direct local `.json` file linking via the File System Access API; works in Firefox/Safari with download/upload fallbacks).
3. Click **`✏️`** next to the room pill → **⚙️ Edit Room Grid** to set your room's rows, columns, and crate stack height.
4. Click **`🔒`** to unlock the grid, select lines, and assign goods, crate counts, and notes.
5. Press **`Ctrl+S`** (or click **💾 SAVE FILE**) to link and save your ledger to disk.

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Ctrl / Cmd + S` | Save / overwrite linked `.json` ledger file |
| `Ctrl / Cmd + Z` | Undo (when not typing in an input) |
| `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |
| `Esc` | Close open modals, settings panel, or exit Fullscreen |

---

## 🛠 Tech Stack

- **Frontend:** Vanilla HTML5, CSS3, JavaScript (ES6+)
- **Storage & File I/O:** File System Access API, IndexedDB, LocalStorage
- **Image Export:** `html2canvas` (v1.4.1) + custom PNG `pHYs` 300-DPI chunk encoder

---

## 👤 Author

**Adnaan Kelawala**
