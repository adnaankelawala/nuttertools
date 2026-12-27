# NutterTools

Free browser tools for files, business records and everyday tasks. There is no sign-up and no build step: each tool is a plain HTML file that does its work on your device.

**Live site:** [nuttertools.adnaankelawala.com](https://nuttertools.adnaankelawala.com)

## Tools

### Files and media

| Tool | What it does |
| :--- | :--- |
| [PDF Toolkit](pdftoolkit/pdftoolkit.html) | Import and merge PDFs, pick and reorder pages, crop, and export as PDF, PNG or JPG. |
| [Photo Resizer, Cropper & Compressor](photo-resizer-cropper-and-compressor/README.md) | Crop by ratio, resize with presets, and compress to JPEG, WebP or PNG. |
| [Video Compressor](video-compressor/README.md) | Shrink videos by percentage, target size, platform limit, resolution, FPS or bitrate. |
| [Media Cutter & Audio Extractor](media-cutter-and-audio-extractor/README.md) | Trim, split, change speed, and pull audio out of video. |
| [QR Code Generator](qr-code-generator/README.md) | 13 QR types, including UPI, WhatsApp, Wi-Fi, vCard and calendar events. |

### Business and money

| Tool | What it does |
| :--- | :--- |
| [FinanceDesk](financedesk/README.md) | Sales invoices, purchase bills, presets, payment processing, batch export and insights. |
| [LedgerBook](ledgerbook/README.md) | Debit and credit ledgers, printable statements, folder-wide analysis and due reminders. |
| [Payroll](payroll/README.md) | Salary ledgers with carry-forward balances and loans, payslips in English, Hindi and Gujarati. |
| [Currency Counter](currency-counter/README.md) | Indian Rupee cash counter, plus a generator for counters in other currencies. |
| [Owe Flow](oweflow/README.md) | Group expenses split across payers and debtors, showing who owes whom. |
| [MotoDesk](motodesk/README.md) | Vehicle deal ledger with profit and loss, RC transfers and overdue payment monitoring. |

### Operations and life

| Tool | What it does |
| :--- | :--- |
| [Goods Room Manager](goods-room-manager/README.md) | Storage room grid maps, stock movements and fumigation countdowns. |
| [RemindBook](remindbook/README.md) | Reminder cards, a multi-file dashboard, email digests and Google Calendar sync. |
| [FitFeed](fitfeed/README.md) | Workout logging, log analysis, and a training data export for AI coaching. |
| [Tester Tracker](tester-tracker/README.md) | Daily app testing streaks, campaign progress, linked JSON backups and WhatsApp reminders. |

Each tool folder has its own README with full features and keyboard shortcuts, except `pdftoolkit`.

## Running it

Clone the repository:

```powershell
git clone https://github.com/adnaankelawala/nuttertools.git
```

Then open `index.html` in a browser. There is nothing to install.

## Good to know

- **Internet:** some tools load libraries from cdnjs (`html2canvas`, `pdf.js`, `pdf-lib`, `qrcodejs`), so those features need a connection unless the browser already has the files cached.
- **Saving files:** several tools use the File System Access API to save straight to your own files and folders. Chrome and Edge support it best.
- **Your data:** records stay in your browser and local files. The optional email and calendar reminders in LedgerBook and RemindBook run through a Google Apps Script that you deploy yourself.

## Project structure

```text
nuttertools/
├── index.html                  Home page linking to every tool
├── nt-ui.js                    Shared header, theme and layout styles
├── favicon.svg
├── wrangler.jsonc              Cloudflare deployment config
├── .assetsignore               Files left out of the deployment
├── Neumorphism design system.md    PDF Toolkit features and UI design notes
└── <tool-name>/                HTML pages, favicon and README for each tool
```

## Shared UI

Every tool page loads [`nt-ui.js`](nt-ui.js), which adds:

- a "← NutterTools" link back to the home page
- a light / black theme switch, remembered in the browser and initially following the system setting
- common button, card and page width styles, including a compact layout for phones

When adding a tool, put it in its own folder, include `../nt-ui.js` at the end of the page body, and add a card for it in `index.html`.

## Deployment

The repository root is served as static assets on Cloudflare, configured in [`wrangler.jsonc`](wrangler.jsonc):

```powershell
npx wrangler deploy
```

## Author

Adnaan Kelawala
