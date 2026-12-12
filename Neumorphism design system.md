# PDF TOOLKIT — Complete Project & Neumorphism UI Context

## 1. Project Overview
- **App Name:** `PDF TOOLKIT` (Studio / Neumorphic)
- **Author:** Adnaan Kelawala
- **Architecture:** Single-file, 100% client-side web application (HTML/CSS/JS). All PDF parsing, rendering, cropping, merging, and exporting happen locally inside the browser.
- **Core Libraries:**
  - `pdf.js` (`3.11.174`) — PDF parsing, thumbnail generation, canvas rendering, and high-DPI image export.
  - `pdf-lib` (`1.17.1`) — Lossless vector PDF cropping, page extraction, and multi-PDF merging.
- **Browser APIs Used:**
  - File System Access API (`showOpenFilePicker`, `showDirectoryPicker`) with fallback to `<input type="file">` and `<a download>`.
  - `IndexedDB` (`MMK_PDF_Tool_DB`) for persisting user-selected source and export folder handles.
  - `localStorage` for persisting theme (`light` / `black`), export format, scope, image type, DPI, quality, and directory persistence flags.

---

## 2. Implemented Features & User Flows

### A. Upload & Initial Page Selection
1. **Upload Methods:**
   - Click upload box, drag-and-drop PDF(s), or **Select From Folder** (`openPdfFromDirectory(false)`).
   - Supports single or multiple PDF files simultaneously.
2. **Import PDF Pages Modal (`#importPagesModal`):**
   - Triggered automatically whenever PDFs are uploaded.
   - **Option 1 — All Pages:** Imports every page from the uploaded PDF(s) immediately.
   - **Option 2 — Select Pages (Visual Picker):**
     - Thumbnail grid rendered lazily/sequentially in the background.
     - **Click** a thumbnail to toggle selection; **Shift + Click** to select/deselect a contiguous range.
     - **Live Range Input:** Type ranges like `1-3, 5, 8-10` and click **Apply Range** (stays synced bidirectionally with thumbnail clicks).
     - **Quick Select Buttons:** `All`, `None`, `Odd`, `Even`, `Invert`.

### B. Post-Upload Page Management & Merging
1. **Page Strip Bar (`#pageStripBar`):**
   - Displays clickable page pills (`P.1`, `P.2`, ...) with green status dots (`.crop-dot`) indicating which pages have active crops.
   - Always visible when a document is loaded, alongside `± Pages` and `+ Merge PDF` buttons.
2. **Manage Workspace Pages Modal (`#managePagesModal`):**
   - **Active Pages Section:** View thumbnails of all active pages in the workspace, click to jump to a page, reorder pages (`←` / `→`), or remove pages (`×`, keeping at least 1 page).
   - **Add Pages From Loaded PDF(s) Section:** Re-add previously skipped pages or duplicate any page from any already-loaded PDF into the workspace.
3. **Merge PDF (`+ Merge PDF`):**
   - Triggered from the page strip bar or inside the Manage Pages modal (`triggerMergeInput()`).
   - Opens the same **All Pages / Select Pages** modal in merge mode (`isMerge = true`) and appends the chosen pages to the existing workspace without disturbing existing crops.

### C. Precision Cropper & Canvas Stage
- **Tools:** Crop Mode (`crop`) and Pan Mode (`pan`), or hold `Space` / middle-mouse-click to pan temporarily.
- **Stage:** 4-way scrollable stage (`#viewportCard`) with auto-edge-scrolling when dragging crop handles near edges.
- **Zoom:** `Fit`, `50%–350%`, `+`/`-` buttons, or `Ctrl/Cmd + Mouse Wheel`.
- **Crop Overlay (`#cropOverlay`):**
  - 8 resize handles (`tl`, `tr`, `bl`, `br`, `t`, `b`, `l`, `r`), drag-to-move, rule-of-thirds grid, and floating dimension HUD (`W × H pt`).
  - Click without dragging creates a centered default crop box.
- **Crop Inspector (`#cropInspector`):**
  - Live point (`pt`) and pixel (`px @ DPI`) readouts.
  - Manual coordinate inputs (`X`, `Y`, `W`, `H` in points).
  - Aspect Ratio lock pills: `Free`, `1:1`, `4:3`, `16:9`, `A4`.
- **Crop Helpers & Shortcuts:**
  - Full Page (`F`), Auto-Detect Content Bounds (`D`), Undo (`Ctrl+Z`), Redo (`Ctrl+Y` / `Ctrl+Shift+Z`), Copy Crop, Paste Crop, Apply All, Clear All, Discard Crop (`Esc`).
  - **Live Crop Preview Modal (`#previewModal`):** Renders an isolated preview of the cropped output before exporting.

### D. Export Options
- **PDF Export (`saveCroppedPdf`):**
  - **Current Page:** Exports a 1-page PDF with `setCropBox` and `setMediaBox` applied.
  - **All Pages:** Packs all active `flattenedPages` (respecting selection, additions, removals, reordering, and merged PDFs) into a single combined PDF with each page's individual crop applied.
- **Image Export (`saveCroppedImage`):**
  - **Formats:** `PNG` (Lossless) or `JPG` (`1–100%` quality).
  - **Resolution:** `1–1200 DPI` (presets: `150`, `300`, `600`, `1200`).
  - **Scope:** Current Page or All Pages in `flattenedPages`.

---

## 3. Core JavaScript Data Structures
- `loadedDocs`: Array of `{ fileName, baseName, rawBytes, pdfDoc, numPages }`.
- `flattenedPages`: Array of `{ uid, docIndex, pageNumInDoc, globalIndex }`.
  - Every workspace page instance has a unique `uid` (`pg_1`, `pg_2`, ...), allowing safe reordering, removal, duplication, and merging.
- `pageCrops`: `Map<uid, { x, y, width, height }>` storing crop rectangles in unscaled PDF points (`72 pt = 1 inch`).
- `undoStack` / `redoStack`: Up to 30 `{ key: uid, crop }` snapshots.
- `pendingImportState`: Temporary state object managing the All Pages / Select Pages modal (`isMerge`, `docs`, `candidates`, `selectedSet`, `mode`, `lastClickedIdx`, `open`).

---

## 4. Neumorphism (Soft UI) Design System & Ruleset

Use these exact rules and tokens to give any other HTML page the identical Neumorphic UI.

### A. The Golden Rules
1. **Same Base Surface:** The page background, cards, panels, and buttons all share the **exact same matte background color**.
2. **No Pure Black (`#000000`) or Pure White (`#ffffff`) Surfaces:**
   - **Dark Neumorphism** uses `#1b1f27` so the darker bottom-right shadow (`#111419`) remains visible.
   - **Light Neumorphism** uses `#e6ecf5` so the brighter top-left highlight (`#ffffff`) remains visible.
3. **Depth via Opposing Shadows:** Every element is either **Extruded (Raised)** or **Recessed (Pressed)** using two opposing shadows:
   - **Top-left:** Light highlight (`-Xpx -Ypx`)
   - **Bottom-right:** Dark shadow (`+Xpx +Ypx`)

### B. Exact CSS Variables (Copy-Paste Tokens)
```css
/* =========================================
   DARK NEUMORPHISM (Default: body.theme-black)
   ========================================= */
:root, body.theme-black {
  --bg-page: #1b1f27;
  --card-bg: #1b1f27;
  --inner-card: #1b1f27;
  --elevated-bg: #1b1f27;
  --input-bg: #1b1f27;
  --btn-secondary-bg: #1b1f27;
  --canvas-stage: #15181f;

  /* Opposing Shadows */
  --neu-out: 9px 9px 18px #111419, -9px -9px 18px #252a35;
  --neu-out-sm: 4px 4px 9px #111419, -4px -4px 9px #252a35;
  --neu-in: inset 4px 4px 9px #111419, inset -4px -4px 9px #252a35;
  --neu-in-sm: inset 2px 2px 5px #111419, inset -2px -2px 5px #252a35;

  /* Subtle Edge Definition */
  --border-color: rgba(255, 255, 255, 0.04);
  --border-strong: rgba(255, 255, 255, 0.09);
  --border-dashed: rgba(255, 255, 255, 0.14);

  /* Typography & Accents */
  --text-page: #f1f5f9;
  --text-muted: #94a3b8;
  --text-sub: #64748b;
  --accent: #38bdf8;
  --accent-2: #818cf8;
  --accent-glow: rgba(56, 189, 248, 0.25);
  --accent-text: #030712;
  --success: #4ade80;
  --danger: #f87171;
}

/* =========================================
   LIGHT NEUMORPHISM (body.theme-light)
   ========================================= */
body.theme-light {
  --bg-page: #e6ecf5;
  --card-bg: #e6ecf5;
  --inner-card: #e6ecf5;
  --elevated-bg: #e6ecf5;
  --input-bg: #e6ecf5;
  --btn-secondary-bg: #e6ecf5;
  --canvas-stage: #dce3ee;

  /* Opposing Shadows */
  --neu-out: 9px 9px 18px #c3ccd9, -9px -9px 18px #ffffff;
  --neu-out-sm: 4px 4px 9px #c3ccd9, -4px -4px 9px #ffffff;
  --neu-in: inset 4px 4px 9px #c3ccd9, inset -4px -4px 9px #ffffff;
  --neu-in-sm: inset 2px 2px 5px #c3ccd9, inset -2px -2px 5px #ffffff;

  /* Subtle Edge Definition */
  --border-color: rgba(255, 255, 255, 0.45);
  --border-strong: rgba(15, 23, 42, 0.12);
  --border-dashed: rgba(15, 23, 42, 0.18);

  /* Typography & Accents */
  --text-page: #1e293b;
  --text-muted: #475569;
  --text-sub: #64748b;
  --accent: #0284c7;
  --accent-2: #4f46e5;
  --accent-glow: rgba(2, 132, 199, 0.22);
  --accent-text: #ffffff;
  --success: #16a34a;
  --danger: #dc2626;
}
```

### C. Component Surface Mapping
| Element Type | Shadow Token | Usage Rule |
| :--- | :--- | :--- |
| **Main App Shell & Modals** | `--neu-out` | Large outer soft shadow lifts the container off the background. |
| **Cards, Panels & Toolbars** | `--neu-out-sm` | Medium raised shadow separates sections cleanly. |
| **Buttons, Chips & Thumbnails** | `--neu-out-sm` | Raised by default to signal clickability. |
| **Inputs & Number Fields** | `--neu-in-sm` | Sunken into the surface (`border: none`) to signal text entry. |
| **Toggle / Segment Tracks** | `--neu-in` or `--neu-in-sm` | Outer track is pressed in; the **active button** pops out with `--neu-out-sm` + `--accent` text. |
| **Stages, Dropzones & Progress Tracks** | `--neu-in` | Large recessed wells (`--canvas-stage` slightly darker than `--bg-page`). |
| **Status / Info Boxes** | `--neu-in-sm` | Softly sunken read-only areas. |

### D. Interactive State Rules
1. **Hover:** `transform: translateY(-1px); color: var(--accent);`
2. **Click (`:active`):** Flip from `--neu-out-sm` to `--neu-in-sm` and apply `transform: scale(0.97);` for a physical push-button feel.
3. **Selected Card / Page Pill (`.active` / `.selected`):** Switch from `--neu-out-sm` to `--neu-in` (or `--neu-in-sm`) with `border-color: var(--accent)` or `color: var(--accent)`.
4. **Disabled (`:disabled`):** `opacity: 0.35; cursor: not-allowed; box-shadow: none;` (flattens into the background).
5. **Primary CTA Exception:** The main Export / Submit button uses a vibrant gradient (`linear-gradient(135deg, #22c55e, #15803d)` or `var(--accent)` to `var(--accent-2)`) with white text and `--neu-out-sm`.

### E. Border Radius & Spacing Rules
- **Main Shell / Modals:** `24px–28px`
- **Cards / Panels / Stage:** `16px–20px`
- **Buttons / Inputs / Tabs:** `10px–12px`
- **Badges / Preset Chips:** `99px` (pill)
- **Sibling Gap:** Maintain `8px–12px` gap between adjacent raised buttons so outer shadows do not collide.

### F. Reusable Starter CSS Classes
```css
.neu-shell {
  background: var(--card-bg);
  border: 1px solid var(--border-color);
  border-radius: 28px;
  padding: 24px;
  box-shadow: var(--neu-out);
}

.neu-card {
  background: var(--inner-card);
  border: 1px solid var(--border-color);
  border-radius: 18px;
  padding: 16px;
  box-shadow: var(--neu-out-sm);
}

.neu-well {
  background: var(--inner-card);
  border: 1px solid var(--border-color);
  border-radius: 16px;
  padding: 14px;
  box-shadow: var(--neu-in);
}

.neu-btn {
  background: var(--btn-secondary-bg);
  color: var(--text-page);
  border: 1px solid var(--border-color);
  border-radius: 11px;
  padding: 10px 14px;
  font-weight: 700;
  cursor: pointer;
  box-shadow: var(--neu-out-sm);
  transition: all 0.15s ease;
}
.neu-btn:hover:not(:disabled) { color: var(--accent); transform: translateY(-1px); }
.neu-btn:active:not(:disabled) { box-shadow: var(--neu-in-sm); transform: scale(0.97); }
.neu-btn:disabled { opacity: 0.35; cursor: not-allowed; box-shadow: none; }

.neu-input {
  background: var(--input-bg);
  color: var(--text-page);
  border: none;
  border-radius: 10px;
  padding: 9px 12px;
  outline: none;
  box-shadow: var(--neu-in-sm);
}

.neu-toggle-track {
  display: inline-flex;
  background: var(--elevated-bg);
  box-shadow: var(--neu-in-sm);
  border-radius: 12px;
  padding: 4px;
  gap: 4px;
}
.neu-toggle-btn {
  border: none;
  border-radius: 9px;
  padding: 8px 12px;
  background: transparent;
  color: var(--text-muted);
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}
.neu-toggle-btn.active {
  background: var(--elevated-bg);
  color: var(--accent);
  box-shadow: var(--neu-out-sm);
}
```

---

## 5. Optional Alternative: Glassmorphism Tokens (For Comparison)
If you ever decide to switch a page to **Glassmorphism** instead of Neumorphism, swap the root tokens to:
```css
body.theme-glass {
  --bg-page: radial-gradient(circle at 15% 20%, #38bdf8 0%, transparent 45%),
             radial-gradient(circle at 85% 80%, #818cf8 0%, transparent 45%),
             #0f172a;
  --surface: rgba(255, 255, 255, 0.10);
  --border: 1px solid rgba(255, 255, 255, 0.22);
  --blur: 18px;
  --shadow-out: 0 20px 50px rgba(0, 0, 0, 0.35);
  --shadow-in: inset 0 1px 0 rgba(255, 255, 255, 0.25);
}
```
And apply `backdrop-filter: blur(var(--blur)); -webkit-backdrop-filter: blur(var(--blur));` to `.neu-shell` and `.neu-card`.