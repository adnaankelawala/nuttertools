# qr-code-generator
Single-file, offline-capable QR Code Generator in vanilla HTML/CSS/JS. Supports 13 QR types including UPI payments (with amount chips), WhatsApp, Wi-Fi, vCard, Calendar Events, GPS/Maps, SMS, Calls, Email &amp; URLs—with Light/Dark/OLED Black themes, auto-save, and 640px PNG download, copy, and share.

# QR Code Generator (QR Code Studio)

A fast, single-file, client-side **QR Code Generator** built with vanilla HTML, CSS, and JavaScript using `qrcodejs`. Generate crisp QR codes for 13 different data formats—including **UPI payments**, **WhatsApp messages**, **Wi-Fi credentials**, **vCards**, and **Calendar events**—with automatic browser saving and high-resolution PNG export.

---

## ✨ Features

### 📌 13 Supported QR Data Types
- **UPI Payment** (`upi://pay`) — VPA/UPI ID, payee name, optional amount, and quick-fill amount chips (`₹100`, `₹200`, `₹500`, `₹1000`).
- **WhatsApp Direct Message** (`wa.me`) — Country-coded phone number + prefilled message.
- **Direct Phone Call** (`tel:`) — One-tap dialing QR.
- **SMS Message** (`smsto:`) — Recipient number + default message body.
- **Calendar Event** (`VEVENT`) — Title, start & end date/time, location, and description.
- **Location (Coordinates / GPS)** (`geo:`) — Latitude & longitude.
- **Location (Google Maps Link)** — Search by place name or coordinates.
- **Web Link (URL)** — Standard destination URL.
- **Wi-Fi Network** (`WIFI:`) — SSID, password, and security type (`WPA/WPA2`, `WEP`, or `Open`).
- **Contact Card (vCard 3.0)** — Full name, phone number, and email.
- **Email Address** (`mailto:`) — Recipient, subject, and body.
- **Plain Text** — Arbitrary notes or text.
- **Image Direct Link** — Hosted image URL.

### 🖼️ High-Resolution Output & Actions
- Live preview of the rendered QR code and the exact generated payload string.
- Renders a crisp **`640×640` PNG** (with white quiet-zone padding and sharp pixel scaling) for:
  - **Download** (`QR_<timestamp>.png`)
  - **Share** (native Web Share API with PNG file attachment)
  - **Copy Image** (copies PNG directly to clipboard)

### 🎨 UI, Themes & Persistence
- **3 Themes:** **Dark** (default), **Light**, and **Pure Black (OLED)** via the top-right theme selector.
- **Auto-Save:** Automatically saves all form inputs and selected QR type in `localStorage` and re-generates the QR code on page reload.
- **Split Reset Controls:** **Reset Page** (clears only the active QR type's inputs) or **Reset All** (clears all saved inputs across every QR type).

---

## 🚀 Getting Started

1. Download or clone `QR Code Generator.html`.
2. Open `QR Code Generator.html` directly in any modern browser.
3. Choose a **QR Data Type**, fill in the fields, and click **Generate**.

> **Note:** `qrcodejs` is loaded via CDN (`cdnjs.cloudflare.com`). Native **Share** and **Copy Image** require a browser that supports the Web Share / Async Clipboard APIs (typically over `https://` or `localhost`).

---

## 🛠 Tech Stack

- **Frontend:** Vanilla HTML5, CSS3, JavaScript (ES6+)
- **QR Rendering:** [QRCode.js](https://cdnjs.cloudflare.com/ajax/libs/qrcodejs/1.0.0/qrcode.min.js) (`v1.0.0`)
- **Storage & Export:** `localStorage`, HTML5 Canvas (`640×640` PNG), Clipboard API, Web Share API

---

## 👤 Author

**Adnaan Kelawala**
