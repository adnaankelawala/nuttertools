# oweflow
Offline-first, single-file group expense &amp; split-settlement tracker built with vanilla HTML, CSS, and JS. Split transactions across multiple creditors &amp; debtors, calculate net "Who Owes Whom" balances, tag/filter by events, save directly to local JSON files, and export A4 PDF or high-res JPG statement slips.

# Owe Flow

**Owe Flow** is an offline-first, single-file group expense and debt-settlement tracker built with pure HTML, CSS, and JavaScript. Designed to answer *"Who owes whom, and how much?"* across trips, shared houses, or group events, it runs completely in your browser with zero servers or build tools required.

---

## ✨ Key Features

### 💸 Multi-Party Transaction & Auto-Split Entry
- Manage a reusable **Parties** list and select **multiple Creditors** (*paid / is owed*) and **multiple Debtors** (*owes / received*) in a single entry.
- Automatically calculates equal splits across all selected `Creditor × Debtor` pairs (automatically skipping self-pairs) and labels split entries.
- Tag transactions with an optional **Event / Group** (with autocomplete suggestions and **Recent** quick-pick chips), plus an editable top-level **Record / Event Title**.

### 📊 Live Balances & Pairwise Settlements
- **Summary Strip:** Tracks total **Outstanding** balance, **Open Settlements**, and **People Involved**.
- **People Overview:** Displays each person's net position (`+` receivable / `−` payable / `0 ✓` settled) with proportional visual bars.
- **Who Owes Whom:** Automatically nets out back-and-forth transactions between every pair of people into clear **Open** (`Debtor owes Creditor`) and **All Square** cards.

### 🧾 Filterable Transaction Ledger & Inline Editing
- Search by person, description, or event; filter by **Date Range** (`From` / `To`) and **Event** (including *Uncategorized*); and sort by Entry Order, Event/Group, Date, or Amount.
- Displays per-transaction **Pair Balance** status and **Running Total** in both a desktop table and a responsive mobile card layout.
- Toggleable **Edit / Delete Mode** (`✏️`) to modify any recorded entry's date, amount, creditor, debtor, description, or event tag.
- **Undo / Redo** (`Ctrl+Z` / `Ctrl+Y`) and browser **Drafts** manager.

### 📄 Printable & Shareable Statement Slip
- Live-scaled **Statement Slip** summarizing **Net Position by Person**, **Who Owes Whom**, **Transaction History** (automatically grouped by Event when sorted by *Event / Group*), and **Total Logged Volume**.
- **Download Image:** Exports a high-resolution (`3×` scale) `.jpg` image using `html2canvas`.
- **PDF (A4):** Clean, print-formatted A4 PDF export via `Ctrl+P` or the **PDF (A4)** button.

### 💾 Direct Local File Saving (No Backend Needed)
- Uses the **File System Access API** + **IndexedDB** (`OweFlowHandlesDB`) to link directly to your local `.json` file for silent `Ctrl+S` overwrites (with a `Grant Permission` / `Re-link File` prompt when needed, plus automatic download/upload fallbacks on unsupported browsers).
- Visual save-state border indicators and status badge (`UNCHANGED`, `UNSAVED`, `SAVED`).

---

## 🚀 Getting Started

1. Download or clone this repository.
2. Open **`Owe Flow.html`** in any modern browser (**Google Chrome** or **Microsoft Edge** recommended for direct `.json` file linking via the File System Access API).
3. Click **Manage / Add** to add people, record transactions, and press **`Ctrl+S`** to save your ledger to a `.json` file.

---

## ⌨️ Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Ctrl / Cmd + S` | Save to linked `.json` file (or download) |
| `Ctrl / Cmd + P` | Print / Save Statement Slip as A4 PDF |
| `Ctrl / Cmd + Z` | Undo last transaction change |
| `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |

---

## 🛠 Tech Stack

- **Frontend:** Vanilla HTML5, CSS3, JavaScript (ES6+)
- **Storage & File I/O:** `localStorage`, IndexedDB, File System Access API
- **Export:** `html2canvas` (JPG slip export), CSS `@media print` (A4 PDF)

---

## 👤 Author

**Adnaan Kelawala**
