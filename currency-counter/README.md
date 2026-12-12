# currency-counter
Offline-first Cash Denomination Counter &amp; Custom Counter Generator in vanilla HTML/JS. Includes an Indian Rupee (₹) counter in English, Hindi &amp; Gujarati with Bundle Mode, Deal Slip JPG/PDF/B&amp;W/WhatsApp export &amp; local JSON save, plus a visual Generator to build standalone counters for any currency.

# Currency Counter

An **offline-first, single-file Cash Denomination Counter & Generator** built with vanilla HTML, CSS, and JavaScript. Count notes and coins quickly, track *Received* vs *Paid Out* cash, deduct returned amounts, generate printable multi-page PDF/JPG deal slips, save records directly to local `.json` files, or build a custom counter for **any currency** in seconds.

No build tools, frameworks, or servers are required—just open the `.html` files directly in any modern browser.

---

## 📦 What's Included

| File | Description |
| :--- | :--- |
| **`Indian Currency Counter.html`** | Ready-to-use Indian Rupee (`₹`) denomination counter featuring **English, Hindi (`हिंदी`), and Gujarati (`ગુજરાતી`)** UI & slip languages, Indian numbering (`Lakh` / `Crore`), Bundle Mode (`×100`), and full deal-slip export. |
| **`Currency Counter Generator.html`** | Visual builder with a live interactive preview (`<iframe>`) that generates and downloads a standalone, single-file HTML currency counter for **any currency symbol, word, and denomination list**. |

---

## ✨ Key Features

### 💵 `Indian Currency Counter.html`
- **Pre-configured Indian Denominations:** `₹500`, `₹200`, `₹100 (New)`, `₹100 (Old)`, `₹50 (New)`, `₹50 (Old)`, `₹20`, `₹10`, `₹5`, `₹2`, and `₹1`, with `Enter`-key navigation across fields.
- **Trilingual Interface & Slips (Independent Settings):** Switch the **Page Language** and **Slip Language** independently between **English**, **Hindi (`हिंदी`)**, and **Gujarati (`ગુજરાતી`)**—complete with localized numerals, denomination labels, and amount-in-words (*Crore / Lakh / Thousand / Hundred*).
- **Bundle Mode (`×100`):** Toggle Bundle Mode in Settings to count bundles of 100 notes (`1 = 100 notes`).
- **Transaction Type & Returned Deductions:**
  - Tag transactions as **Received (`↓`)**, **Paid Out (`↑`)**, or **General Memo**.
  - Enter a **Returned** amount to automatically compute and display **Total**, **Returned**, and **Net Total** (both in figures and in words).
- **Sticky Summary Bar:** Persistent top bar displaying transaction type, Gross Total, Returned amount, and Net Total as you scroll.
- **Live Deal Slip Preview & Multi-Format Export:**
  - Add **Party Name**, **Subheading**, **Business Name**, and a cursive **Authorised Signatory** (`Caveat` font).
  - Customize slip **Theme** (`Light`, `Dark`, `Black`), **Width / Height (px)** with dimension limit hints, **Font Zoom**, and optional **Slip Border**.
  - Built-in paper presets (**Default**, **A4**, **Letter**, **A5**, **A3**) plus **Custom Presets** (create, rename, and delete).
  - Automatic **multi-page PDF pagination** and compact/tiny density layouts for narrow slips.
  - Export or share as **JPG Image** (via `html2canvas`), **PDF**, **Print B/W**, or pre-formatted **WhatsApp / Web Share Message**.
- **Local JSON File Linking & Drafts:**
  - Uses the **File System Access API** + **IndexedDB** to link and overwrite local `.json` files directly (`Ctrl+S`), with automatic download/upload fallbacks for unsupported browsers and visual `UNCHANGED` / `UNSAVED` / `SAVED` badges.
  - Built-in **Saved Drafts** manager stored in `localStorage`.
- **UI Customization:** Switch between **Light**, **Dark**, and **Black** themes and **Screen Size** widths (`Auto`, `650px`, `900px`, `1100px`, `1300px`, `1600px`).

---

### 🛠️ `Currency Counter Generator.html`
- **Custom Currency Setup:** Define any **Currency Symbol** (e.g., `₹`, `$`, `€`, `£`, `¥`) and **Currency Word** for amount-in-words (e.g., `Rupees`, `Dollars`, `Euros`).
- **Denomination Row Builder:** Add, remove, clear, and reorder (`↑` / `↓`) custom denomination labels and numeric values.
- **Live Interactive Preview:** Test your custom counter in real time inside the embedded preview frame as you edit rows.
- **One-Click Standalone Export:** Download a self-contained `.html` file (`currency-counter.html` or any custom filename) that includes Bundle Mode, Received/Paid Out toggles, Returned deductions, Business Details, Saved Drafts, JSON Import/Overwrite, Live Deal Slip Preview, Custom Page Presets, Multi-page PDF, JPG export, and Share options.
- **Generator Settings:** Includes Light / Dark / Black themes and responsive Screen Size presets.

---

## 🚀 Getting Started

1. Clone or download this repository.
2. **For Indian Rupee (`₹`) counting:** Open **`Indian Currency Counter.html`** in any modern browser (Chrome or Edge recommended for direct `.json` file overwrite via File System Access API).
3. **For any other currency / custom denominations:** Open **`Currency Counter Generator.html`**, enter your currency symbol, currency word, and denomination rows, preview it live, and click **⬇ Download HTML** to export your standalone counter.

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Enter` *(inside count fields)* | Jump to the next denomination row (and then to Returned / Business Name) |
| `Ctrl / Cmd + S` | Save / overwrite linked `.json` file |
| `Ctrl / Cmd + P` | Print / Save Deal Slip as PDF |

---

## 🌐 Browser & Offline Notes

- **Offline Usage:** All counting, calculations, amount-in-words, drafts, local JSON file saving, and PDF printing work completely offline.
- **Online Dependencies (CDN):** Image export (`html2canvas` from `cdnjs.cloudflare.com`) and the cursive signature font (`Caveat` from `fonts.googleapis.com`) require an internet connection when loading the page.
- **Direct File Overwrite:** Supported on Chromium desktop browsers (Chrome / Edge) via the File System Access API; other browsers automatically fall back to standard JSON file download/upload.

---

## 👤 Author

**Adnaan Kelawala**
