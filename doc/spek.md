Tugas Besar 2 - Android

IF3210 Pengembangan Aplikasi

Piranti Bergerak

Aplikasi Nimons360

Rilis: 7 Mei 2026 19:00 WIB

Deadline: 7 Juni 2026 21:00 WIB

Teknik Informatika
Sekolah Teknik Elektro dan Informatika
Institut Teknologi Bandung

2026

Latar Belakang

“Nimons360, aplikasi untuk para Nimons agar tidak kehilangan keluarganya serta demi keselamatan umat

Nimons di bumi“

Di dunia Nimons yang penuh warna dan kekacauan yang menggemaskan, Gro kembali

memiliki ide besar. Setelah sukses dengan Nimonspedia, Gro menggunakan uang hasil

ecommerce  dengan  menonton  ﬁlm  buatan  sahabat  lamanya  yaitu  Fast  &  Nefario-us.

Kini  ia  menyadari  satu  masalah  yang  jauh  lebih  penting  dari  sekadar  jual  beli.

Keamanan dan kebersamaan keluarga Nimons.

Setiap  hari,  para  Nimons  sibuk dengan aktivitas mereka masing-masing. Kebin sering

tersesat saat mencoba mencari pisang terenak di kota, Stewart tiba-tiba hilang karena

mengikuti  suara  musik,  sementara  Pop  dan  Toto  justru sibuk bermain tanpa memberi

kabar.  Bahkan  Luiy,  ahli  logistik,  kewalahan  melacak  keberadaan  mereka  semua.

Menjaga sebuah keluarga yang isinya ratusan Nimons tidaklah mudah.

Gro  menyadari  bahwa  di  dunia  yang  serba  cepat  ini,  komunikasi  tradisional  dan

teriakan  "BEE-DO-BEE-DO"  saja  tidak  cukup.  Mereka  butuh  sesuatu  yang  mobile,

real-time, dan tentunya, lebih mengutamakan keselamatan anggota keluarga. Dengan

perlahan,  Gro  berdiri  dari  kursinya,  menatap  layar  yang  masih  menampilkan  adegan

terakhir Fast & Nefario-us, lalu berkata dengan nada penuh tekad, “Kalau mereka bisa

melacak mobil super cepat, aku juga harus bisa melacak para Nimons.”

Dan dari situlah, sebuah ide besar mulai terbentuk sebuah aplikasi mobile yang bukan

hanya pintar, tapi juga mementingkan keselamatan, untuk seluruh keluarga Nimons.

"Nimons360, because losing your family up is more despicable than losing your holiday with Tubes"

Changelog

31 Maret 2025 09:34 WIB: Klariﬁkasi auto ﬁll lokasi pada bottom sheet.

Tujuan

Tujuan dari tugas besar ini adalah

1.  Mahasiswa memahami prinsip dasar dalam pengembangan aplikasi Android

2.  Mahasiswa  mampu  bekerja  sama  dalam  konteks  pengembangan  aplikasi

Android

3.  Mahasiswa mampu mempresentasikan aplikasi yang dibuat

4.  Mahasiswa  memahami  dan  mampu menjelaskan alasan dibalik pengembangan

aplikasi

Spesiﬁkasi Aplikasi

Berikut adalah spesiﬁkasi yang harus diimplementasi:

1.  Map Extended

Fitur map yang sudah diimplementasikan sebelumnya sekarang terdapat beberapa ﬁtur

baru, yaitu :

●  Pengguna dapat melakukan long press pada map untuk membuka bottom sheet

yang dapat :

a.  Menandai  lokasi  sebagai  marked.  Field  latitude  dan  longitude  pada

bottom  sheet  langsung  otomatis  terisi  berdasarkan  lokasi  yang  dipilih

dengan  long  press.  Ada  pula  opsi  untuk  menggunakan lokasi pengguna

saat ini.

b.  Membuka Google Maps untuk navigasi menuju lokasi tersebut.

●  Lokasi  yang  dimark  minimal  berisi  nama  lokasi,  deskripsi,  dan  foto-foto

mengenai  lokasi  tersebut.  Foto  dapat  berasal  dari  galeri  ataupun  kamera

pengguna.  Lokasi  yang  dimark  akan  terlihat  di  maps  dan  dapat  di  klik  dan

memunculkan  detail  lokasi  tersebut.  Lokasi  tersebut  dapat  di  edit  dan  di

hapus.

●  Penyimpanan lokasi ini wajib dilakukan di local menggunakan sqlite. Sedangkan

foto  pada  ﬁlesystem.  Lokasi  dapat  disimpan  tanpa  adanya  foto. Pastikan foto

terhapus semua pada ﬁlesystem saat lokasi dihapus.

●  Pengiriman  lokasi pengguna ke server backend dapat dilakukan ketika aplikasi

sedang tertutup.  Silakan gunakan koneksi WS yang sama dengan milestone 1.

●  Pastikan map dapat melakukan recenter ke lokasi pengguna, map juga dapat di

zoom dan drag.

●  Terdapat  tambahan  spesiﬁkasi  pula  bahwa  untuk  mendapatkan  status  baterai

wajib  diambil  menggunakan  Broadcast  Receiver

(bukan  polling  via

BatteryManager  API).  Jika  di  Tubes  1  sudah menggunakan BroadcastReceiver,

lanjutkan. Jika belum, lakukan perubahan ini.

2.  Notiﬁkasi

●  Fitur  notiﬁkasi memungkinkan pengguna untuk mengirim dan menerima pesan

kepada  anggota

family  dalam  bentuk  push  notiﬁcation.  Pengguna  dapat

mengirim  pesan  secara  manual  maupun  menggunakan  pesan  cepat  (greeting

otomatis tergantung waktu) seperti Good Morning, Good Afternoon, dan Good

Night  melalui  tampilan  bottom  sheet  seperti  pada  ﬁgma.  Silakan  gunakan

kreativitas kalian dalam mengembangkan tampilan dan variasi pesan.

●  Aplikasi  juga  harus  dapat  menerima  notiﬁkasi  baik  saat  aplikasi  sedang  dibuka

maupun  saat

tertutup  dan

terminated.  Notiﬁkasi  yang  diterima  minimal

menampilkan isi pesan.

●  Selain itu, pengguna harus dapat mengatur preferensi notiﬁkasi (aktif / nonaktif).

Jika notiﬁkasi dinonaktifkan, pengguna tidak akan menerima notiﬁkasi apapun.

●  Gunakan  google-services.json  yang  disediakan

(jangan

lupa  gunakan

applicationId   yang  sama  yaitu  com.labpro.mad  ).  google-services.json dapat

diakses pada link berikut ini.

-  https://drive.google.com/drive/folders/1YeiTmtiWbPcLCvf57sUjPcJD4TXz

Y8Vf

●  Backend API yang disediakan hanya akan menyimpan 1 FCM token untuk 1 user

●  Terdapat  4  endpoint API untuk notiﬁkasi. Dapat diakses pada REST API berikut

Subscribe  Device  Token,  Unsubscribe  Device  Token,  Send  Family  Notiﬁcation

(Broadcast), Send Greeting to Family Member

●  Simpan state bahwa user menyalakan notiﬁkasi pada Shared Preference. State

yang di maksud ini ada pada menu proﬁl.

3.  Upload proﬁle photo

●  Pada  halaman  proﬁle,  pengguna  dapat  mengupload  foto  mereka  dengan

mengklik tombol edit berbentuk lingkaran pada proﬁl mereka.

●  Foto bisa dipilih melalui ﬁle system lokal atau pun mengambil langsung dengan

kamera.

●  Untuk mengupload foto dapat menggunakan API berikut ini Upload Proﬁle Photo

●  Pastikan untuk menampilkan foto proﬁl pengguna lain saat pengguna tersebut

ditampilkan  setiap  menerima  response  dari  API.  Perhatikan  bahwa  setiap

response yang mengembalikan data user memiliki response ﬁeld image url.

●  Ada  pula  tambahan  toggle  untuk  membagikan  lokasi untuk privasi pengguna.

Jika  toggle  mati,  maka  pengguna tersebut tidak akan mengirimkan lokasinya ke

anggota keluarga lainnya. Catatan bahwa ini wajib dan tidak ditampilkan di ﬁgma.

●  Pada halaman ini juga terdapat tombol untuk mengakses halaman customize pin

dan analytics jika mengerjakan bonus.

4.  Share Family

Fitur  ini  memungkinkan  pengguna  untuk  mengundang  anggota  baru ke dalam sebuah

family  melalui  sebuah  link  yang  dapat  dibagikan.  Ketika  link  tersebut  diklik  oleh

penerima,  aplikasi  akan  terbuka  secara  langsung  menuju  halaman  detail  family

tersebut.

●  Tombol Share Family Link tersedia di halaman detail family (seperti yang terlihat

di Figma).

●  Hanya anggota dari sebuah family yang dapat membagikan link family tersebut.

●  Aplikasi membuat deep link dengan format:

nimons360://family/<family_id>?code=ABC123

●  Deep  link  tersebut secara otomatis tertempel di Android Sharesheet, sehingga

pengguna  bebas  memilih  kanal  aplikasi  yang  akan  digunakan  untuk  berbagi

(WhatsApp,  LINE,  Telegram,  dll).  Format  pesan  yang  akan  dibagikan

dibebaskan.

(Contoh Android Sharesheet yang muncul)

●  Pengguna  yang menerima dan membuka link tersebut akan diarahkan langsung

ke  halaman  detail  family  di  dalam  aplikasi.  Informasi  family  didapatkan  dari

endpoint:

 GET /api/families/:familyId

●  Jika  penerima  belum  menjadi  anggota,  halaman  detail  akan  menampilkan  opsi

untuk bergabung menggunakan family code.

5.  Responsive

-  Fitur ini wajib dikerjakan dengan minimal terdapat layout portrait dan landscape

untuk seluruh tampilan layar.

-  Perhatikan  value  yang  terdapat  pada  layar  tidak  boleh  hilang  saat  adanya

pertukaran layout.

6.  OWASP

OWASP Top 10 Mobile adalah daftar sepuluh kerentanan keamanan yang paling umum

ditemukan pada aplikasi mobile. Kerentanan ini dikeluarkan oleh Open Web Application

Security  Project  (OWASP),  sebuah  organisasi  nirlaba  yang  berfokus  pada  keamanan

perangkat  lunak.  Daftar  ini  bertujuan  untuk  meningkatkan  kesadaran  akan  ancaman

keamanan  yang  ada  dalam  pengembangan  aplikasi  mobile,  sehingga  pengembang

dapat mengambil langkah-langkah untuk mengurangi risiko keamanan.

Dari 10 kerentanan pada tahun 2024, terapkan minimal 2 praktik keamanan berikut ini:

-

Input validation pada form (login, create family, dan lainnya)

-  Penyimpanan data sensitif secara aman (auth token)

-  Penggunaan koneksi aman (HTTPS enforcement)

-  Error handling tanpa mengekspos informasi sensitif

Kemudian analisislah keamanan aplikasi kalian berdasarkan 3 kerentanan berikut:

a.  M4: Insuﬃcient Input/Output Validation

b.  M8: Security Misconﬁguration

c.  M9: Insecure Data Storage

Setelah  melakukan  analisis,  cobalah  untuk  melakukan  perbaikan  pada  aplikasi  kalian

jika  ada.  Dokumentasikan  analisis  dan  perbaikan  pada  aplikasi  kalian  di  README.

Dokumentasi  diperkenankan  dalam  bentuk  teks,  gambar,  dan/atau  video.  Gunakan

asumsi bahwa server tidak aman dan tidak ada hacker yang langsung mengakses

API server sehingga segala validasi dilakukan melalui client-side.

7.  OpenAPI

-  Buatlah  spesiﬁkasi  OpenAPI  untuk  setiap  kontrak  REST  API  (tidak  termasuk

Websocket).

-  Gunakan format .yml untuk spesiﬁkasinya.

-  Buat dalam ﬁle openapi.yml dan di letakkan pada root repository.

Spesiﬁkasi Bonus

1.  Share Story Instagram

Aplikasi  dapat  melakukan  share story ke instagram sambil otomatis mengambil

tangkapan  layar  pada  halaman  map.  Anda  akan  perlu  membuat  akun  meta  untuk

mengimplementasikan  ﬁtur  ini.  Kriteria  ﬁtur  ini  selesai  adalah  jika  berhasil  membuat

story instagram dengan otomatis memunculkan tangkapan layar halaman map sampai

story tersebut berhasil dibuat.

2.  Analytics

●  Fitur  analytics  dapat  mengacu  ke  tampilan  pada  ﬁgma.  Tampilan  yang  harus

kalian  kerjakan  tidak  harus  sama  persis  seperti  ﬁgma,  namun  isi  kontennya

minimal  harus  menyesuaikan  dengan  yang ada di ﬁgma, yaitu monthly distance

average, total distance, daily distance average, active days, daily distance graph

(per  month),  recent  locations  (history).  Pengecualian  terhadap  tampilan  graph,

tampilan graph wajib menyerupai tampilan yang ada di ﬁgma.

●  Fitur lainnya yang wajib ada adalah ﬁtur export CSV. Data yang harus di export

berupa  location  history  dan  analytics.  Silakan  gunakan  kreasi  kalian  dalam

menyusun bentuk data pada CSV.

3.  Share Family via QR Code

Sebagai  alternatif,  pengguna

juga  dapat  membagikan

family  secara

luring

menggunakan QR code. QR code di-generate dari deep link yang sama yaitu:

nimons360://family/<family_id>?code=ABC123

Tampilan  preview  QR  code  ditampilkan  di  dalam  aplikasi.  QR  code  dapat  di-share

melalui  Android  Share  Sheet  dalam  format  gambar  (PNG  atau  JPG). Penerima cukup

memindai  QR  code  untuk  langsung  diarahkan  ke  halaman  detail  family  di  dalam

aplikasi.   Fitur  ini  merupakan  ﬁtur  bonus  jadi  implementasikan  bisa  diubah  sesuai

kreativitas  kalian  masing-masing,  misalnya  nama  family  ditampilkan  di  bawah  QR

code. Implementasi UI juga dibebaskan.

4.  Customizable icon

●  Pada  halaman  Customize  Pin,  pengguna  ditampilkan  beberapa  jenis  pin  yang

dapat diunduh. Custom pin ini akan muncul pada halaman map.

●  Proses  pengunduhan

ini  wajib  menggunakan

foreground  service  dan

menampilkan loading bar pada notiﬁkasi android.

●  Setelah selesai diunduh, pin tersebut dapat dipilih.

●  Custom pin bersifat lokal dan tidak dapat dilihat pengguna lain di map.

●  Berikut ini url untuk setiap pin yang bisa dicustomize.

a.  https://mad.labpro.hmif.dev/assets/pin/lizard.png

b.  https://mad.labpro.hmif.dev/assets/pin/moon.png

c.  https://mad.labpro.hmif.dev/assets/pin/redpin.png

d.  https://mad.labpro.hmif.dev/assets/pin/smile.png

e.  https://mad.labpro.hmif.dev/assets/pin/star.png

5.  Accessibility Testing

Accessibility  Scanner  adalah  kakas  yang  dikembangkan  oleh  Google  dan

digunakan  untuk  memindai  antarmuka  pengguna  aplikasi  untuk  memberikan

rekomendasi  terkait  cara  meningkatkan  aksesibilitas  aplikasi.  Accessibility  Scanner

memungkinkan  siapa  saja,  tidak  hanya  developer,  untuk  dapat  dengan  cepat  dan

mudah  mengidentiﬁkasi  berbagai  peningkatan  aksesibilitas  umum;  misalnya,

memperbesar target sentuh kecil, meningkatkan kontras untuk teks dan gambar, serta

menyediakan deskripsi konten untuk elemen graﬁs yang tidak berlabel.

Dengan  meningkatkan  aksesibilitas  aplikasi,  pengembang  dapat  menjangkau

audiens yang lebih luas dan memberikan pengalaman yang lebih inklusif, terutama bagi

pengguna penyandang disabilitas. Peningkatan aksesibilitas sering kali mengarah pada

peningkatan kepuasan pengguna, rating aplikasi, dan retensi pengguna.

Kerjakan bonus ini setelah aplikasi kalian selesai dikembangkan. Tampilkan

pada  README  halaman  suggestion  sebelum aplikasi kalian diperbaiki seperti gambar

dibawah ini.

Setelah  itu,  lakukan  perbaikan  berdasarkan  suggestion  yang  diberikan  hingga

tidak  ada  lagi  suggestion  yang  ada.  Tampilkan  pada  README  bukti  tangkapan

layarnya.  Selain  itu,  dokumentasikan  juga  perbaikan  apa  saja  yang  sudah  kalian

lakukan.

Batasan Aplikasi

Berikut adalah batasan implementasi dari aplikasi:

1.  Referensi daftar halaman dapat dilihat melalui Figma. Informasi yang ditampilkan

minimal  sesuai  dengan  yang  ada  di  Figma,  tetapi  boleh  ditambah  dan diubah.

Halaman tidak harus persis seperti ﬁgma. Silahkan berkreasi sendiri.

2.  Minimum SDK: Android 11 (API Level 30)

3.  Target SDK: Android 15 (API Level 35)

4.  Compile SDK: Android 15 (API Level 35)

5.  Pada tugas besar ini, tidak ada kewajiban minimal halaman untuk menggunakan

XML  atau  pun  Jetpack  Compose.  Silakan  pilih  diantara  keduanya  seeﬁsien

mungkin.

6.  Error handling:

○  Pastikan aplikasi tidak crash dalam kondisi error yang dapat diprediksi.

○  Tampilkan  pesan  error  yang  informatif  kepada  pengguna  jika  terjadi

kesalahan.

○  Logging error yang baik harus dilakukan, misalnya dengan Logcat.

○  Pastikan  error  handling  tetap  mengikuti  prinsip  UX  yang  baik,  seperti

tidak menampilkan pesan teknis kepada pengguna umum.

Pengerjaan

1.  Kelompok

-  Tugas  milestone 2 merupakan lanjutan dari milestone 1 dengan kelompok yang

sama dan repository yang sama.

-  Tugas besar ini wajib dikerjakan menggunakan Kotlin-Android Native. BUKAN

Java dan BUKAN framework lain seperti Flutter, React Native, dll.

-  Pastikan aplikasi bisa berjalan. Jika tidak berjalan sama sekali, asisten tidak bisa

menilai apapun.

-  Disediakan  backend  server  dari  asisten  dan  wajib  menggunakan  backend

yang telah disediakan. Gunakan dengan bijak. Jumlah family yang dapat dibuat

tidak dibatasi. Jangan membuat family terlalu banyak. Jika terlalu banyak, family

akan  menghapus  tanpa  pemberitahuan.  Jika  terjadi  masalah  pada  server

backend  tersebut,  bisa  juga  dengan  menggunakan  local server sendiri. Berikut

ini repositorynya https://github.com/Labpro-22/if3210-backend-2026

-  Buat  release  pada  GitHub  untuk  mengumpulkan.  Format  release  bebas,  yang

dipakai  untuk  menilai  adalah  release  paling  terakhir.  Tidak  perlu  menyertakan

APK yang telah di-build, cukup release tag yang ingin dikumpulkan. Pastikan isi

dari tag tidak kosong dan berisikan kode yang kalian ingin kumpulkan.

-  Tidak diperkenankan menggunakan Generative AI untuk menggenerate code.

2.  Repository

-  Pengerjaan dilakukan pada github classroom berikut.

-  Silakan buat tim dengan format KXX-YYY. Tim hanya perlu dibuat 1x saja.

-  XX adalah nomor kelas.

-  YYY adalah kode kelompok.

-  Untuk member lainnya silakan join ke tim yang telah dibuat.

-  Lengkapi repository dengan README yang minimal berisi:

-  Deskripsi aplikasi.

-  Library yang digunakan.

-  Screenshot aplikasi (dimasukkan dalam folder screenshot).

-  Pembagian kerja anggota kelompok.

-  Jumlah jam persiapan dan pengerjaan untuk masing-masing anggota.

Kriteria Penilaian

Berikut ini aspek dari aplikasi aplikasi piranti bergerak yang akan menjadi penilaian

kelompok:

1.  Security: apakah aplikasi menjaga data pengguna.

2.  Performance: seberapa cepat atau eﬁsien aplikasi melakukan fungsi.

3.  Mobility: seberapa mudah aplikasi diinstal, dipelihara, dan didukung.

4.  Compatibility: bagaimana aplikasi mobile berinteraksi dengan lingkungan.

5.  Capability: apakah aplikasi dapat menjalankan ﬁturnya dengan benar.

6.  Reliability: seberapa stabil aplikasi dalam menjalankan fungsinya.

7.  Usability: seberapa mudah aplikasi digunakan.

8.  Charisma: seberapa profesional aplikasi terlihat dan dirasakan.

Berikut merupakan kriteria penilaian individu dari tugas besar ini:

1.  Memilih teknik dan teknologi yang tepat untuk memenuhi spesiﬁkasi.

2.  Pemahaman terhadap platform Android.

3.  Kerja sama dan manajemen kelompok.

Question and Answer

QnA IF3210 MAD 2025/2026

Link

1.  SQLite Database Using Anko Kotlin | by Hanif Abdullah | SANDEC | Medium
2.  Android - Scoped Storage
3.  Simple GET request using Retroﬁt in Android | Engineering Education (EngEd)

Program | Section
4.  OWASP 10 Mobile
5.  Android - Broadcast Overview
6.  Tutorial Broadcast Receiver

7.  Foreground services overview  |  Background work  |  Android Developers

Lampiran

Referensi Figma

REST API Contract

●  Gunakan api contract berikut untuk mengembangkan aplikasi ini.
●  Base url: https://mad.labpro.hmif.dev

Upload Proﬁle Photo

POST /api/me/photo

Mengunggah/mengganti  foto  proﬁl  pengguna  yang  sedang  login.  Foto  disimpan  di  server  dan pathnya disimpan pada

ﬁeld proﬁleImageUrl user.

Authorization

Bearer {token}

Content-Type

multipart/form-data

Request Body

photo: bytes (image/png atau image/jpeg. Max 500 KB)

Response Body

{
  "data": {
    "id": 12,
    "nim": "13522084",
    "email": "13522084@std.stei.itb.ac.id",
    "fullName": "Dhafin Fawwaz Ikramullah",
    "profileImageUrl": "/uploads/13522084.png",
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z"

  }
}

Subscribe Device Token

POST /api/notiﬁcations/subscribe

Mendaftarkan  FCM  (Firebase  Cloud  Messaging)  token  milik  device user yang sedang login agar dapat menerima push

notiﬁcation. Token sebelumnya milik user ini akan ditimpa (upsert).

Authorization

Bearer {token}

Request Body

Response Body

{
  "fcmToken": "string"
}

{
  "data": {
    "subscribed": true
  }
}

Unsubscribe Device Token

POST /api/notiﬁcations/unsubscribe

Menghapus FCM token milik user yang sedang login sehingga tidak lagi menerima push notiﬁcation.

Authorization

Bearer {token}

Request Body

Response Body

{
  "data": {
    "unsubscribed": true
  }
}

Send Family Notiﬁcation (Broadcast)

POST /api/notiﬁcations/send

Mengirimkan  push  notiﬁcation  ke  seluruh  anggota  family  (kecuali  pengirim).  Sender  harus  merupakan  anggota  family

tersebut. Notiﬁkasi terkirim memakai title "Family Notiﬁcation" dan body sesuai message.

Authorization

Bearer {token}

Request Body

{
  "familyId": 41,
  "message": "Halo semua!"
}

Response Body

{
  "data": {
    "sent": true
  }
}

Send Greeting to Family Member

POST /api/notiﬁcations/greeting

Mengirim  push  notiﬁcation  "greeting"  ke  satu  anggota  tertentu  dalam  suatu  family. Sender dan target keduanya harus

merupakan anggota family yang sama. Notiﬁkasi memakai title "Greeting" dan body sesuai message.

Authorization

Bearer {token}

Request Body

Response Body

{
  "familyId": 41,
  "targetUserId": 12,
  "message": "Hi Dewo!"
}

{
  "data": {
    "delivered": true
  }
}

Catatan: untuk endpoint berikut, akan sama seperti pada Tubes 1. Tetapi terdapat tambahan proﬁleImageUrl di beberapa

response.

Login

POST /api/login

Melakukan  autentikasi  pengguna  menggunakan  email  dan  password,  kemudian  mengembalikan  token  JWT  yang

digunakan untuk mengakses endpoint lain. Gunakan token tersebut untuk header authorization untuk endpoint lain.

Authorization

-

Request Body

{
  email: string
  password: string
}

Response Body

{
  "data": {
    "token": "jwt",
    "expiresAt": "2026-03-15T10:00:00Z",
    "user": {
      "id": 12,
      "nim": "13522084",
      "email": "13522084@std.stei.itb.ac.id",
      "fullName": "Dhafin Fawwaz Ikramullah",
      "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
    }
  }
}

Get User Proﬁle

GET /api/me

Mengambil informasi proﬁl pengguna yang sedang login.

Authorization

Bearer {token}

Request Body

Response Body

{
  "data": {
    "id": 12,
    "nim": "13522084",
    "email": "13522084@std.stei.itb.ac.id",
    "fullName": "Dhafin Fawwaz Ikramullah",
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z",
    "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
  }
}

Update User Proﬁle

PATCH /api/me

Memperbarui nama lengkap pengguna yang sedang login.

Authorization

Bearer {token}

Request Body

{
  fullName: string
}

Response Body

{
  "data": {
    "id": 12,
    "nim": "13522084",
    "email": "13522084@std.stei.itb.ac.id",

    "fullName": "Dhafin Fawwaz Ikramullah",
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z",
    "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
  }
}

Get All Families

GET /api/families

Mengambil daftar seluruh family yang tersedia dengan informasi dasar seperti id, nama, icon..

Authorization

Bearer {token}

Request Body

Response Body

{
  "data": [{
     "id": 41,
     "name": "IF3210 Squad",
     "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png"
  }, {
     "id": 42,
     "name": "IF3210 Squad 2",
     "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_3.png"
  },
...
 ]

}

Get All My Families

GET /api/me/families

Mengambil daftar family yang diikuti oleh pengguna beserta detail anggota dan family code.

Authorization

Bearer {token}

Request Body

Response Body

{
  "data": [{
  "id": 41,
  "name": "IF3210 Squad",
  "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
  "familyCode": "ABCDEF",
  "createdAt": "2026-03-15T10:00:00Z",
  "updatedAt": "2026-03-15T10:00:00Z",
  "members": [
    {
      "id": 12,
      "fullName": "Dhafin Fawwaz Ikramullah",
      "email": "13522084@std.stei.itb.ac.id",
      "joinedAt": "2026-03-15T10:00:00Z",
      "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
    }
  ]

  }, {
  "id": 42,
  "name": "IF3210 Squad",
  "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
  "familyCode": "ABCDEF",
  "createdAt": "2026-03-15T10:00:00Z",
  "updatedAt": "2026-03-15T10:00:00Z",
  "members": [
    {
      "id": 12,
      "fullName": "Dhafin Fawwaz Ikramullah",
      "email": "13522084@std.stei.itb.ac.id",
      "joinedAt": "2026-03-15T10:00:00Z",
      "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
    }
  ]
  },
...
]
}

Get 5 Random Families

GET /api/families/discover

Mengambil 5 family secara acak yang belum diikuti oleh pengguna dengan informasi anggota yang telah disensor.

Authorization

Bearer {token}

Request Body

Response Body

{
  "data" : [{
      "id": 41,
      "name": "IF3210 Squad",
      "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
      "createdAt": "2026-03-15T10:00:00Z",
      "members": [{
          "fullName": "D********* T*********",
          "email": "********@std.stei.itb.ac.id",
          "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
      }]
    }
  ]
}

Get Family Detail by Family Id

GET /api/families/:familyId

Mengambil  detail  suatu  family  beserta  daftar  anggotanya.  Informasi  yang  ditampilkan  bergantung  pada  apakah

pengguna merupakan anggota family tersebut.

Authorization

Bearer {token}

Request Body

Response Body

{

  "data": {
    "id": 41,
    "name": "IF3210 Squad",
    "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
    "isMember": false,
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z",
    "members": [
      {
        "fullName": "D********* T*********",
        "email": "********@std.stei.itb.ac.id",
        "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
      }
    ]
  }
}

{
  "data": {
    "id": 41,
    "name": "IF3210 Squad",
    "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
    "isMember": true,
    "familyCode": "ABC123",
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z",
    "members": [
      {
        "fullName": "Dewantoro Triatmojo",
        "email": "13522011@std.stei.itb.ac.id",

Response Body
(alternative)

        "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
      }
    ]
  }
}

Create a New Family

POST /api/families

Membuat  family  baru  dengan  nama  dan  icon  yang  dipilih  pengguna.  iconUrl  yang  valid  terbatas  sesuai  spesiﬁkasi

sebelumnya.

Authorization

Bearer {token}

Request Body

{
  name : string,
  iconUrl : string
}

Response Body

{
  "data": {
    "id": 41,
    "name": "IF3210 Squad",
    "iconUrl": "https://mad.labpro.hmif.dev/assets/family_icon_1.png",
    "isMember": true,
    "familyCode": "ABC123",
    "createdAt": "2026-03-15T10:00:00Z",
    "updatedAt": "2026-03-15T10:00:00Z",

    "members": [
      {
        "fullName": "Dewantoro Triatmojo",
        "email": "13522011@std.stei.itb.ac.id",
        "profileImageUrl": "https://mad.labpro.hmif.dev/uploads/13522084.png"
      }
    ]
  }
}

Join Family

POST /api/families/join

Bergabung ke dalam suatu family dengan menggunakan family ID dan family code yang valid.

Authorization

Bearer {token}

Request Body

Response Body

{
  familyId : number
  familyCode : string
}

{
  "data": {
    "joined": true
  }
}

Leave Family

POST /api/families/leave

Mengeluarkan pengguna dari family yang sedang diikutinya.

Authorization

Bearer {token}

Request Body

{
  familyId : number
}

Response Body

{
  "data": {
    "left": true
  }
}

Websocket Contract

●  Untuk komunikasi secara realtime, gunakan kontrak websocket berikut.
●  Endpoint: https://mad.labpro.hmif.dev/ws/live
●  Auth: Authorization: Bearer <token>

Ref
No.

type

Request Body

Penjelasan

Client -> Server Message

ping

update_presence

{
  "type": "ping",
  "payload": {},
  "timestamp": "2026-03-15T10:00:00Z"
}

{
  "type": "update_presence",
  "payload": {
    "name": "Dhafin Fawwaz",
    "latitude": -6.8915,
    "longitude": 107.6107,
    "rotation": 120.5,
    "batteryLevel": 85,
    "isCharging": false,
    "internetStatus": "wifi",
    "metadata": {}
  },

Message
klien ke server setiap detik.

ini  dikirimkan  dari

server

akan
Nantinya,
meneruskan  message  ini  ke
melalui
pengguna
member_presence_updated
.

lain

Field  rotation  adalah  dalam
format derajat (0-360).

  "timestamp": "2026-03-15T10:00:00Z"
}

Tidak  ada  ketentuan  untuk
format  metadata.
Isi  dari
ini  dibebaskan
metadata
untuk kreativitas.

Allowed internetStatus:

-  “wifi”
-  “mobile”

Ref
No.

type

Response Body

Server -> Client Message

pong

member_presence

_updated

{
  "type": "pong",
  "payload": {},
  "timestamp": "2026-03-15T10:00:00Z"
}

{
  "type": "member_presence_updated",
  "payload": {
    "userId": 12,
    "email": "",
    "fullName": "Dhafin Fawwaz Ikramullah",
    "latitude": -6.8915,
    "longitude": 107.6107,
    "rotation": 120.5,

Broadcast ke user yang

setidaknya satu family

dengan sender.

Jika informasi suatu user

tidak terupdate dalam 5 detik

    "batteryLevel": 85,
    "isCharging": false,
    "internetStatus": "wifi",
    "metadata": {},
    "profileImageUrl":
"https://mad.labpro.hmif.dev/uploads/13522084.png"
  },
  "timestamp": "2026-03-15T10:00:00Z"
}

terakhir, user tersebut

dianggap offline

Tidak  ada  ketentuan  untuk
Isi  dari
format  metadata.

metadata
untuk kreativitas.

ini  dibebaskan

🌟Selamat mengerjakan🌟


