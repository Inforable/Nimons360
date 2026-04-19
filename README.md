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

2. **Sync Gradle Dependencies**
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

## Screenshots

### Authentication
![Autentikasi](screenshot/Autentikasi.jpeg)

### Home
![Home](screenshot/Home.jpeg)

### Map & Location Tracking
![Map](screenshot/Map.jpeg)

### Family Management
![Family Detail](screenshot/Family-Detail.jpeg)

### Create Family
![Create Family](screenshot/Create-Family.jpeg)

### Mark Favorite Location
![Mark Favorite Location](screenshot/Mark-Favorite-Location.jpeg)

### User Profile
![Profile](screenshot/Profile.jpeg)

## License

Internal Project - ITB 2026  
Tugas Besar IF3210 Pengembangan Aplikasi Piranti Bergerak

---

**Last Updated:** April 17, 2026  
**Version:** 1.0.0
