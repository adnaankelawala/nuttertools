# video-compressor
100% client-side, single-file Video Resizer &amp; Compressor built with HTML5 Canvas, Web Audio API &amp; MediaRecorder. Compress videos by percentage drop (5–95%), exact target MB, platform limits (WhatsApp/Discord/Email/Telegram), or custom resolution, FPS, and bitrate—with live size estimates and zero uploads.

# Video Resizer & Compressor

A **100% client-side, single-file video resizer and compressor** built with pure HTML5 Canvas, Web Audio API, the `MediaRecorder` API, and vanilla JavaScript. Resize and compress videos directly inside your browser with zero external libraries and zero server uploads.

---

## ✨ Key Features

### 📊 Live Video Inspection & Size Estimation
- Displays source **file size**, **resolution (`W × H px`)**, **estimated source bitrate (`kbps`)**, and **duration**.
- Live **Estimated Output** readout with a percentage change badge (`-X%` / `+X%`) updated in real time as you adjust settings.
- Built-in `<video>` preview player before encoding.

### ⚡ Three Targeted Preset Modules (with Live Estimates)
1. **📊 Percent Drop Presets:**
   - **Light Clean (`-30%`)** · **Balanced Half (`-50%`)** · **High Savings (`-70%`)** · **Extreme Tiny (`-85%`)**
2. **💬 Platform & Sharing Limits:**
   - **WhatsApp (`16 MB`)** · **Discord / Mail (`25 MB`)** · **Email Quick (`10 MB`)** · **Telegram Web (`50 MB`)**
   *(Automatically targets 65% of source size if your video is already smaller than the platform limit.)*
3. **🎬 Resolution & Refresh Presets:**
   - **144p Micro (`15 FPS`)** · **360p Data Saver (`24 FPS`)** · **720p HD Balanced (`30 FPS`)** · **1080p Smooth (`60 FPS`)**

### 🎛️ Granular Encoding Controls
- **Size Reduction Scale (`5%–95%`):** One slider to target a percentage of the original file size, automatically computing the required video bitrate and resolution.
- **Exact Target Size (MB):** Type a custom target size in MB with **Auto Scale** (matches resolution to bitrate) or **Keep Res** mode.
- **Resolution Max Dimension:** `144p`, `240p`, `360p`, `480p`, `720p`, `1080p`, `1440p (2K QHD)`, `2160p (4K UHD)`, or `Original Resolution` (automatically enforces even pixel dimensions).
- **Frame Rate:** `15`, `24`, `30`, `60`, or `120 FPS`.
- **Video Bitrate Slider:** `50 kbps` up to `40,000 kbps (40 Mbps)` with source-bitrate comparison warnings.
- **Audio Bitrate (Opus):** **Mute (`0 kbps`)** or `48`, `64`, `96 (Default)`, `128`, `192`, `256`, `320 kbps`.

### 🎞️ Browser Encoding & Output
- Captures scaled video frames via HTML5 `<canvas>` (`captureStream(fps)`) and isolates audio via Web Audio API (`AudioContext` + `MediaStreamAudioDestinationNode`, with `captureStream` fallback).
- Encodes to **WebM** (`video/webm;codecs=vp9,opus`, with automatic fallback to `vp8,opus` / `video/webm`).
- Live encoding progress bar and automatic download as `<filename>-compressed-<W>x<H>.webm`.

---

## 🚀 Getting Started

1. Download or clone this repository.
2. Open **`Video Compressor.html`** in a modern desktop or mobile browser (**Google Chrome**, **Microsoft Edge**, or **Firefox** recommended for VP9/Opus `MediaRecorder` support).
3. Select a video file, choose a preset or customize your target size/resolution/bitrate, and click **Compress & Download**.

---

## ℹ️ Notes on Browser Encoding

- **Real-Time Processing:** Because browser `MediaRecorder` encodes frames during `1.0x` playback, compression takes roughly the duration of the video. Keep the browser tab open and active until the progress bar reaches `100%`.
- **Privacy:** All processing happens locally in browser memory—your video never leaves your device.

---

## 🛠 Tech Stack

- **Frontend:** Vanilla HTML5, CSS3, JavaScript (ES6+)
- **APIs Used:** HTML5 `<canvas>` (`captureStream`), Web Audio API (`AudioContext`), `MediaRecorder` API

---

## 👤 Author

**Adnaan Kelawala**
