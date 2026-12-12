# media-cutter-and-audio-extractor
100% client-side, single-file Media Cutter &amp; Audio Extractor built with HTML5 Canvas, Web Audio API &amp; MediaRecorder. Trim video/audio with dual-handle timeline &amp; ±1s nudging, adjust speed (1/8x–8x), auto-split into equal clips (Stories/Reels/custom), and extract audio from videos locally with zero uploads.

# Media Cutter & Audio Extractor

A **100% client-side, single-file media trimming, splitting, speed-editing, and audio-extraction tool** built with pure HTML5, CSS3, Web Audio API, HTML5 Canvas, and the `MediaRecorder` API. Trim videos or audio files, extract audio tracks from video, change playback speed (`1/8x` to `8x`), and auto-split clips into equal parts—all directly in your browser with zero server uploads.

---

## ✨ Key Features

### ✂️ Precision Timeline Trimming & Playback
- **Drag-and-Drop or Browse:** Supports common video and audio files (`MP4`, `WebM`, `MOV`, `MP3`, `OGG`, `M4A`, `WAV`, `AAC`, `FLAC`, etc.).
- **Dual-Handle Timeline Slider:** Interactive start/end range handles with a live selection highlight and real-time playhead needle.
- **Exact Timestamp Controls:** Edit `MM:SS.d` start/end points directly, snap to the current playhead via **Use Current**, fine-tune with **`±1s` Nudge** buttons, preview only the selected range with **Play Segment**, or reset with **Reset Trim**.
- **Waveform Visual View:** Displays a waveform preview card when working with audio-only files.

### ⚡ 7-Level Speed Adjustment
- Adjust playback and export speed across **`1/8x`**, **`1/4x`**, **`1/2x`**, **`1x` (Normal)**, **`2x`**, **`4x`**, and **`8x`**.
- Live duration and file-size estimates update automatically to reflect the effective speed-adjusted length.

### 📦 Auto-Split Into Equal Parts
- Enable **Auto-Split Into Equal Parts** to slice any trimmed range into multiple sequential files:
  - **Quick Presets:** `15s (Stories)`, `30s (Status)`, `1 min (Reels)`, `2 min`, `5 min`
  - **Custom Interval:** Enter any split duration in seconds
- Displays the exact part count and duration breakdown before export, with individual per-part download links plus a **Download All Parts** button.

### 🎬 Video Trimming & 🎵 Audio Extraction Modes
- **Live Output Size Estimator:** Real-time estimated output size (`MB`) and per-preset size previews.
- **Video Mode (9 Quality Presets):** `Original (Source)`, `4K (2160p)`, `2K (1440p)`, `1080p`, `720p`, `480p`, `360p`, `240p`, `144p` (maintains source aspect ratio with even pixel dimensions; encodes to **MP4** or **WebM** depending on browser `MediaRecorder` support).
- **Audio Mode (Trim Audio / Extract Audio from Video):** Decodes and renders speed-adjusted slices via `OfflineAudioContext` into **PCM WAV (`.wav`)** with 7 bitrate/quality presets (`Original Lossless WAV`, `320`, `256`, `196`, `128`, `96`, `64 kbps` for size estimation & labeling).

---

## 🚀 Getting Started

1. Download or clone this repository.
2. Open **`Media Cutter & Audio Extractor.html`** in any modern browser (**Google Chrome**, **Microsoft Edge**, or **Firefox** recommended).
3. Drop or select a video or audio file.
4. Set your trim range, optional speed, optional auto-split interval, and export mode/quality, then click **Cut & Export Media** (or **Extract & Cut Audio**).

---

## ℹ️ Notes on Browser Processing

- **Privacy-First:** Media files are decoded and rendered entirely in local browser memory—nothing is uploaded to external servers.
- **Video Encoding Speed:** Video slicing uses `MediaRecorder` during playback (`captureStream`), so video export runs in real time relative to the trimmed duration and selected speed.
- **Audio Extraction Speed:** Audio trimming and extraction use `OfflineAudioContext` and render significantly faster than real time.

---

## 🛠 Tech Stack

- **Frontend:** Vanilla HTML5, CSS3, JavaScript (ES6+)
- **APIs Used:** Web Audio API (`AudioContext`, `OfflineAudioContext`), HTML5 `<canvas>` (`captureStream`), `MediaRecorder` API

---

## 👤 Author

**Adnaan Kelawala**
