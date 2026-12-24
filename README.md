# ItungIn — Kalkulator dan Pencatat Patungan

Aplikasi Android lokal (*offline*) untuk menghitung pembagian tagihan patungan sama rata, menyimpan riwayat ke **Room Database (SQLite)**, dan memantau siapa yang sudah maupun belum membayar menggunakan `CheckBox`.

## Anggota Kelompok
1. **Alya Fatimah** — NIM 24091001 *(Database Room & Logika)*
2. **Atiek Azzahro** — NIM 24091010 *(Fitur Perangkat/Notifikasi, GitHub & Pengujian)*
3. **Khoirun Nisa** — NIM 24091016 *(UI/UX XML & Navigasi)*

## Fitur yang Diimplementasikan
- **Must have**
  1. Input judul kegiatan, total tagihan (`Long`), dan daftar nama peserta dengan perhitungan bagi rata otomatis (dibulatkan ke atas ke kelipatan Rp100 jika tidak habis dibagi).
  2. Penyimpanan lokal Room Database (SQLite) 2 tabel (`bills` dan `peserta` dengan *Foreign Key* `onDelete = CASCADE`).
  3. Daftar riwayat (`RecyclerView`) lengkap dengan badge progres (`"3/5 Lunas"` / `"Lunas Semua"`) dan *empty state*.
  4. Halaman detail tagihan dengan `CheckBox` per nama peserta untuk memperbarui status bayar dan tombol **Hapus Riwayat** dengan dialog konfirmasi.
- **Could have (Fitur Eksploratif)**
  - Notifikasi lokal pengingat peserta yang belum membayar (`NotifikasiHelper` dengan `NotificationCompat` + `NotificationChannel`).
  - Penanganan izin runtime `POST_NOTIFICATIONS` untuk Android 13+ tanpa *crash* apabila ditolak.

## Skema Database Room (`itungin_db`)
- **`bills`**: `id` (PK), `judul` (`String`), `total_tagihan` (`Long`), `jumlah_orang` (`Int`), `hasil_per_orang` (`Long`).
- **`peserta`**: `id` (PK), `bill_id` (FK -> `bills.id`, `CASCADE`), `nama` (`String`), `sudah_bayar` (`Boolean`).

## Struktur Folder Utama
```text
app/src/main/java/com/kelompok/itungin/
├── data/
│   ├── AppDatabase.kt
│   ├── BillDao.kt
│   ├── BillEntity.kt
│   ├── BillSummary.kt
│   └── PesertaEntity.kt
├── ui/
│   ├── BillAdapter.kt
│   ├── DetailBillActivity.kt
│   ├── HistoryActivity.kt
│   ├── MainActivity.kt
│   └── PesertaAdapter.kt
└── util/
    ├── BillCalculator.kt
    └── NotifikasiHelper.kt
```

## Cara Menjalankan di Android Studio
1. Buka **Android Studio** → **Open** → pilih folder `ItungIn`.
2. Tunggu hingga **Gradle Sync** selesai (pastikan koneksi internet aktif saat pertama kali mengunduh dependency).
3. Sambungkan HP Android asli (aktifkan *USB Debugging*) atau jalankan Emulator (API 24–35).
4. Klik tombol **Run** (`Shift + F10`).

## Checklist Pengujian (P15)
- [ ] Input valid → hasil per orang tampil & tersimpan ke riwayat.
- [ ] Pembagian tak habis (mis. Rp50.000 / 3) → Rp16.700 + keterangan pembulatan muncul.
- [ ] Input gagal (judul kosong / total kosong / 0 / huruf / 0 peserta) → muncul pesan error, tidak *crash*.
- [ ] Riwayat kosong → muncul *"Belum ada riwayat patungan. Silakan buat tagihan baru terlebih dahulu."*
- [ ] Centang `CheckBox` peserta → badge progres di Layar Detail & Layar Riwayat berubah.
- [ ] Tutup aplikasi (*swipe close*) lalu buka lagi → seluruh riwayat & status `CheckBox` tetap tersimpan.
- [ ] Hapus riwayat → tagihan dan seluruh pesertanya hilang dari daftar.
- [ ] Tolak izin `POST_NOTIFICATIONS` di Android 13+ → muncul pesan informasi singkat, tidak *crash*.
