# Nimons360 - Family Location Tracking App

Aplikasi mobile Android untuk family location tracking dan real-time communication dengan fitur keamanan data yang baik.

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
| B2 Share Family via QR Code (bonus) | 1 jam | 4 jam |
| B4 Share Map ke Instagram Story (bonus) | 1 jam | 4 jam |
| **Total** | **8 jam** | **26 jam** |

### Ivant (13523129)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Map Extended (Long press mark lokasi & foto) | 1 jam | 4 jam |
| Local Storage (Room DB SQLite & simpan foto filesystem) | 1 jam | 3 jam |
| Background Service WS & BroadcastReceiver (Battery) | 1 jam | 5 jam |
| Receive notification terminated/closed (FCM) | 1 jam | 2 jam |
| Responsive Layout (Map & Families) | 1 jam | 3 jam |
| B3 Customizable Icon (Foreground Service download) | 1 jam | 4 jam |
| **Total** | **6 jam** | **21 jam** |

### Fayadh (13523156)
| Fitur | Durasi Persiapan | Durasi Pengerjaan |
|-------|---------|-----------|
| Upload Profile Photo (API & Multipart) | 1 jam | 4 jam |
| Location & Notification Sharing Toggles | 1 jam | 3 jam |
| OWASP (M4, M8, M9) & README Docs | 1 jam | 4 jam |
| Update OpenAPI .yml (New Endpoints) | 1 jam | 2 jam |
| Responsive Layout (Profile) | 1 jam | 3 jam |
| B1 Analytics (Room DB, Charts, CSV Export) | 2 jam | 8 jam |
| **Total** | **7 jam** | **24 jam** |

## Screenshots (Bonus Accessibility Testing)

### Milestone 1:

**Page Autentikasi**
- Accessibility testing: ![Autentikasi Accessibility](screenshot/accessibility_m1/Autentikasi_Accessibility.jpg)
- Setelah perubahan: ![Autentikasi](screenshot/Autentikasi.jpeg)

**Page Create Family**
- Accessibility testing: ![Create Family Accessibility](screenshot/accessibility_m1/Create-Family_Accessibility.jpg)
- Setelah perubahan: ![Create Family](screenshot/Create-Family.jpeg)

**Page Family Detail**
- Accessibility testing: ![Family Detail Accessibility](screenshot/accessibility_m1/Family-Detail_Accessibility.jpg)
- Setelah perubahan: ![Family Detail](screenshot/Family-Detail.jpeg)

**Page Home**
- Accessibility testing: ![Home Accessibility](screenshot/accessibility_m1/Home_Accessibility.jpg)
- Setelah perubahan: ![Home](screenshot/Home.jpeg)

**Page Leave Family**
- Accessibility testing: ![Leave Family Accessibility](screenshot/accessibility_m1/Leave-Family_Accessibility.jpg)
- Setelah perubahan: ![Leave Family](screenshot/Leave-Family.jpg)

**Page Map**
- Accessibility testing: ![Map Accessibility](screenshot/accessibility_m1/Map_Accessibility.jpg)
- Setelah perubahan: ![Map](screenshot/Map.jpeg)

**Page Mark Favorite Location**
- Accessibility testing: ![Mark Favorite Location Accessibility](screenshot/accessibility_m1/Mark-Favorite-Location_Accessibility.jpg)
- Setelah perubahan: ![Mark Favorite Location](screenshot/Mark-Favorite-Location.jpeg)

**Page Profile**
- Accessibility testing: ![Profile Accessibility](screenshot/accessibility_m1/Profile_Accessibility.jpg)
- Setelah perubahan: ![Profile](screenshot/Profile.jpeg)

### Milestone 2:

**Page Analytics**
- Accessibility testing: ![Analytics 1 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_1.jpg)

- Accessibility testing: ![Analytics 2 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_2.jpg)

- Accessibility testing: ![Analytics 3 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_3.jpg)

- Accessibility testing: ![Analytics 4 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_4.jpg)

- Accessibility testing: ![Analytics 5 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_5.jpg)

- Accessibility testing: ![Analytics 6 Accessibility](screenshot/accessibility_m2/Analytics_Accessibility_6.jpg)

- Setelah perubahan: (Belum ada)

**Page Autentikasi**
- Accessibility testing: ![Autentikasi Accessibility 2](screenshot/accessibility_m2/Autentikasi_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Create Family**
- Accessibility testing: ![Create Family Accessibility 2](screenshot/accessibility_m2/Create-Family2_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Custom Pin**
- Accessibility testing: ![Custom Pin Accessibility](screenshot/accessibility_m2/CustomPin_Accessibility.jpg)
- Setelah perubahan: (Belum ada)

**Page Family Detail**
- Accessibility testing: ![Family Detail Accessibility 2](screenshot/accessibility_m2/Family-Detail2_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Family Detail Leave**
- Accessibility testing: ![Family Detail Leave Accessibility 2](screenshot/accessibility_m2/Family-Detail2-Leave_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Family Detail QR Code**
- Accessibility testing: ![Family Detail QR Code Accessibility](screenshot/accessibility_m2/Family-Detail2-QRCode_Accessibility.jpg)
- Setelah perubahan: (Belum ada)

**Page Family Detail Send Message**
- Accessibility testing: ![Family Detail Send Message Accessibility](screenshot/accessibility_m2/Family-Detail2-SendMsg_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Greeting**
- Accessibility testing: ![Greeting Accessibility](screenshot/accessibility_m2/Greeting_Accessibility.jpg)
- Setelah perubahan: (Belum ada)

**Page Home**
- Accessibility testing: ![Home Accessibility 2](screenshot/accessibility_m2/Home_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Map**
- Accessibility testing: ![Map Accessibility 2](screenshot/accessibility_m2/Map_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Mark Favorite Location**
- Accessibility testing: ![Mark Favorite Location Accessibility 2](screenshot/accessibility_m2/Mark-Favorite-Location2_Accessibility2.jpg)
- Setelah perubahan: (Belum ada)

**Page Profile**
- Accessibility testing: ![Profile Accessibility 2](screenshot/accessibility_m2/Profile2_Accessibility.jpg)
- Setelah perubahan: (Belum ada)

## License
Internal Project - ITB 2026  
Tugas Besar IF3210 Pengembangan Aplikasi Piranti Bergerak

---

**Last Updated:** June 7, 2026  
**Version:** 2.0.0 (Milestone 2)
