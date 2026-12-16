<h1 align="center">
  <br>MediaDock<br>
</h1>

<p align="center">
  A clean, lightweight Android Photo &amp; Video viewer for Local storage, SMB, and WebDAV.
</p>

<p align="center">
  <a href="/LICENSE">
    <img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="LICENSE">
  </a>
</p>

## Description

**MediaDock** is a streamlined fork of [zmz125000/LocalViewer](https://github.com/zmz125000/LocalViewer) (originally based on [FooIbar/EhViewer](https://github.com/FooIbar/EhViewer)), focused purely on fast **Photo & Video** browsing and playback across:

- **Local Storage** (MediaStore flat albums, SAF folders, and OTG storage volumes)
- **SMB** (fast `smbj` client with concurrent connections and SMB3 encryption support)
- **WebDAV** (Ktor OkHttp HTTP/2 with CIO HTTP/1.1 fallback)

Unnecessary modules from upstream (e-book reader, music player, USB DAC, cloud connectors, and extra tabs) have been removed to keep the UI minimal and focused.

## Features

- **Unified Photo & Video Hub**: Browse Local, SMB, and WebDAV sources from a clean home hub with floating glass-pill navigation and compact folder headers.
- **Media3 + FFmpeg Video Player**: Built-in hardware & FFmpeg software playback with HDR tone mapping, external subtitles/audio tracks, playlist auto-advance, 512 MiB network stream disk cache (`SimpleCache`), throttled network scrubbing, and `PixelCopy` frame capture fallback.
- **High-Quality Image Viewer**: Supports Webtoon & Left-to-Right reading modes, smart LRU page caching, high-resolution decoding, JXL, AVIF, HEIC, JXR, ProXDR, and 16-bit RAW / HDR rendering.
- **Fast Browsing & Folder Tools**: Memoized folder sorting, typed grid slots, multi-threaded Coil thumbnail decoding, 1:1 square thumbnails, folder favorites pinning, per-folder search, and quick layout/sort controls.
- **Material Design 3**: Dynamic Color, dark/light themes, and smooth Compose transitions.

## Setup Tips

### WebDAV (rclone example)
```bash
openssl req -x509 -newkey rsa:4096 -keyout server.key -out server.crt -days 365 -nodes
./rclone serve webdav "D:\" --addr :8443 --cert ./server.crt --key ./server.key --read-only --user admin --pass password
```

### SMB3 Encryption (PowerShell)
```powershell
Get-SmbShare | Select-Object Name, EncryptData
Set-SmbShare -Name "Media" -EncryptData $true
Set-SmbServerConfiguration -RejectUnencryptedAccess $false -Force
```

## Credits & Acknowledgements

Special thanks to the original authors and upstream projects:

- **[zmz125000/LocalViewer](https://github.com/zmz125000/LocalViewer)** — Core SMB/WebDAV architecture, Media3 FFmpeg integration, HDR/RAW decoding, and video frame capture.
- **[FooIbar/EhViewer](https://github.com/FooIbar/EhViewer)** — Original Material 3 Compose foundation and image/reader pipeline.
- [SKIV](https://github.com/SpecialKO/SKIV) & [MPCVR](https://github.com/Aleksoid1978/VideoRenderer/) — HDR tone mapping references.
- [WWSBB1](https://github.com/WWSBB1/LocalViewer) — Bugfixes.

### Core Libraries & Native Codecs

- [Arrow](https://arrow-kt.io/), [AOSP & AndroidX](https://source.android.com/), [Kotlin & KotlinX](https://kotlinlang.org/)
- [Media3](https://developer.android.com/media/media3), [FFmpeg](https://ffmpeg.org/)
- [Ktor](https://ktor.io/), [smbj](https://github.com/hierynomus/smbj), [Okio](https://square.github.io/okio/)
- [Coil](https://coil-kt.github.io/coil/), [Telephoto](https://github.com/saket/telephoto), [Compose Destinations](https://composedestinations.rafaelcosta.xyz/)
- [libarchive](https://www.libarchive.org/), [libultrahdr](https://github.com/google/libultrahdr), [LibRaw](https://github.com/libraw/libraw)
- [libwebp](https://github.com/webmproject/libwebp), [jxl-rs](https://github.com/libjxl/jxl-rs), [libjxl](https://github.com/libjxl/libjxl), [libavif](https://github.com/AOMediaCodec/libavif), [dav1d](https://code.videolan.org/videolan/dav1d), [libde265](https://github.com/strukturag/libde265), [jpegxr](https://github.com/bvibber/jpegxr), [OpenJPEG](https://github.com/uclouvain/openjpeg)

## License

    Copyright 2014-2019 Hippo Seven
    Copyright 2020-2022 NekoInverter
    Copyright 2022-2023 Tarsin Norbin
    Copyright 2023-2024 Foolbar
    Copyright 2024-2026 zmz125000 (LocalViewer)

    This program is free software: you can redistribute it and/or modify
    it under the terms of the GNU General Public License as published by
    the Free Software Foundation, either version 3 of the License, or
    (at your option) any later version.

    This program is distributed in the hope that it will be useful,
    but WITHOUT ANY WARRANTY; without even the implied warranty of
    MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
    GNU General Public License for more details.

    You should have received a copy of the GNU General Public License
    along with this program. If not, see <https://www.gnu.org/licenses/>.
