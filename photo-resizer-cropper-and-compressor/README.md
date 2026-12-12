# photo-resizer-cropper-and-compressor
Privacy-first, single-file Photo Resizer, Ratio Cropper &amp; Compressor built with vanilla HTML5 Canvas &amp; JS. Crop with rule-of-thirds framing, zoom &amp; strict edge clamping, resize using 18+ presets with live file-size estimates, and compress to JPEG/WebP/PNG—100% client-side with zero uploads.

# Photo Resizer, Cropper & Compressor

A fast, **100% client-side, single-file** image editing utility built with pure HTML5 Canvas, CSS3, and vanilla JavaScript. Resize, ratio-crop, and compress photos directly in your browser—no servers, no dependencies, and zero image uploads.

---

## ✨ Key Features

### 📐 Resize & Compress (`Resize & Compress` Tab)
- **Live File Size Estimation:** Real-time output size calculation (`canvas.toBlob`) comparing your working image against the estimated output size and percentage reduction (`-X%`).
- **6 Quick App Presets:**
  - `⚡ 70% Drop (JPEG)` — 80% scale, 76% JPEG quality
  - `🪪 Passport / ID` — `600 × 600 px` (JPEG)
  - `📷 Instagram Square` — `1080 × 1080 px`
  - `📱 Story / Status` — `1080 × 1920 px` (9:16)
  - `🌐 Full HD JPEG` — `1920 px` max width (aspect-locked)
  - `🖨️ A4 Print (300 DPI)` — `2480 × 3508 px`
- **Two Resizing Modes:**
  - **Scale Ratio (%):** Smooth slider from `10%` to `100%`.
  - **Custom Target Resolution (px):** Manual `Width × Height` inputs with an optional **Maintain aspect ratio** toggle, plus **18 built-in resolution presets** across:
    - *Social Media & Web:* Insta Post, Reels/Story, Portrait 4:5, YouTube Cover, Twitter/X, FB Cover
    - *Standard Displays:* 4K UHD, 2K QHD, FHD 1080p, HD 720p, SVGA, VGA
    - *Prints & Compact:* A4 Document, A5 Print, Photo 4×6", Photo 5×7", Square Icon, Compact Web
  - Every resolution preset chip dynamically displays a **live estimated output file size** (`~KB / ~MB`) based on your current quality, format, and aspect-ratio setting.
- **Compression & Format Control:**
  - Quality slider (`10%–100%`) with High Compression / Optimized / High Quality indicators.
  - Export to **JPEG (`.jpg`)** *(default, with white background fill for transparent images)*, **WebP (`.webp`)**, or **PNG (`.png`)**.

---

### ✂️ Ratio Cropper Studio (`Crop in Ratio` Tab)
- **Aspect Ratio Presets:** `1:1`, `4:5`, `9:16`, `16:9`, `4:3`, `3:2`, `2:3`, and **Custom** target resolution (`Width × Height` px).
- **Interactive Framing Canvas:**
  - Enlarged crop viewport with a **rule-of-thirds grid overlay**.
  - Pan with mouse drag or touch gestures; zoom via slider, `−` / `+` buttons, or mouse scroll wheel.
  - **Strict Boundary Clamping:** Automatically keeps the image locked to the crop window edges so blank margins/borders never leak into your crop.
- **Exact vs. Native Cut Export:**
  - Check **Export at exact target resolution** to output at the exact preset/custom dimensions, or uncheck for a **Native Cut** using the raw source pixel dimensions.
- **Flexible Workflow:**
  - **Apply Crop:** Commits the cropped image to the workspace and switches straight to the **Resize & Compress** tab for further compression.
  - **Revert to Original:** Non-destructive reset back to the original uploaded image at any time.
  - **Save Cropped Image:** Directly downloads the cropped image at maximum quality (`1.0`) in its original format (`JPG`, `PNG`, or `WebP`).

---

## 🚀 Getting Started

1. Download or clone this repository (or save the `.html` file).
2. Open the `.html` file in any modern web browser (Chrome, Edge, Firefox, Safari, or mobile browsers).
3. Tap the upload zone to select an image and start cropping, resizing, or compressing.

---

## 🔒 Privacy & Tech Stack

- **100% Local Processing:** Uses the HTML5 `<canvas>` API (`imageSmoothingQuality = 'high'`) and `FileReader`—your photos never leave your device.
- **Zero Dependencies:** Pure HTML5, CSS3, and Vanilla JavaScript in a single portable file.

---

## 👤 Author

**Adnaan Kelawala**
