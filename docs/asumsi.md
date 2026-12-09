# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: (isi)
- Alasan: (isi)
- Dampak ke kode: (isi)
- Tes yang membuktikan: (isi)

## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

## Rumus Denda Progresif

**Pertanyaan:** Bagaimana rumus perhitungan denda progresif?

**Keputusan:** Menggunakan rumus denda flat ditambah biaya progresif sebesar jumlah hari keterlambatan dikalikan tarif denda per hari.

Rumus:

Denda Progresif = Denda Flat + (Hari Terlambat × Tarif Harian)

**Alasan:** Rumus ini sederhana dan memastikan denda progresif tidak lebih murah daripada denda flat. Semakin lama keterlambatan, semakin besar denda yang harus dibayar.

**Dampak ke kode:** Diterapkan pada class `DendaProgresif.java` melalui interface `AturanDenda`.

**Tes pembuktian:** Denda 0 hari bernilai 0, denda progresif tidak lebih murah daripada denda flat, nilainya tidak menurun ketika hari keterlambatan bertambah, dan pada hari ke-30 nilainya lebih besar daripada denda flat.

## Batas Waktu Bentrok Peminjaman

- **Pertanyaan:** Apakah dua peminjaman pada aset yang sama dianggap bentrok jika waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua?
- **Keputusan:** Tidak dianggap bentrok jika waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua.
- **Alasan:** Peminjaman pertama sudah selesai ketika peminjaman kedua dimulai, sehingga aset dapat digunakan secara bergantian tanpa terjadi tumpang tindih waktu.
- **Dampak ke kode:** Diterapkan pada method `bentrok()` di class `JadwalPeminjaman.java`.
- **Tes yang membuktikan:** `BatasBentrokTest.java`, menguji dua peminjaman yang memiliki waktu selesai dan waktu mulai yang sama.

## Status Peminjaman Pada Jadwal dan Kuota Laptop

- **Pertanyaan:** Apakah peminjaman berstatus DIAJUKAN dihitung dalam kuota laptop? Apakah peminjaman berstatus DITOLAK dan DIBATALKAN masih menempati jadwal?
- **Keputusan:** Status DIAJUKAN tidak dihitung dalam kuota laptop, tetapi tetap menempati jadwal. Status DITOLAK, DIBATALKAN, dan DIKEMBALIKAN tidak lagi menempati jadwal. Kuota laptop hanya menghitung peminjaman berstatus DISETUJUI dan DIPINJAM.
- **Alasan:** Pengajuan yang masih menunggu keputusan perlu tetap menempati jadwal agar tidak terjadi peminjaman ganda pada waktu yang sama. Pengajuan yang ditolak, dibatalkan, atau sudah dikembalikan tidak perlu menghalangi peminjaman berikutnya. Kuota laptop hanya menghitung peminjaman yang sudah disetujui atau sedang dipinjam.
- **Dampak ke kode:** Diterapkan pada method `bentrok()` dan `ajukan()` di class `JadwalPeminjaman.java`.
- **Tes yang membuktikan:** `KeputusanJadwalKuotaTest.java` pada folder `mahasiswa/`, untuk menguji pengaruh status peminjaman terhadap jadwal dan kuota laptop.

## Pemetaan hierarki aset ke satu tabel
- Pertanyaan: Bagaimana menyimpan tiga jenis aset (Ruang, Laptop, dan AlatLab) dalam database?
- Keputusan: Semua jenis aset disimpan dalam satu tabel bernama `aset`.
- Alasan: Struktur database lebih sederhana dan proses penyimpanan data lebih mudah dikelola.
- Dampak ke kode: `JdbcAsetDAO.java` dan `sql/schema.sql`.
- Tes yang membuktikan: `Minggu11DaoTest.java`.