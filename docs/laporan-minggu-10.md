# Laporan Minggu 10: Design Pattern (Factory, Strategy) dan Testing

## Tujuan dan ruang lingkup

Minggu ini saya menerapkan dua pola desain pada modul core: pola **Factory** untuk
pembuatan aset berdasarkan jenisnya (`AsetFactory`), dan pola **Strategy** untuk
aturan perhitungan denda (`LayananDenda` yang menerima `AturanDenda` lewat
konstruktor). Selain itu, saya menambah 9 tes buatan sendiri di folder
`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/`.

## Desain

- `AsetFactory.buat(JenisAset, kode, nama, String... atribut)` menjadi satu pintu
  pembuatan aset. Pemanggil tidak perlu tahu konstruktor tiap subclass; cukup
  mengirim jenis dan atribut sebagai string. Validasi (jumlah atribut, angka
  kapasitas, nama enum tingkat risiko) dilakukan di factory sehingga subclass
  tetap menerima data yang sudah bersih.
- `LayananDenda` menyimpan `AturanDenda` dalam field `final` yang disuntikkan lewat
  konstruktor. Dengan begitu `DendaFlat`, `DendaProgresif`, atau lambda lain bisa
  dipakai bergantian tanpa mengubah kelas layanan. Strategi `null` ditolak dengan
  `IllegalArgumentException`.

## Hasil

Seluruh tes minggu 1 sampai 10 hijau: 73 tes, 0 gagal, termasuk
`Minggu10PatternTest` (7 tes dosen) dan `Minggu10PolaTesTest` (9 tes buatan
sendiri). Bukti: commit `minggu-10` terakhir di repositori dan CI hijau.

## Keputusan dan asumsi

- Validasi kapasitas ruang ditolak untuk 0 dan angka negatif, selain bukan-angka.
- Nama tingkat risiko alat lab harus persis anggota enum `TingkatRisiko`
  (RENDAH, SEDANG, TINGGI).
- Tes denda progresif memverifikasi rumus di `docs/asumsi.md`
  (progresif = flat + hari x tarif varian, tidak pernah lebih murah dari flat,
  tidak menurun, 0 hari = 0).
- Tes bentrok batas waktu (selesai sama dengan mulai) sudah ada di
  `BatasBentrokTest`.

## Tes yang saya anggap paling penting dan alasannya

1. `factoryMenolakKapasitasNolAtauNegatif` dan `factoryMenolakJumlahAtributSalah`
   — factory adalah pintu masuk data dari luar, jadi masukan tidak valid harus
   gagal cepat dan jelas.
2. `layananDendaMemakaiStrategiYangDisuntikkanBukanDibuatDalam` — membuktikan
   strategi benar-benar bisa diganti tanpa mengubah `LayananDenda`.
3. `dendaProgresifTidakLebihMurahDariFlatDanTidakTurun` — melindungi rumus asumsi
   saya agar tidak berubah diam-diam saat kode lain diubah.

## Manfaat testing yang saya rasakan

Tes membuat saya berani mengubah kode karena kesalahan langsung ketahuan. Tes
yang gagal juga menjelaskan aturan yang belum saya pahami; saat menulis tes
sendiri, saya terpaksa memikirkan kasus batas (angka 0, atribut kurang, enum
salah) yang biasanya terlewat kalau hanya menulis kode utama.

## Refleksi

Bila mengulang, saya akan menulis tes buatan sendiri bersamaan dengan kodenya,
bukan setelahnya, karena beberapa keputusan validasi baru jelas setelah saya
mencoba menuangkannya menjadi tes.
