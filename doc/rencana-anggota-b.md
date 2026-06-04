# Rencana Implementasi — Anggota B (Nimons360 / Tugas Besar 2)

> Disusun dari analisis `Tugas Besar 2 Android IF3210 2026.pdf` + `bagitugas.pdf`, di-ground ke kode existing.
> Deadline: **7 Juni 2026 21:00 WIB** · `applicationId` wajib `com.labpro.mad` · Base URL `https://mad.labpro.hmif.dev`
> Package source tetap `com.k03z2s.nimons360`.

## Scope ringkas
| Kode | Fitur | Endpoint | Halaman |
|---|---|---|---|
| B-1 | Subscribe/Unsubscribe FCM token | `POST /api/notifications/subscribe` · `/unsubscribe` | Login/Logout flow |
| B-2 | Send Family Notification (Send Message) | `POST /api/notifications/send` | Family Detail |
| B-3 | Send Greeting ke 1 member | `POST /api/notifications/greeting` | User Info bottom sheet (Map) |
| B-4 | Share Family (deep link + Sharesheet) | — | Family Detail |
| B-5 | Handle incoming deep link → Family Detail | `GET /api/families/:id` (sudah ada) | MainActivity |
| B-6 | Responsive Home + Family Detail | — | Home, Family Detail |
| **BONUS B2** | Share Family via QR Code | — | Family Detail |

## Catatan kondisi kode existing
- `app/build.gradle.kts:14` masih `applicationId = "com.k03z2s.nimons360"` → **wajib** diubah ke `com.labpro.mad`, lalu Clean Build.
- `TokenManager` sudah pakai `EncryptedSharedPreferences` ✓ dan manifest sudah `usesCleartextTraffic="false"` ✓ (bantu OWASP tim, bukan tugas B).
- `MainActivity` **belum** punya deep-link handling & belum ada `launchMode` → B tambahkan.
- `FamilyDetailFragment` (`familyId` Int arg, flag `isMember`) belum punya tombol Share/Send Message → B tambahkan.
- `UserInfoBottomSheetFragment` (map) menampilkan `MemberPresence` → B tambahkan "Send Greeting".
- `ApiService` belum punya endpoint notifikasi; DI manual via `ServiceLocator`.

---

## 0. Prasyarat / dependency lintas-anggota (BERSAMA, hari 1)
B tidak bisa mulai sebelum fondasi FCM siap. Lakukan bareng tim:
1. `app/build.gradle.kts:14` → `applicationId = "com.labpro.mad"` (package source tetap `com.k03z2s.nimons360`). Lalu **Clean Build**.
2. Drop `google-services.json` (dari Drive asisten) ke `app/`, tambah plugin + `firebase-messaging-ktx` + plugin `com.google.gms.google-services`.
3. `NimonsFirebaseService` dibuat (milik shared/Anggota C utk receive, tapi B butuh `onNewToken`). Pastikan koordinasi: **`onNewToken` harus cek user login lalu panggil `subscribe`** — ini punya B.
4. Tambah dependency QR (utk bonus): `com.journeyapps:zxing-android-embedded:4.3.0` + `com.google.zxing:core:3.5.3`.

> ⚠️ Jebakan #1 & #2 (bagitugas): salah `applicationId` = FCM mati; token tak di-unsubscribe saat logout = HP sama tetap terima notif akun lama. Keduanya bagian subscribe/unsubscribe milik B.

---

## 1. Lapisan data — endpoint & repository baru (fondasi B)
> ✅ **Kontrak sudah diverifikasi** ke `Labpro-22/if3210-backend-2026` (`notification.dto.ts`, `notification.router.ts`).

**File baru:** `data/remote/model/NotificationModel.kt`
```kotlin
// subscribe — field "fcmToken", BUKAN "token"
data class FcmSubscribeRequest(val fcmToken: String)

// unsubscribe — NO body (backend tidak minta body apapun)
// kirim dengan @Body Unit atau biarkan kosong (lihat catatan di bawah)

// send — familyId + message (max 1000 char)
data class SendNotificationRequest(val familyId: Int, val message: String)

// greeting — wajib 3 field: familyId + targetUserId + message
data class SendGreetingRequest(val familyId: Int, val targetUserId: Int, val message: String)

// response helpers
data class SubscribeResponse(val subscribed: Boolean)
data class UnsubscribeResponse(val unsubscribed: Boolean)
data class SendNotifResponse(val sent: Boolean)
data class GreetingResponse(val delivered: Boolean, val reason: String? = null)

// wrapper standar backend: { "data": { ... } }
data class NotifDataResponse<T>(val data: T)
```

**Edit:** `data/remote/api/ApiService.kt` — tambah:
```kotlin
// fcmToken = nama field yang benar (bukan "token")
@POST("api/notifications/subscribe")
suspend fun subscribeToken(@Body b: FcmSubscribeRequest): Response<NotifDataResponse<SubscribeResponse>>

// unsubscribe tidak perlu body — kirim @Body Unit atau gunakan @POST saja
@POST("api/notifications/unsubscribe")
suspend fun unsubscribeToken(): Response<NotifDataResponse<UnsubscribeResponse>>

// send: familyId + message
@POST("api/notifications/send")
suspend fun sendFamilyNotification(@Body b: SendNotificationRequest): Response<NotifDataResponse<SendNotifResponse>>

// greeting: familyId + targetUserId + message (BUKAN userId saja)
@POST("api/notifications/greeting")
suspend fun sendGreeting(@Body b: SendGreetingRequest): Response<NotifDataResponse<GreetingResponse>>
```

**File baru:** `data/repository/NotificationRepository.kt` — bungkus 4 call di atas dengan pola `Result<>` + `ApiException` yang **sudah dipakai** `AuthRepository` (konsisten, OWASP M4 — jangan expose pesan teknis ke user).

Error response backend format: `{ "error": { "code": "FORBIDDEN", "message": "..." } }` — parse dan map ke `ApiException` yang sesuai:
- 401 → `ApiException.AuthException`
- 403 → `ApiException.AuthException` (bukan member)
- 404 → `ApiException.NetworkException` (family/user not found)

**Edit:** `di/ServiceLocator.kt` — tambah `getNotificationRepository(context)` mengikuti pola `getAuthRepository`.

---

## 2. B-1 — Subscribe / Unsubscribe FCM token
**Edit:** `data/repository/AuthRepository.kt`
- Inject `NotificationRepository`.
- **Saat login sukses** (setelah `saveToken`): ambil `FirebaseMessaging.getInstance().token` → `subscribeToken(FcmSubscribeRequest(fcmToken = token))`. Coroutine IO, jangan blokir UI; gagal subscribe **tidak** menggagalkan login.
- **Saat logout**: panggil `unsubscribeToken()` — **tidak perlu kirim token**, backend pakai auth token untuk identifikasi device. Panggil **SEBELUM** `tokenManager.clearAll()` (Jebakan #2). `logout()` saat ini sinkron → ubah jadi `suspend` atau fire async lalu clear; koordinasi dengan pemanggil di `ProfileFragment`/`SignOutDialog`.
- **`onNewToken`** di `NimonsFirebaseService`: cek `TokenManager.isLoggedIn()` → kalau ya, `subscribeToken(FcmSubscribeRequest(fcmToken = newToken))`.

Sinkron dengan Anggota A soal `NotificationPrefs` (`isNotificationsEnabled`): toggle hanya gate tampilan `onMessageReceived`, token tetap subscribed.

---

## 3. B-2 — Send Family Notification (dari Family Detail)
**Layout:** `res/layout/fragment_family_detail.xml` — tombol "Send Message" di section ACTIONS (Figma). Tampil hanya jika `detail.isMember == true`.
**Edit:** `ui/families/FamilyDetailFragment.kt`
- Tombol → bottom sheet "Send Message" (`res/layout/bottom_sheet_send_message.xml`: `TextInputEditText` + Send/Cancel). Pola dialog sudah ada (`showJoinFamilyDialog`).
- Validasi input non-kosong (OWASP M4) sebelum kirim.
**Edit:** `FamilyDetailViewModel.kt` — `fun sendMessage(familyId, text)` → `NotificationRepository.sendFamilyNotification`, expose via `ActionState` yang sudah ada. Snackbar sukses/gagal.

---

## 4. B-3 — Send Greeting ke member individual
**Konteks:** popup user-info ada di **Map** (`ui/map/UserInfoBottomSheetFragment.kt`), data `MemberPresence`. Endpoint `/greeting` butuh **`familyId` + `targetUserId`** — keduanya harus tersedia saat bottom sheet dibuka.
- Cek `MemberPresence` model: pastikan ada field `userId` (Int). Kalau belum, tambahkan ke `data/remote/model/` dan sumbernya di WS/family response.
- `familyId` perlu diteruskan saat buka bottom sheet: tambah ke `arguments` bundle (`bundleOf("member" to member, "familyId" to familyId)`).

**Layout:** `res/layout/bottom_sheet_user_info.xml` — section "SEND A GREETING": kartu greeting otomatis (Good Morning/Afternoon/Night) + tombol "Send Good Morning".
**Edit:** `UserInfoBottomSheetFragment.kt`
- Ambil `familyId` dari `arguments`.
- Hitung greeting dari `LocalTime` (pagi <11, siang 11–18, malam >18) — variasi pesan bebas (spek izinkan).
- Tombol → `NotificationRepository.sendGreeting(SendGreetingRequest(familyId, member.userId, greetingText))`. ViewModel kecil atau coroutine fragment + repo dari `ServiceLocator`. Disable tombol saat in-flight, Snackbar hasil.
- Handle `delivered = false` dengan reason `no_fcm_token` secara graceful (tampilkan pesan informatif, bukan crash).

---

## 5. B-4 — Share Family (deep link + Android Sharesheet)
**Layout:** `fragment_family_detail.xml` — tombol "Share Family Link" (Figma ACTIONS), **hanya member**.
**Edit:** `FamilyDetailFragment.kt`
```kotlin
val link = "nimons360://family/${detail.id}?code=${detail.familyCode}"
val send = Intent(Intent.ACTION_SEND).apply {
    type = "text/plain"
    putExtra(Intent.EXTRA_TEXT, "Join my family on Nimons360!\n$link")
}
startActivity(Intent.createChooser(send, "Share Family"))
```
Format pesan dibebaskan spek.

---

## 6. B-5 — Handle incoming deep link → Family Detail
**Edit:** `AndroidManifest.xml` (activity `.MainActivity`):
```xml
<activity android:name=".MainActivity" android:exported="true"
          android:launchMode="singleTask">
    <intent-filter> ... MAIN/LAUNCHER ... </intent-filter>
    <intent-filter>
        <action android:name="android.intent.action.VIEW" />
        <category android:name="android.intent.category.DEFAULT" />
        <category android:name="android.intent.category.BROWSABLE" />
        <data android:scheme="nimons360" android:host="family" />
    </intent-filter>
</activity>
```
**Edit:** `MainActivity.kt`
- Panggil `handleDeepLink(intent)` di `onCreate` **setelah** `setupNavigation()`/`loadNavGraph()`, dan override `onNewIntent` (singleTask).
- `handleDeepLink`: `data.pathSegments.firstOrNull()?.toIntOrNull()` = familyId, `getQueryParameter("code")`. Navigate `R.id.familyDetailFragment` dengan `bundleOf("familyId" to id, "familyCode" to code)`.
- **Edge case:** kalau **belum login** → simpan pending deep link, redirect ke auth, setelah login buka Family Detail. Koordinasi dengan `loadNavGraph()` (nav_auth vs nav_main).
- Family Detail sudah panggil `GET /api/families/:id`; jika bukan member, branch `isMember == false` sudah menampilkan opsi join — teruskan `familyCode` dari deep link agar tombol join terisi otomatis.

---

## 7. B-6 — Responsive Home + Family Detail
Per bagitugas §9: PIC B = **Home** (My Families grid 2 kolom, Discover di kanan) & **Family Detail** (header kiri, member list kanan).
- Buat `res/layout-land/fragment_home.xml` dan `res/layout-land/fragment_family_detail.xml` (nama file sama → auto-switch).
- **State saat rotate (Jebakan #4):** `HomeViewModel`/`FamilyDetailViewModel` pegang semua data UI (sudah `LiveData` — verifikasi tak ada data di field Fragment). Form belum-submit (teks Send Message) → `onSaveInstanceState` atau ViewModel.
- Test wajib: isi form Send Message → rotate → value tetap ada.

---

## 8. BONUS B2 — Share Family via QR Code
Kerjakan **setelah semua fitur wajib B stabil**.
- Opsi "Share via QR Code" di Family Detail (hanya member).
- Generate dari string deep link yang sama: `BarcodeEncoder().encodeBitmap("nimons360://family/$id?code=$code", BarcodeFormat.QR_CODE, 512, 512)` (ZXing).
- Preview QR di dialog/bottom sheet (UI bebas; bonus: nama family di bawah QR).
- Share sebagai gambar: `Bitmap` → cache → URI via `FileProvider` → `Intent.ACTION_SEND` type `image/png`. Perlu `<provider>` FileProvider di manifest + `res/xml/file_paths.xml`.
- Scan QR penerima → buka deep link → Family Detail (reuse B-5). Test end-to-end.

---

## 9. Update bersama yang menyentuh kerja B
- **OpenAPI** (`openapi.yml`, owner A): B suplai spesifikasi 4 endpoint notifikasi (`subscribe/unsubscribe/send/greeting`).
- **README**: B catat library (ZXing), pembagian kerja, estimasi jam.
- **Accessibility (B5 global)**: bottom sheet Send Message/Greeting/Share → touch target ≥48dp, content description tombol ikon.

---

## 10. Checklist test akhir B
- [ ] Login → token ter-subscribe (cek log / kirim notif via Postman ke device).
- [ ] Logout → unsubscribe dipanggil sebelum clear; akun lain di HP sama tak terima notif akun lama.
- [ ] Send Message dari Family Detail → member lain terima push (foreground/background/terminated — koordinasi C).
- [ ] Send Greeting dari Map user-info → member target terima.
- [ ] Bagikan link via WhatsApp/Telegram → klik di HP lain → app buka langsung di Family Detail (login & belum-login).
- [ ] QR di-scan → buka Family Detail.
- [ ] Home & Family Detail rotate portrait↔landscape tanpa kehilangan state.

---

## Urutan pengerjaan yang disarankan
1. (Bersama) Prasyarat §0.
2. §1 lapisan data → §2 B-1 subscribe/unsubscribe (paling berisiko, kerjakan awal).
3. §5 B-4 share + §6 B-5 deep link (saling terkait).
4. §3 B-2 send message + §4 B-3 greeting.
5. §7 responsive.
6. Bonus §8 QR.
7. §9–§10 integrasi & test.

Selaras timeline bagitugas: Week 1 = §0–§1 + subscribe/unsubscribe + deep link skeleton; Week 2 = send/greeting + responsive; Week 3 = bonus QR + polish.
