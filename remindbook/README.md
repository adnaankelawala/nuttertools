# remindbook
Local-first card &amp; smart reminder manager with Google Apps Script consolidated daily email digests, Google Calendar sync, and a multi-file DueHub dashboard.

# RemindBook Suite

**RemindBook** is a local-first, zero-backend **card & smart reminder manager** built with vanilla HTML, CSS, and JavaScript. Organize reminders inside customizable cards, save directly to local `.json` files from your browser, manage schedules across multiple files using **Remind DueHub**, and sync automated **Google Calendar events** plus **one consolidated daily HTML email digest** through your own Google Apps Script deployment.

No build steps, frameworks, or servers are required—open the `.html` files directly in any modern browser.

---

## 📦 What's Included

| File | Role |
| :--- | :--- |
| **`RemindBook.html`** | Core local-first card & reminder app for creating cards, custom card details, reminder rows, tracking rules, and direct local `.json` file saving/syncing. |
| **`Remind Duehub.html`** | Multi-file Google Apps Script DueHub dashboard for viewing all scheduled cards/rows, linking local folders/files, fixing sync mismatches, bulk-editing/deleting, and migrating connections. |
| **`Google Appscript Code.java`** | Google Apps Script backend (`Code.gs`) powering the `RemindBook` Google Calendar integration, consolidated multi-file daily email digests, and DueHub batch APIs. |

---

## ✨ Key Features

### 1. `RemindBook.html` — Card & Reminder Workspace
- **Card-Based Organization:** Group related reminders into **Cards** (e.g., *Vehicle Documents*, *Home Utilities*, *Renewals*) inside a single `.json` file, complete with overdue/due-today/pending dot indicators.
- **Flexible Card Ordering:** Switch cards from the scrollable bar, reorder via **drag-and-drop**, use the quick **Swap** bar (`First`, `Left`, `Right`, `Last`), or open the **Arrange** modal. Also supports **Merge Import** to combine cards from another `.json` file.
- **Custom Card Details:** Add a card note/tag plus unlimited repeatable **Additional Details** (`Heading` + `Info`, e.g., *Reg No*, *Policy Holder*, *Consumer No*)—automatically included in reminder emails and calendar events.
- **Multi-Row Reminders & Tracking:**
  - Add unlimited reminder rows per card with **Header**, **Description**, and **Reminding Date**, plus instant search and live stats (`Reminders`, `Due Soon ≤7d`, `Overdue`, `Synced`).
  - Card-level tracking controls: pick **Email**, **Calendar**, or **Both**, set **Calendar Time**, and customize **⚙ Rules** (`Before` days quick chips `1d–7d` or custom, `After` days, `Email on Reminding Date`, and `Auto-stop tracking after reminding date`).
  - **Live Match Check:** Compares local card/row state directly against Google Apps Script (including orphaned deleted rows) and highlights mismatches.
- **Direct Local File Saving:** Uses the **File System Access API** + **IndexedDB** (`RemindBookHandlesDB`) for silent `Ctrl+S` overwrites (`Grant Permission` / `Link File`), auto-syncing pending Google changes on save, visual unsaved/saved side-border indicators, and guarded file deletion (`DELETE` confirmation).
- **Undo / Redo & Drafts:** Full undo/redo stack (`Ctrl+Z` / `Ctrl+Y`) and browser-stored **Drafts**.

---

### 2. `Remind Duehub.html` — Multi-File Due Manager & Migration Hub
- **Apps Script Inventory & Summary:** Fetches all scheduled records (`listRecords`) from Apps Script and renders a File → Cards → Reminders summary with clickable jump-to-card navigation and live alert counters.
- **Folder & Multi-File Linking:** Import an entire local folder (`showDirectoryPicker`) or multiple RemindBook `.json` files (`showOpenFilePicker`, with read-only fallback for unsupported browsers) and automatically match cards by ID.
- **Mismatch Detection & Push Sync:** Flags discrepancies between local `.json` files and Apps Script (card name/note/details, row headers/descriptions/dates, channels, or rules) and lets you push single cards, filtered cards, or all mismatched cards (`File → Script`).
- **Safety Lock Guard:** Starts **Locked** so only linked, writable local files can be modified or deleted—keeping your disk files and Apps Script aligned. Unlocking unlinked records requires typing `CONFIRM`.
- **Card-Wise Editing & Scoped Deletion:**
  - Edit card-level tracking channels, calendar time, rules, and individual row dates in one modal—updating both Apps Script and the linked `.json` file on disk.
  - Delete individual rows, entire cards, or filtered results with selectable scope (**Both**, **Email Only**, or **Calendar Only**) guarded by typing `DELETE`.
- **Local-Files Connection Migration:** Upload local RemindBook `.json` files (and optional `RemindBook_Google_Connection.json` files), test a new Apps Script URL/Email/PIN, and type `MIGRATE` to batch-resync all tracked dues directly from local files while updating sync hashes and connection files on disk.

---

### 3. `Google Appscript Code.java` — Google Apps Script Backend
- **PIN-Protected API (`doGet` / `doPost`):** Secured via `SECRET_KEY`, supporting `test`, `syncEmail`, `syncCalendar`, `listRecords`, `saveReminderRecords` (batch save), and `deleteReminderRecords` (single, card, or bulk delete).
- **Dedicated `RemindBook` Google Calendar:** Automatically creates and maintains a separate `RemindBook` calendar with 30-minute timed events (`[Reminder] <Header> — <Card Name>`), card details in the description, and popup reminders at event time + configured `beforeDays` (plus legacy default-calendar cleanup).
- **Consolidated Daily Email Digest:** `dailyDueReminderCheck()` combines **all triggered reminders across all files, cards, and rows** into **one clean HTML digest email per recipient** with urgency badges (`Overdue`, `Due Today`, `Upcoming`), file sections, color-themed cards, and a same-day guard (`lastSentDate`) to prevent duplicate emails.

---

## 🚀 Getting Started

### Local Offline Setup
1. Clone or download this repository.
2. Open **`RemindBook.html`** in **Google Chrome** or **Microsoft Edge** (recommended for full **File System Access API** read/write file & folder linking).
3. Create cards, add details and reminders, and press **`Ctrl+S`** to link and save your `.json` file.

### Optional: Google Apps Script Setup (Email Digest & Calendar Sync)
1. Go to [script.google.com](https://script.google.com/) and create a **New Project**.
2. Open `Code.gs` and paste the contents of **`Google Appscript Code.java`**.
3. Update `SECRET_KEY` at the top of the file to your own private PIN/password and save (`Ctrl+S`).
4. Click **Deploy → New deployment → Select type: Web app**:
   - **Execute as:** `Me`
   - **Who has access:** `Anyone`
5. Copy the generated **Web App URL** (ending in `/exec`).
6. Configure the daily email trigger:
   - Open **Triggers** (clock icon) → **Add Trigger** → Function: `dailyDueReminderCheck`, Event source: `Time-driven`, Type: `Day timer` (or run `setCustomDailyTrigger(9, 0)` once from the script editor).
   - Authorize Gmail and Google Calendar permissions when prompted.
7. Open **`RemindBook.html`** (⚙️ button in *Reminders & Tracking*) or **`Remind Duehub.html`** (⚙️ button in the header), enter your **Email**, **Secret Key / PIN**, and **Web App URL**, and click **Test Connection**.
   - Connection settings are saved in browser `localStorage` (`remindbook_google_cfg_v1`) and shared between `RemindBook` and `Remind Duehub`, or can be exported/imported via `RemindBook_Google_Connection.json`.

---

## ⌨️ Keyboard Shortcuts (`RemindBook.html`)

| Shortcut | Action |
| :--- | :--- |
| `Ctrl / Cmd + S` | Save linked `.json` file & auto-sync pending Google reminders |
| `Ctrl / Cmd + Z` | Undo |
| `Ctrl / Cmd + Y` / `Ctrl + Shift + Z` | Redo |

---

## 🌐 Browser & Compatibility Notes
- **Chrome / Edge (Desktop):** Full support for direct file/folder read-write linking (`showOpenFilePicker`, `showSaveFilePicker`, `showDirectoryPicker`).
- **Firefox / Safari / Mobile Browsers:** Supported via standard file upload/download fallbacks (folder/file linking in `Remind Duehub.html` operates in read-only mode without File System Access write handles).
- **Offline Usage:** Core card & reminder management works completely offline; Google Fonts load from CDN when online, and Google sync requires internet access.

---

## 👤 Author

**Adnaan Kelawala**
