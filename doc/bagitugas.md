IF3210 - Pengembangan Aplikasi Piranti Bergerak

NIMONS360

Panduan Lengkap Perencanaan & Pengerjaan Tugas Besar 2 - Android

Deadline: 7 Juni 2026  |  Kelompok 3 Orang

Anggota
3 Orang

Sisa Hari
~38 Hari

Min SDK
API 30

Bahasa
Kotlin

Link Spek: Tugas Besar 2 Android IF3210 2026
Link Backend Repository: https://github.com/Labpro-22/if3210-backend-2026

1. Gambaran Umum Proyek

1.1 Deskripsi Milestone 2

Tugas Besar 2 adalah lanjutan dari Milestone 1 dengan repository dan kelompok yang sama. Fokus
milestone ini adalah menambahkan fitur-fitur baru di atas fondasi yang sudah ada, yaitu: sistem
notifikasi berbasis FCM, perluasan fitur Map (mark lokasi + foto), upload foto profil, share family melalui
deep link, responsivitas portrait/landscape, serta implementasi keamanan OWASP. Tidak ada
kewajiban minimum halaman XML — boleh menggunakan Jetpack Compose atau XML sesuai
efisiensi.
⚠  PENTING: applicationId wajib diubah menjadi com.labpro.mad (bukan
com.kxx.yyy.nimons360) agar google-services.json berfungsi!

1.2 Ringkasan Fitur Wajib Baru

#

1

Fitur

Map Extended

2

Notifikasi (FCM)

3

Upload Profile Photo

4

Share Family

5

Responsive

6

OWASP

7

OpenAPI Update

1.3 Ringkasan Fitur Bonus

#

Fitur

B1  Analytics

B2  Share Family via QR Code

Deskripsi

Long press → mark lokasi, foto dari
kamera/galeri, simpan SQLite +
filesystem, BroadcastReceiver baterai,
background WS, recenter/zoom/drag

Kirim & terima push notification ke
anggota family, greeting otomatis,
preferensi notifikasi on/off,
subscribe/unsubscribe FCM token

Upload foto profil (kamera/galeri),
tampil foto profil di seluruh response,
toggle lokasi sharing untuk privasi

Deep link
nimons360://family/<id>?code=XXX,
Android Sharesheet, handle deep link
→ halaman detail family

Portrait & landscape untuk semua
halaman, state tidak hilang saat rotate
(ViewModel/savedInstanceState)

Terapkan min 2 praktik keamanan,
analisis M4/M8/M9, dokumentasi di
README

Update openapi.yml dengan endpoint
baru (notif, upload foto, dll)

Status

Wajib

Wajib

Wajib

Wajib

Wajib

Wajib

Wajib

Deskripsi

Status

Monthly/daily distance, active days,
daily graph per bulan, recent locations,
export CSV

Generate QR dari deep link, preview di
app, share via Android Share Sheet
(PNG/JPG)

Bonus

Bonus

B3  Customizable Icon

B4  Share Story Instagram

B5  Accessibility Testing

Download pin custom via foreground
service + notif loading bar, pilih pin di
halaman Customize Pin

Screenshot halaman map → share ke
Instagram Story (butuh Meta developer
account)

Scan + perbaiki semua suggestion,
dokumentasi di README (sebelum &
sesudah)

Bonus

Bonus

Bonus

2. Pembagian Tugas Anggota

2.1 Distribusi Fitur

Berikut adalah pembagian fitur untuk 3 anggota kelompok. Tidak ada kewajiban minimum XML di
Milestone 2 — pilih antara XML atau Jetpack Compose sesuai kebutuhan.

Anggota

Fitur & Halaman

Teknologi

Bonus

Kotlin + XML

Analytics (B1)

Kotlin + XML

Share via QR
Code (B2)

Kotlin +
Compose/XML

Customizable
Icon (B3)

Anggota A

Anggota B

Anggota C

•  Upload Profile Photo (kamera/galeri

→ POST /api/me/photo)

•  Location Sharing Toggle di Profile

(SharedPreference)

•  Notification Preferences toggle (on/off)

di Profile

•  OWASP: implementasi M4/M8/M9 +

dokumentasi README

•  Update OpenAPI .yml (endpoint baru

notifikasi & foto)

•  Responsive: halaman Profile (portrait

+ landscape)

•  Share Family: buat deep link +

Android Sharesheet (Family Detail)
•  Handle incoming deep link → navigate

ke Family Detail

•  Send Family Notification (Send
Message) dari Family Detail

•  Send Greeting ke anggota individual

dari User Info popup

•  Subscribe FCM token saat login,

unsubscribe saat logout

•  Responsive: halaman Home + Family

Detail

•  Map Extended: bottom sheet long

press → mark lokasi + foto

•  Simpan marked location ke SQLite

(Room) + foto ke filesystem
•  Edit & hapus marked location,
bersihkan foto dari filesystem

•  Battery status via BroadcastReceiver

(bukan polling)

•  Background WS: kirim lokasi meski

app tertutup (Service)

•  Recenter map ke lokasi user, zoom &

drag

•  Receive notifikasi saat app
closed/terminated (FCM)

•  Responsive: halaman Map + Families

⚠  Perlu Perhatian

•  FCM setup (google-services.json + applicationId com.labpro.mad) dikerjakan BERSAMA

sebelum split

•  Accessibility Testing (B5) dikerjakan bersama setelah semua fitur selesai
•  Prioritaskan fitur wajib dulu, bonus baru dikerjakan setelah wajib stabil
•  README wajib diupdate bersama: deskripsi, library, screenshot, pembagian kerja, estimasi jam

3. Timeline Pengerjaan

Week 1: 8–14 Mei 2026 — Fondasi FCM + Fitur Inti Awal

WEEK 1  8–14 Mei 2026 | Setup FCM + Fitur Inti Paralel

Semua
(Bersama)

•
•
•
•

[Day 1] Ubah applicationId di build.gradle menjadi com.labpro.mad
[Day 1] Tambahkan google-services.json ke direktori app/
[Day 1] Tambahkan dependency Firebase Messaging ke build.gradle
[Day 1] Implementasi FirebaseMessagingService dasar untuk handle token
+ notifikasi
[Day 1] Subscribe FCM token setelah login berhasil

•
•  Verifikasi bersama: push notif diterima dari Postman ke device

masing-masing

Anggota A

•  Upload Profile Photo: tambahkan tombol edit lingkaran di Profile, launcher

Anggota B

kamera + galeri

•  Panggil POST /api/me/photo dengan multipart, update tampilan foto profil
•  Toggle Location Sharing: SharedPreference isLocationSharingEnabled,

kondisikan pengiriman WS

•  Toggle Notifikasi: SharedPreference isNotificationsEnabled, unsubscribe

token jika dimatikan

•  Draft awal openapi.yml untuk endpoint notifikasi dan photo upload

•

Implementasi deep link: tambahkan intent-filter di AndroidManifest untuk
nimons360://family/

•  Handle deep link di MainActivity → navigate ke FamilyDetailFragment

dengan familyId + code

•  Tambahkan tombol 'Share Family Link' di Family Detail (hanya tampil jika

isMember = true)

•  Buat deep link string + tampilkan Android Sharesheet via

Intent.ACTION_SEND

•  Subscribe FCM token di AuthRepository saat login → POST

/api/notifications/subscribe

•  Unsubscribe FCM token saat logout → POST /api/notifications/unsubscribe

Anggota C

•  Tambahkan Room entity FavoriteLocationEntity: id, name, description,

userId, latitude, longitude, createdAt

•  Tambahkan relasi FavoriteLocationPhotoEntity: id, locationId, filePath
•  Long press listener di osmdroid map → munculkan

MarkLocationBottomSheet

•  MarkLocationBottomSheet: form nama, deskripsi, foto (kamera + galeri via

ActivityResultLauncher)

•  Simpan foto ke internal storage (filesDir), simpan path ke Room DB
•  BroadcastReceiver untuk battery: daftarkan
ACTION_BATTERY_CHANGED di Service

Week 2: 15–21 Mei 2026 — Integrasi Map, Notifikasi, Responsif

WEEK 2  15–21 Mei 2026 | Integrasi Fitur Utama

Anggota A

•  Pastikan foto profil tampil di semua halaman yang return data user (Home,

Map popup, Family Detail)

•  OWASP M4: tambahkan input validation di form login, create family, mark

location

•  OWASP M8: pastikan HTTPS digunakan, cek network security config
•  OWASP M9: verifikasi token disimpan di EncryptedSharedPreferences

(bukan plain SharedPreference)

•  Lengkapi openapi.yml dengan semua endpoint Tubes 2 dalam format

OpenAPI 3.0

•  Responsive Profile: buat layout land/profile_fragment.xml, pastikan state

nama + foto terjaga

Anggota B

•  Tambahkan 'Send Message' ke family dari Family Detail → bottom sheet

input pesan → POST /api/notifications/send

•  Tambahkan 'Send Greeting' ke anggota individual dari user info popup →

POST /api/notifications/greeting

•  Receive notifikasi saat app di foreground: override onMessageReceived() di

FirebaseMessagingService

•  Tampilkan notifikasi via NotificationManager dengan channel yang sesuai
•  Responsive Home: buat layout landscape untuk Home (horizontal

RecyclerView menyesuaikan orientasi)

•  Responsive Family Detail: pastikan member list tetap tampil dengan baik di

landscape

Anggota C

•  Tampilkan marked location sebagai marker berbeda di peta (warna/icon

berbeda dari marker user)

•  Klik marker lokasi favorit → tampilkan detail popup (nama, deskripsi, foto)
•  Edit lokasi: preisi BottomSheet, update Room DB, kelola foto lama
•  Hapus lokasi: konfirmasi dialog, hapus dari Room DB, hapus semua foto

dari filesystem

•  Background WS: implementasi LocationService (ForegroundService) yang

maintain koneksi WS meski app tertutup

•  Toggle isLocationSharingEnabled dari Anggota A: kondisikan apakah kirim

payload WS atau tidak

•  Recenter button: klik → animasi ke lokasi user saat ini
•  Responsive Map: pastikan map dan kontrol-kontrol tetap usable di

landscape

Week 3: 22–28 Mei 2026 — Polish, OWASP, Bonus

WEEK 3  22–28 Mei 2026 | Polish + Bonus Prioritas Tinggi

Anggota A

•  Finalisasi OWASP: dokumentasi analisis M4/M8/M9 di README (teks +

screenshot jika perlu)

•  Perbaiki hasil review OWASP: pastikan error tidak expose info sensitif ke

user

•  Bonus Analytics (B1): implementasi halaman Analytics → hitung jarak dari

location history di Room DB

•  Analytics: daily distance graph (bar chart dengan MPAndroidChart atau

Canvas), total/avg/active days

•  Analytics: export CSV (location history + analytics summary) via

ContentResolver ke Downloads

•  Finalisasi openapi.yml — semua endpoint termasuk WebSocket contract

description

Anggota B

•  Bonus QR Code (B2): generate QR dari deep link string dengan ZXing

library

•  Tampilkan preview QR di dialog/bottom sheet dalam app
•  Share QR code sebagai gambar PNG via Android Share Sheet
•  Pastikan scan QR → buka FamilyDetailFragment via deep link
•  Polish fitur Share Family: handle edge case jika user bukan member saat

buka link

•  Test end-to-end: buka link dari WhatsApp/Telegram → aplikasi terbuka di

Family Detail

Anggota C

•  Bonus Customizable Icon (B3): implementasi halaman Customize Pin
•  Tampilkan pilihan pin (Avatar, Pin Point, Lizard, Star, Moon, Smile) dari URL

assets

•  Download pin via ForegroundService dengan progress di

NotificationManager

•  Simpan path pin yang dipilih ke Room DB, render di Map sebagai marker

user

•  Test LocationService: matikan app → cek marker user masih update di HP

lain

•  Semua: Checkpoint sinkronisasi — demo bersama semua fitur wajib

Week 4: 29 Mei – 7 Juni 2026 — Bug Fix, README & Submission

29
Mei(Jumat)

30
Mei(Sabtu)

1 Jun(Senin)

[Semua] Merge semua branch ke main — resolusi conflict bersama
[Semua] End-to-end integration test: login → profile → map → mark lokasi → notif →
share → logout
[Semua] Uji deep link dari perangkat lain

[Semua] Bug fix: error handling audit tiap API call (try-catch + Result<T>)
[Anggota A] Finalisasi OWASP README
[Anggota B] Pastikan notif diterima saat app terminated
[Anggota C] Pastikan foto terhapus dari filesystem saat lokasi dihapus

[Semua] Test scenario edge case: rotate screen di setiap halaman, pastikan state
terjaga
[Semua] Test tanpa koneksi: pastikan UI tidak crash
[Semua] Accessibility Testing (B5): install scanner, scan semua halaman, screenshot
suggestions

2–3
Jun(Sel–Ra
b)

[Semua] Perbaiki suggestions Accessibility Scanner
[Semua] Screenshot semua halaman portrait + landscape untuk README (folder
screenshot/)
[Semua] Lengkapi README: deskripsi, library + kegunaan, tabel pembagian kerja,
estimasi jam

4–6
Jun(Kam–S
ab)

7
Jun(Minggu)
⚠

[Semua] Final build check: clean build, install fresh di emulator + HP fisik tanpa crash
[Semua] Pastikan openapi.yml ada di ROOT repository
[Semua] Buat GitHub Release: git tag -a v2.0.0, push tag, buat release di GitHub

[HARD DEADLINE] 21:00 WIB — Submit sebelum jam ini!
[Semua] Pastikan tag release TIDAK KOSONG dan berisi kode yang ingin
dikumpulkan
[Semua] Tidak perlu menyertakan APK, cukup release tag

4. Perubahan Setup dari Milestone 1

4.1 Ubah applicationId (WAJIB PERTAMA)

Buka app/build.gradle.kts, cari baris applicationId dan ubah ke:

applicationId = "com.labpro.mad"

Pastikan juga Package Name di seluruh source file (gunakan Refactor → Rename di Android Studio)
atau biarkan package name source tetap, hanya applicationId yang berubah. Setelah ganti, lakukan
Clean Build.

4.2 Setup Firebase (google-services.json)

1. Download google-services.json dari link yang disediakan asisten.

2. Letakkan file di folder app/ (sejajar dengan build.gradle.kts).

3. Tambahkan plugin dan dependency berikut:

// build.gradle.kts (Project level) - plugins {}
id("com.google.gms.google-services") version "4.4.1" apply false
// build.gradle.kts (App level) - plugins {}
id("com.google.gms.google-services")
// dependencies {}
implementation(platform("com.google.firebase:firebase-bom:33.0.0"))
implementation("com.google.firebase:firebase-messaging-ktx")

4.3 Tambahan Dependencies Baru

// Photo handling
implementation("androidx.activity:activity-ktx:1.8.2") // ActivityResultLauncher
// QR Code (Bonus B2)
implementation("com.google.zxing:core:3.5.3")
implementation("com.journeyapps:zxing-android-embedded:4.3.0")
// Chart untuk Analytics (Bonus B1)
implementation("com.github.PhilJay:MPAndroidChart:v3.1.0")

4.4 AndroidManifest.xml — Tambahan Baru

<uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<!-- Deep link intent-filter di MainActivity -->
<intent-filter>
    <action android:name="android.intent.action.VIEW" />
    <category android:name="android.intent.category.DEFAULT" />
    <category android:name="android.intent.category.BROWSABLE" />
    <data android:scheme="nimons360" android:host="family" />
</intent-filter>
<!-- Foreground Service untuk background WS + download pin -->
<service android:name=".service.LocationService" android:foregroundServiceType="location"
/>
<service android:name=".service.PinDownloadService"
android:foregroundServiceType="dataSync" />

<!-- Firebase Messaging Service -->
<service android:name=".service.NimonsFirebaseService" android:exported="false">
    <intent-filter>
        <action android:name="com.google.firebase.MESSAGING_EVENT" />
    </intent-filter>
</service>

5. Fondasi Teknis Baru

5.1 Firebase Messaging Service

Buat file NimonsFirebaseService.kt di folder service/. Kelas ini menangani 2 hal: refresh token FCM
dan terima notifikasi saat app berjalan.

class NimonsFirebaseService : FirebaseMessagingService() {
    override fun onNewToken(token: String) {
        // Kirim token baru ke server jika user sudah login
        val savedToken = TokenManager(this).getToken()
        if (savedToken != null) {
            CoroutineScope(Dispatchers.IO).launch {

RetrofitClient.create(savedToken).subscribeNotification(FcmTokenRequest(token))
            }
        }
    }
    override fun onMessageReceived(message: RemoteMessage) {
        val prefs = NotificationPrefs(this)
        if (!prefs.isEnabled()) return // Jika user matikan notif, skip
        val body = message.notification?.body ?: message.data["message"] ?: return
        showNotification(body)
    }
}

5.2 LocationService (ForegroundService)

Service ini menjaga koneksi WebSocket tetap hidup meski aplikasi ditutup, serta mengirim
update_presence setiap 1 detik.

class LocationService : Service() {
    private var webSocket: WebSocket? = null
    private val handler = Handler(Looper.getMainLooper())
    private val sendRunnable = object : Runnable {
        override fun run() {
            val prefs = LocationSharingPrefs(this@LocationService)
            if (prefs.isEnabled()) sendPresenceUpdate()
            handler.postDelayed(this, 1000L)
        }
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(NOTIF_ID, buildForegroundNotification())
        connectWebSocket()
        handler.post(sendRunnable)
        return START_STICKY
    }
}

5.3 BatteryReceiver (BroadcastReceiver)

Untuk mendapatkan status baterai wajib menggunakan BroadcastReceiver, bukan polling.

class BatteryReceiver : BroadcastReceiver() {
    var batteryLevel: Int = 100
    var isCharging: Boolean = false
    override fun onReceive(context: Context, intent: Intent) {
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
        batteryLevel = (level * 100 / scale.toFloat()).toInt()
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
        isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING
               || status == BatteryManager.BATTERY_STATUS_FULL
    }
}
// Daftarkan di LocationService:
val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
registerReceiver(batteryReceiver, filter)

5.4 Room DB — Tambahan Entity Baru
@Entity(tableName = "favorite_locations")
data class FavoriteLocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val name: String,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "location_photos")
data class LocationPhotoEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val locationId: Int,  // Foreign key ke FavoriteLocationEntity
    val filePath: String  // Path absolut di internal storage
)

Update AppDatabase: tambahkan kedua entity baru, naikkan version ke 2, sertakan migration atau
fallbackToDestructiveMigration() untuk pengembangan.

5.5 Handle Deep Link
// Di MainActivity.kt
override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    handleDeepLink(intent)
}
override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    handleDeepLink(intent)

}
private fun handleDeepLink(intent: Intent) {
    val data = intent.data ?: return
    if (data.scheme == "nimons360" && data.host == "family") {
        val familyId = data.pathSegments.firstOrNull()?.toIntOrNull() ?: return
        val code = data.getQueryParameter("code") ?: ""
        // Navigate ke FamilyDetailFragment dengan familyId + code
        navController.navigate(R.id.familyDetailFragment,
            bundleOf("familyId" to familyId, "familyCode" to code))
    }
}

6. Keputusan
Teknis
Penting
(Tambahan
Tubes 2)

Komponen

Pilihan

Alasan

Push Notification

Firebase Cloud Messaging
(FCM)

applicationId

com.labpro.mad

Disediakan oleh asisten via
google-services.json, terintegrasi dengan
backend

WAJIB — google-services.json dikonfigurasi
untuk ID ini

Deep Link Scheme

nimons360://family/<id>?cod
e=XXX

Custom scheme sesuai spek, tidak perlu
App Links (HTTPS)

Foto Profil

Foto Lokasi

Background
Location

Battery Status

QR Code (Bonus)

Multipart upload ke POST
/api/me/photo

Disediakan di API contract Tubes 2, max
500 KB

Internal Storage (filesDir) +
Room DB path

Privat, tidak perlu
READ_EXTERNAL_STORAGE, simpan
path di Room

ForegroundService (sticky)
+ WS

Foreground agar tidak dikill Android, kirim
payload tiap 1 detik

BroadcastReceiver
ACTION_BATTERY_CHANG
ED

ZXing
(journeyapps/zxing-android-
embedded)

Wajib sesuai spek Tubes 2, bukan polling
via BatteryManager API

Library paling matang untuk Android QR
generation + scan

Chart (Bonus)

MPAndroidChart

Mendukung bar/line chart seperti mockup
figma Analytics

Responsive

ViewModel +
savedInstanceState

State survive rotate, layout terpisah di
res/layout-land/

7. Jebakan Umum & Cara Menghindarinya

JEBAKAN 1 — applicationId Salah — FCM Tidak Berfungsi

•  google-services.json dikonfigurasi untuk com.labpro.mad — jika applicationId berbeda,

Firebase tidak akan terhubung

•  Ganti applicationId di build.gradle.kts SEBELUM mulai coding fitur baru
•
Jangan sampai baru ganti di hari terakhir karena bisa break banyak hal
•  Lakukan Clean Build setelah ganti applicationId

JEBAKAN 2 — FCM Token Tidak Di-Unsubscribe Saat Logout

•

Jika token tidak dihapus saat logout, akun lain yang login di HP yang sama akan tetap
menerima notifikasi akun sebelumnya

•  Panggil POST /api/notifications/unsubscribe SEBELUM clearToken() saat logout
•  Di onNewToken() juga perlu cek apakah user sedang login sebelum kirim token ke server

JEBAKAN 3 — Foto Tidak Dihapus dari Filesystem saat Lokasi Dihapus

•  Room DB hanya menyimpan path — menghapus entity dari DB tidak otomatis menghapus file

fisiknya

•  Sebelum delete dari Room: ambil semua LocationPhotoEntity → hapus setiap file via

File(path).delete()

•  Gunakan transaksi: hapus file dulu, baru hapus dari DB untuk konsistensi
•  Test: hapus lokasi → cek filesDir apakah foto benar-benar hilang

JEBAKAN 4 — State Hilang saat Rotate (Responsive)

•  Rotasi layar menyebabkan Activity recreate — data yang tidak disimpan di ViewModel akan

hilang

•  Semua data UI harus di ViewModel (LiveData/StateFlow), bukan di local variable Fragment
•  Untuk form input yang belum submit, gunakan savedInstanceState atau store di ViewModel
•  Test wajib: isi form → rotate → pastikan semua value masih ada

JEBAKAN 5 — LocationService Dikill Android (Background WS Terputus)

•  Android agresif dalam kill background service — gunakan START_STICKY agar restart

otomatis

•  Gunakan startForeground() dengan notifikasi persistent agar sistem tidak kill service
•  Tambahkan FOREGROUND_SERVICE permission di manifest dan

foregroundServiceType="location"

•  Test: minimize app selama 5+ menit, cek apakah marker user masih update di HP lain

JEBAKAN 6 — Notifikasi Tidak Muncul saat App Terminated

•  Saat app terminated, FCM langsung menampilkan notifikasi dari notification payload (bukan

onMessageReceived)

•  Untuk handle data payload saat app terminated, check getIntent().extras di

MainActivity.onCreate()

•  Pastikan channel notifikasi dibuat sebelum app pertama kali menampilkan notifikasi
•  Test di 3 kondisi: foreground, background, dan terminated (force stop)

JEBAKAN 7 — OWASP Dikerjakan di Detik Terakhir

•  Dokumentasi OWASP M4/M8/M9 butuh analisis menyeluruh — jangan ditunda ke hari H
•  M4 (Input Validation): cek semua form apakah sudah ada validasi client-side
•  M8 (Security Misconfiguration): cek network security config, pastikan cleartext traffic diblokir
•  M9 (Insecure Data Storage): verifikasi token di EncryptedSharedPreferences, bukan plain

SharedPreference

8. Panduan Fitur Bonus

B1 — Analytics  [Prioritas 1 — Sedang]

•  Simpan location history ke Room DB setiap WS update_presence diterima: timestamp, lat, lng,

userId

•  Hitung jarak antar titik berurutan menggunakan formula Haversine
•  Tampilkan: total distance (km), avg/day, active days (hari ada minimal 1 update lokasi), monthly

avg

•  Bar chart per hari dalam 1 bulan menggunakan MPAndroidChart BarChart
•  Recent locations: ambil 10 entry terakhir dari location history
•  Export CSV: format bebas, minimal berisi tanggal, lat, lng, distance untuk tiap titik

B2 — Share Family via QR Code  [Prioritas 2 — Mudah]

•  Tambahkan opsi 'Share via QR Code' di Family Detail (hanya untuk member)
•  Generate QR dari string: nimons360://family/<familyId>?code=<familyCode>
•  Gunakan ZXing: BarcodeEncoder().encodeBitmap(content, BarcodeFormat.QR_CODE, 512,

512)

•  Tampilkan preview QR dalam dialog/bottom sheet
•  Share sebagai gambar: simpan Bitmap ke cache, buat URI via FileProvider, share via

Intent.ACTION_SEND

B3 — Customizable Icon  [Prioritas 3 — Sedang-Berat]

•  Buat halaman Customize Pin (dari menu Profile → Customize Pin)
•  Tampilkan 6 pilihan pin: Avatar (inisial), Pin Point, Lizard, Star, Moon, Smile
•  Download pin dari URL assets: https://mad.labpro.hmif.dev/assets/pin/<name>.png
•  Download via ForegroundService: PinDownloadService dengan progress di

NotificationManager

•  Setelah download selesai, pin dapat dipilih dan tersimpan di SharedPreference sebagai path

lokal

•  Di halaman Map, render marker user menggunakan custom bitmap dari file yang dipilih

B4 — Share Story Instagram  [Prioritas 4 — Berat]

•  Butuh Meta Developer account dan Facebook SDK (bukan sekadar implicit intent)
•  Ambil screenshot halaman Map menggunakan View.drawToBitmap() atau PixelCopy API
•  Gunakan Facebook SDK ShareStoryContent untuk post ke Instagram Story
•  Kerjakan HANYA jika semua fitur wajib dan bonus lain sudah stabil sempurna

B5 — Accessibility Testing  [Prioritas 5 — Setelah Selesai (Bersama)]

Install Accessibility Scanner dari Google Play Store di HP/emulator

•
•  Scan setiap halaman aplikasi — screenshot semua suggestions yang muncul
•  Dokumentasikan di README: gambar 'before' dengan suggestions terlihat
•  Perbaiki satu per satu: biasanya contrast ratio teks, touch target size, content description icon

•  Screenshot ulang setiap halaman setelah perbaikan — pastikan 0 suggestions
•  Dokumentasikan di README: list perbaikan yang dilakukan per halaman

9. Panduan Implementasi Responsive

9.1 Cara Membuat Layout Landscape

Untuk setiap Fragment yang perlu layout landscape, buat file XML baru di folder res/layout-land/
dengan nama yang sama:

res/layout/fragment_profile.xml        ← portrait (sudah ada)
res/layout-land/fragment_profile.xml   ← landscape (buat baru)

Android secara otomatis menggunakan layout-land saat orientasi landscape. Tidak perlu kode
tambahan untuk switch layout.

9.2 Menjaga State saat Rotate

Semua data UI harus disimpan di ViewModel, bukan di Fragment. Saat rotate, ViewModel tidak
destroyed — data tetap ada.

class ProfileViewModel : ViewModel() {
    val userName = MutableLiveData<String>()
    val profileImageUri = MutableLiveData<Uri?>()
    // Fragment hanya observe, tidak menyimpan data
}

Untuk input form (EditText) yang belum disubmit, simpan di savedInstanceState:

override fun onSaveInstanceState(outState: Bundle) {
    outState.putString("input_name", binding.editName.text.toString())
}

9.3 Halaman Wajib Responsive

Halaman

Login

Profile

Home

Catatan Layout Landscape

Form di kanan, logo di kiri (two-column)

Avatar + info di kiri, settings di kanan

PIC

Anggota A

Anggota A

My Families grid 2 kolom, Discover di kanan

Anggota B

Family Detail

Header di kiri, member list di kanan

Map

Map penuh, kontrol mengecil / overlay

Families List

Grid 2 kolom untuk daftar family

Anggota B

Anggota C

Anggota C

Mark Location BS

Bottom sheet menyesuaikan tinggi landscape

Anggota C

10. Referensi & Link Penting

10.1 API Endpoints Baru

Method

POST

POST

POST

POST

POST

PATCH

GET

Endpoint
/api/me/photo

/api/notifications/subsc
ribe

/api/notifications/unsub
scribe
/api/notifications/send

/api/notifications/greet
ing
/api/me

Keterangan

Upload foto profil (multipart, max 500 KB)

Daftarkan FCM token device

Hapus FCM token device

Kirim notif broadcast ke semua member family

Kirim greeting ke 1 member tertentu

Update fullName (sudah ada, masih dipakai)

/api/families/:familyId

Detail family (untuk handle deep link)

10.2 Link Penting

•  Backend Repository: https://github.com/Labpro-22/if3210-backend-2026
•  Firebase Console: https://console.firebase.google.com
•  Foreground Services Guide: developer.android.com/guide/components/foreground-services
•  FCM Android Setup: firebase.google.com/docs/cloud-messaging/android/client
•  Deep Links Guide: developer.android.com/training/app-links/deep-linking
•  ActivityResult API (kamera/galeri): developer.android.com/training/basics/intents/result
•  MPAndroidChart: github.com/PhilJay/MPAndroidChart
•  ZXing Android: github.com/journeyapps/zxing-android-embedded
•  QnA IF3210 MAD 2025/2026: (lihat link di spek tugas)
•  Figma Reference: (lihat link di spek tugas)
•  google-services.json:

https://drive.google.com/drive/folders/1YeiTmtiWbPcLCvf57sUjPcJD4TXzY8Vf

🌟  Selamat mengerjakan!  🌟


