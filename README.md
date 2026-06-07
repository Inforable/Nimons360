# Nimons360 - Family Location Tracking App

Aplikasi mobile Android untuk family location tracking dan real-time communication dengan fitur keamanan data yang baik.

> **Sorotan:** banyak penyempurnaan UX di luar spesifikasi — *pull-to-refresh* untuk renew Discover, foto profil pada marker peta (diri sendiri & anggota lain), dark mode penuh, crop foto sebelum unggah, dan infinite scroll. Selengkapnya di [✨ Fitur Unggulan (Beyond Spec)](#-fitur-unggulan-beyond-spec).

## Fitur Utama

- **Authentication** - JWT token-based login & logout
- **Real-time Location Tracking** - WebSocket-based live location updates
- **Family Management** - Create, join, dan leave family groups
- **Pinned Families** - Bookmark favorit families (SQLite storage) --> Otewe
- **Map Visualization** - Interactive map dengan osmdroid
- **Device Status** - Battery level & network status monitoring --> Otewe
- **Offline-aware** - App tetap berfungsi offline dengan graceful error handling
- **Secure Token Storage** - EncryptedSharedPreferences dengan Android Keystore

### Fitur Milestone 2

- **Push Notifications (FCM)** - Subscribe/unsubscribe FCM token saat login/logout, terima notifikasi di foreground, background, & terminated
- **Map Extended** - Long press mark lokasi & foto (kamera/galeri) yang disimpan lokal (SQLite & Filesystem), fitur recenter map
- **Background Location Sync** - `LocationService` (Foreground) & `BatteryReceiver` (BroadcastReceiver)
- **Upload Profile Photo** - Upload foto profil via API (kamera/galeri), toggle sharing lokasi & notifikasi
- **Send Message** - Kirim pesan broadcast ke seluruh anggota family dari halaman Family Detail
- **Send Greeting** - Kirim greeting otomatis berbasis waktu (Good Morning/Afternoon/Night) ke anggota tertentu dari peta
- **Share Family** - Bagikan family via deep link (`nimons360://family/<id>?code=XXX`) lewat Android Sharesheet
- **Share Family via QR Code** *(bonus)* - Generate QR dari deep link & bagikan sebagai gambar PNG; scan langsung membuka Family Detail
- **Share Map ke Instagram Story** *(bonus)* - Tangkap layar halaman Map & bagikan sebagai background Instagram Story via intent `ADD_TO_STORY`
- **Deep Link Handling** - Membuka link family langsung ke halaman detail (menahan link bila belum login)
- **Responsive Layout** - Mendukung orientasi portrait & landscape dengan state yang terjaga saat rotasi
- **Customizable Icon** *(bonus)* - Unduh dan gunakan custom pin marker pada map via Foreground Service
- **Analytics** *(bonus)* - Hitung jarak harian/bulanan dari history lokasi SQLite, grafik batang, export CSV
- **Accessibility Testing** *(bonus)* - Pemindaian aksesibilitas via Accessibility Scanner dan perbaikan *suggestions*
- **OpenAPI Update** - Pembaruan skema `openapi.yml` dengan endpoint *multipart photo* dan *notifications*
- **OWASP Analysis** - Terapkan praktik keamanan dan analisis terkait OWASP M4, M8, dan M9


## ✨ Fitur Unggulan (Beyond Spec)

Penyempurnaan yang **tidak diminta spesifikasi** namun mengangkat kualitas UX & ketahanan aplikasi:

| Fitur | Deskripsi |
|-------|-----------|
| **Pull-to-Refresh (Scroll Reload)** | Tarik ke bawah di Home untuk me-*renew* daftar Discover Families (`SwipeRefreshLayout`). |
| **Infinite Scroll — Families** | Daftar family dimuat bertahap (15/halaman) saat di-scroll, bukan dirender sekaligus. |
| **Foto Profil di Seluruh App** | Avatar header, kartu status peta, **dan marker peta** menampilkan foto profil asli — milik sendiri *dan* anggota lain (join `userId` ↔ data member dari API families). Fallback ke inisial bila tak ada foto. |
| **Crop & Resize Sebelum Unggah** | Foto profil dipangkas (oval 1:1) lalu dikecilkan ke 512px JPEG sebelum upload — sekaligus memperbaiki error 500 di server. |
| **Custom Pin Tetap Tegak** | Pin foto/kustom tidak ikut berputar/terbalik mengikuti arah hadap perangkat; panah default tetap *heading-aware*. |
| **Ikon Jaringan Adaptif** | Menampilkan lengkung Wi-Fi atau bar sinyal seluler bertingkat sesuai koneksi aktif. |
| **Dark Mode Penuh** | Seluruh surface & teks memakai token tema (`?attr/color*`) + override `values-night`; bottom-sheet pun ikut beradaptasi. |
| **Secure Storage Tahan-Crash** | `EncryptedSharedPreferences` auto-*wipe* & pulih sendiri saat keystore korup (mis. setelah restore backup) alih-alih *force close*. |
| **Responsif & State-Safe** | Portrait/landscape dengan konten tetap terjangkau (mis. tombol Sign Out via scroll di landscape). |


## Tech Stack

### Architecture
- **Pattern:** MVVM (Model-View-ViewModel)
- **State Management:** LiveData + Sealed Classes (Event-driven)
- **Navigation:** Android Navigation Component with Safe Args

### Core Libraries
| Component | Library | Version |
|-----------|---------|---------|
| **Networking** | Retrofit + OkHttp | 2.9.0 + 4.12.0 |
| **Database** | Room | 2.6.1 |
| **Async** | Kotlin Coroutines | 1.7.3 |
| **Map** | osmdroid | 6.1.20 |
| **Image Loading** | Glide | 4.16.0 |
| **Security** | AndroidX Security (Encrypted SharedPreferences) | 1.1.0-alpha06 |
| **UI** | Material Design 3 + ViewBinding | Latest |
| **Push Notification** | Firebase Cloud Messaging (Firebase BOM) | 33.0.0 |
| **QR Code** | ZXing (zxing-android-embedded + core) | 4.3.0 / 3.5.3 |
| **Photo Handling** | Activity Result KTX | 1.8.2 |
| **Image Cropping** | vanniktech android-image-cropper | 4.6.0 |
| **Pull-to-Refresh** | AndroidX SwipeRefreshLayout | 1.1.0 |
| **Charts** | MPAndroidChart | 3.1.0 |

## Project Structure

```
ms1-k03-z2s/
├── app/src/main/
│   ├── java/com/k03z2s/nimons360/
│   │   ├── data/                          # Data Layer
│   │   │   ├── local/
│   │   │   │   ├── dao/                   # Room Database Access Objects
│   │   │   │   ├── database/              # AppDatabase
│   │   │   │   └── entity/                # Database entities
│   │   │   ├── remote/
│   │   │   │   ├── api/                   # Retrofit API Service
│   │   │   │   ├── model/                 # API request/response models
│   │   │   │   └── WebSocketManager.kt    # WebSocket handling
│   │   │   └── repository/                # Repository pattern (data abstraction)
│   │   ├── domain/                        # Business Logic Layer
│   │   │   └── model/                     # UI-agnostic domain models
│   │   │   └── ApiException.kt            # Custom exceptions
│   │   ├── ui/                            # Presentation Layer
│   │   │   ├── auth/                      # Login/Logout
│   │   │   ├── home/                      # My Families & Discover
│   │   │   ├── map/                       # Location tracking map
│   │   │   ├── families/                  # Family list & management
│   │   │   ├── profile/                   # User profile
│   │   │   └── common/                    # Shared dialogs & components
│   │   ├── utils/                         # Utility functions
│   │   │   ├── TokenManager.kt            # Secure token storage
│   │   │   ├── NetworkMonitor.kt          # Network status
│   │   │   ├── ErrorMessageHelper.kt      # User-friendly errors
│   │   │   └── ...
│   │   └── MainActivity.kt                # Main activity + navigation setup
│   └── res/
│       ├── layout/                        # Fragment & activity layouts
│       ├── values/                        # Colors, strings, dimens, themes
│       ├── drawable/                      # Icons & drawables
│       ├── navigation/                    # Navigation graphs
│       └── menu/                          # Bottom navigation menu
├── gradle/libs.versions.toml              # Version catalog
├── openapi.yml                            # API specification
└── README.md                              # This file
```

## Setup & Installation

### Prerequisites
- **Android Studio** Arctic Fox atau lebih baru
- **JDK** 11+
- **Android SDK API 35** (dengan support untuk API 30+)

### Step-by-Step Setup

1. **Clone Repository**
   ```bash
   git clone <repository-url>
   cd ms1-k03-z2s
   ```

2. **Firebase (untuk Push Notification)**
   - `applicationId` aplikasi adalah `com.labpro.mad` (wajib agar `google-services.json` cocok).
   - Letakkan `google-services.json` yang disediakan asisten di folder `app/`.

3. **Sync Gradle Dependencies**
   - Di Android Studio: `File --> Sync Now`
   - Atau terminal: `./gradlew build`

3. **Build & Run**
   ```bash
   ./gradlew installDebug
   # Atau langsung via Android Studio: Run → Run 'app'
   ```

4. **Create Emulator/Connect Device**
   - Minimum: Android 11 (API 30)
   - Target: Android 15 (API 35)

### Login Credentials

Use your ITB credentials:
- **Email:** `{NIM}@std.stei.itb.ac.id`
- **Password:** `{NIM}`

**Example:**
- Email: `13522084@std.stei.itb.ac.id`
- Password: `13522084`

## API Integration

**Base URL:** `https://mad.labpro.hmif.dev`

### REST Endpoints

| Method | Endpoint | Purpose |
|--------|----------|---------|
| POST | `/api/login` | User authentication |
| GET | `/api/me` | Get user profile |
| PATCH | `/api/me` | Update user profile |
| GET | `/api/families` | Get all families (browsable) |
| GET | `/api/me/families` | Get user's joined families |
| GET | `/api/families/discover` | Get 5 random families |
| GET | `/api/families/:id` | Get family details |
| POST | `/api/families` | Create new family |
| POST | `/api/families/join` | Join family with code |
| POST | `/api/families/leave` | Leave family |
| POST | `/api/notifications/subscribe` | Daftarkan FCM token device |
| POST | `/api/notifications/unsubscribe` | Hapus FCM token device |
| POST | `/api/notifications/send` | Broadcast notifikasi ke anggota family |
| POST | `/api/notifications/greeting` | Kirim greeting ke 1 anggota |

> Kontrak lengkap (request/response) tersedia di `openapi.yml`.

### Deep Link

Format: `nimons360://family/<familyId>?code=<familyCode>`

Dibuat dari halaman Family Detail (Share Family Link / QR Code) dan ditangani oleh `MainActivity` → membuka halaman detail family. Bila penerima belum login, link ditahan dan dibuka otomatis setelah login berhasil.

### WebSocket

**Connection:** `wss://mad.labpro.hmif.dev/ws/live`

**Authentication:** Bearer token in header

**Events:**
- `ping` - Client keep-alive
- `update_presence` - Send location data
- `pong` - Server keep-alive response
- `member_presence_updated` - Receive other members' locations

## Security Features

- **JWT Token Storage** - Using EncryptedSharedPreferences + Android Keystore
- **Token Expiration** - Automatic 401 redirect to login
- **HTTPS/WSS Only** - All communication encrypted
- **No Hardcoded Secrets** - Credentials from secure storage
- **Secure Network Interceptor** - Authorization header auto-injection
- **Runtime Permissions** - GPS location requested at runtime

## OWASP Top 10 Mobile 2024 Analysis & Hardening

Dalam memenuhi standar keamanan pengembangan aplikasi seluler, aplikasi Nimons360 telah dianalisis dan ditingkatkan berdasarkan kerentanan OWASP Top 10 Mobile:

### 1. M4: Insufficient Input/Output Validation
- **Analisis:** Aplikasi memvalidasi _input_ di sisi klien (kososng/tidaknya kolom, memverifikasi format email via `Patterns.EMAIL_ADDRESS`, memeriksa panjang _password_ minimal 8 karakter) untuk form otentikasi (`LoginFragment.kt`).
- **Perbaikan/Hardening:** Pada pembuatan nama Family (`CreateFamilyFragment.kt`), ditambahkan _validation_ untuk mencegah injeksi karakter HTML dasar (`<` dan `>`) sebelum _payload_ dikirimkan. Hal ini memberikan lapisan keamanan ekstra (Anti-XSS dasar) meski validasi utamanya tetap harus di _server_.

### 2. M8: Security Misconfiguration
- **Analisis:** Aplikasi menahan kebocoran informasi dari tanggapan HTTP bermasalah (contoh: 500 Internal Server Error) lewat antarmuka `ErrorHandler` sehingga pengguna hanya disuguhi pesan kesalahan umum (seperti "Server Timeout" atau "Invalid Credentials") tanpa mengekspos _stack trace_ API (`LoginFragment.kt`).
- **Perbaikan/Hardening:** Telah ditambahkan file konfigurasi khusus `network_security_config.xml` untuk secara ketat menonaktifkan HTTP (Cleartext) `<domain-config cleartextTrafficPermitted="false">` yang diaplikasikan di `AndroidManifest.xml`. Konfigurasi paksa ini meminimalisir kemungkinan intersepsi jaringan.

### 3. M9: Insecure Data Storage
- **Analisis & Implementasi:** Seluruh penyimpanan data kredensial sensitif seperti _JWT Auth Token_ telah dijaga menggunakan `EncryptedSharedPreferences` dengan skema `AES256_GCM` (MasterKey Android Keystore) dan `AES256_SIV` di `TokenManager.kt`. 
- **Keamanan Lanjut:** Jika terjadi kesalahan pembacaan karena pemulihan atau hilangnya Kunci Keystore, aplikasi dirancang untuk mengusap data tersebut secara transparan dan aman tanpa risiko data bisa dikompromikan (`createEncryptedPrefs` dengan Auto Wipe).

## Team & Contribution

### Ivant (13523129)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Map (GPS + WebSocket + Orientation + User Info) | 4 jam | 14 jam |
| Families List (Pinned + Filter) | 2 jam | 8 jam |
| B2 Internet Status Map | 1 jam | 3 jam |
| **Total** | **7 jam** | **25 jam** |

### Naufarrel (13523149)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Home (My Families + Discover) | 2 jam | 8 jam |
| Family Detail | 1 jam | 4 jam |
| Join Family | 1 jam | 2 jam |
| Leave Family | 1 jam | 1 jam |
| Create Family | 1 jam | 3 jam |
| B3 Accessibility Testing | 1 jam | 3 jam |
| **Total** | **7 jam** | **21 jam** |

### Fayadh (13523156)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Auth (Login/Logout) | 2 jam | 8 jam |
| Profile | 1 jam | 5 jam |
| Network Sensing | 1 jam | 3 jam |
| OpenAPI .yml | 1 jam | 3 jam |
| B1 Search Family | 1 jam | 2 jam |
| B4 Favorite Location | 1 jam | 2 jam |
| **Total** | **7 jam** | **23 jam** |

## Team & Contribution — Milestone 2

### Naufarrel (13523149)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Push Notification (FCM subscribe/unsubscribe + onNewToken) | 1 jam | 5 jam |
| Send Message (Family notification) | 1 jam | 3 jam |
| Send Greeting (time-based, per anggota) | 1 jam | 3 jam |
| Share Family (deep link + Android Sharesheet) | 1 jam | 2 jam |
| Handle Deep Link → Family Detail | 1 jam | 2 jam |
| Responsive Home + Family Detail (portrait & landscape) | 1 jam | 3 jam |
| Share Family via QR Code (bonus) | 1 jam | 4 jam |
| Share Map ke Instagram Story (bonus) | 1 jam | 4 jam |
| Accessibility Scanner (bonus) | 1 jam | 2 jam |
| **Total** | **9 jam** | **28 jam** |

### Ivant (13523129)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Map Extended (Long press mark lokasi & foto) | 1 jam | 4 jam |
| Local Storage (Room DB SQLite & simpan foto filesystem) | 1 jam | 3 jam |
| Background Service WS & BroadcastReceiver (Battery) | 1 jam | 5 jam |
| Receive notification terminated/closed (FCM) | 1 jam | 2 jam |
| Responsive Layout (Map & Families) | 1 jam | 3 jam |
| Customizable Icon (Foreground Service download) (bonus) | 1 jam | 4 jam |
| **Total** | **6 jam** | **21 jam** |

### Fayadh (13523156)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Upload Profile Photo (API & Multipart) | 1 jam | 4 jam |
| Location & Notification Sharing Toggles | 1 jam | 3 jam |
| OWASP (M4, M8, M9) & README Docs | 1 jam | 4 jam |
| Update OpenAPI .yml (New Endpoints) | 1 jam | 2 jam |
| Responsive Layout (Profile) | 1 jam | 3 jam |
| Analytics (Room DB, Charts, CSV Export) (bonus) | 2 jam | 8 jam |
| **Total** | **7 jam** | **24 jam** |

## Accessibility & Screenshots

Aplikasi diuji dengan **Accessibility Scanner** dan dirancang adaptif terhadap tema (light & dark mode).

### Ringkasan Aksesibilitas

| Aspek | Implementasi | Light | Dark |
|-------|--------------|:-----:|:----:|
| Kontras teks ↔ background | Peran warna semantik `?attr/colorOnSurface` dkk. + override `values-night` | ✓ | ✓ |
| Touch target ≥ 48dp | Baris menu & tombol diberi `minHeight=48dp` | ✓ | ✓ |
| Content description | Ikon informatif diberi label untuk TalkBack | ✓ | ✓ |
| Surface theme-aware | Bottom-sheet & kartu memakai `?attr/colorSurface` (bukan warna hardcoded) | ✓ | ✓ |
| Informasi non-warna | Status battery/jaringan disertai teks, bukan hanya ikon/warna | ✓ | ✓ |
| Label unik berulang | Item daftar/pin diberi `contentDescription` unik agar tak diumumkan identik | ✓ | ✓ |

### Bukti Accessibility Scanner

Kolom *Scan* = hasil pemindaian Accessibility Scanner; *Fixed* = tampilan setelah saran diperbaiki. (`—` = tidak ada untuk milestone tsb.)

| Halaman | M1 Scan | M1 Fixed | M2 Scan | M2 Fixed |
|---------|:-------:|:--------:|:-------:|:--------:|
| Autentikasi | [scan](screenshot/accessibility_m1/Autentikasi_Accessibility.jpg) | [img](screenshot/Autentikasi.jpeg) | [scan](screenshot/accessibility_m2/Autentikasi_Accessibility2.jpg) | — |
| Home | [scan](screenshot/accessibility_m1/Home_Accessibility.jpg) | [img](screenshot/Home.jpeg) | [scan](screenshot/accessibility_m2/Home_Accessibility2.jpg) | — |
| Map | [scan](screenshot/accessibility_m1/Map_Accessibility.jpg) | [img](screenshot/Map.jpeg) | [scan](screenshot/accessibility_m2/Map_Accessibility2.jpg) | — |
| Profile | [scan](screenshot/accessibility_m1/Profile_Accessibility.jpg) | [img](screenshot/Profile.jpeg) | [scan](screenshot/accessibility_m2/Profile2_Accessibility.jpg) | [img](screenshot/accessibility_m2/Profile2.jpg) |
| Create Family | [scan](screenshot/accessibility_m1/Create-Family_Accessibility.jpg) | [img](screenshot/Create-Family.jpeg) | [scan](screenshot/accessibility_m2/Create-Family2_Accessibility2.jpg) | [img](screenshot/accessibility_m2/Create-Family2.jpg) |
| Family Detail | [scan](screenshot/accessibility_m1/Family-Detail_Accessibility.jpg) | [img](screenshot/Family-Detail.jpeg) | [scan](screenshot/accessibility_m2/Family-Detail2_Accessibility2.jpg) | — |
| Leave Family | [scan](screenshot/accessibility_m1/Leave-Family_Accessibility.jpg) | [img](screenshot/Leave-Family.jpg) | [scan](screenshot/accessibility_m2/Family-Detail2-Leave_Accessibility2.jpg) | — |
| Mark Favorite Location | [scan](screenshot/accessibility_m1/Mark-Favorite-Location_Accessibility.jpg) | [img](screenshot/Mark-Favorite-Location.jpeg) | [scan](screenshot/accessibility_m2/Mark-Favorite-Location2_Accessibility2.jpg) | [img](screenshot/accessibility_m2/Mark-Favorite-Location2.jpg) |
| Analytics | — | — | [1](screenshot/accessibility_m2/Analytics_Accessibility_1.jpg) · [2](screenshot/accessibility_m2/Analytics_Accessibility_2.jpg) · [3](screenshot/accessibility_m2/Analytics_Accessibility_3.jpg) · [4](screenshot/accessibility_m2/Analytics_Accessibility_4.jpg) · [5](screenshot/accessibility_m2/Analytics_Accessibility_5.jpg) · [6](screenshot/accessibility_m2/Analytics_Accessibility_6.jpg) | [a](screenshot/accessibility_m2/AnalyticsPart1.jpg) · [b](screenshot/accessibility_m2/AnalyticsPart2.jpg) |
| Custom Pin | — | — | [scan](screenshot/accessibility_m2/CustomPin_Accessibility.jpg) | [img](screenshot/accessibility_m2/CustomPin.jpg) |
| Greeting | — | — | [scan](screenshot/accessibility_m2/Greeting_Accessibility.jpg) | [img](screenshot/accessibility_m2/Greeting.jpg) |
| Family Detail — QR Code | — | — | [scan](screenshot/accessibility_m2/Family-Detail2-QRCode_Accessibility.jpg) | — |
| Family Detail — Send Message | — | — | [scan](screenshot/accessibility_m2/Family-Detail2-SendMsg_Accessibility2.jpg) | — |

## License
Internal Project - ITB 2026  
Tugas Besar IF3210 Pengembangan Aplikasi Piranti Bergerak

---

**Last Updated:** June 7, 2026  
**Version:** 2.0.0 (Milestone 2)
