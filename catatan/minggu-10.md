# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan

Pada minggu ini saya menerapkan pola Factory pada `AsetFactory.buat()` dan pola
Strategy pada `LayananDenda` yang kini menerima `AturanDenda` lewat konstruktor.
Saya juga menulis 9 tes buatan sendiri di folder
`core/src/test/java/id/ac/upb/asetpinjam/mahasiswa/` (kelas
`Minggu10PolaTesTest`) untuk menguji pembuatan aset, penolakan masukan tidak
valid, penggantian strategi denda, dan rumus denda progresif. Seluruh tes
minggu 1 sampai 10 hijau (73 tes). Laporan singkat ada di
`docs/laporan-minggu-10.md`.

## Keputusan desain

- Kapasitas ruang ditolak jika 0, negatif, atau bukan angka.
- Nama tingkat risiko harus anggota enum `TingkatRisiko` yang benar.
- `LayananDenda` menyimpan strategi di field final; strategi null ditolak.
- Tes denda progresif mengunci rumus di `docs/asumsi.md`
  (progresif = flat + hari x tarif varian).

## Kendala

Awalnya tes factory gagal karena saya lupa mengimpor kelas `Ruang`, `Laptop`,
`AlatLab`, dan `TingkatRisiko` ke dalam `AsetFactory`, dan Maven sempat memakai
kelas lama sehingga pesan errornya membingungkan ("Unresolved compilation
problem"). Saya mengatasinya dengan `mvn clean test` supaya semua kelas dikompilasi
ulang, lalu memperbaiki impor yang kurang.

## Penggunaan AI

- Alat yang dipakai: Kiro (agen CLI) dan ChatGPT.
- Bagian yang dibantu AI: implementasi `AsetFactory.buat()`, konstruktor
  `LayananDenda`, dan penyusunan tes buatan sendiri.
- Prompt utama:
  1. "Kerjakan minggu 10 pada repositori ini sesuai docs/minggu-10.md."
  2. "Bantu buat minimal 8 tes buatan sendiri untuk factory dan strategy."
  3. "Bantu rapikan laporan singkat manfaat testing."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menentukan sendiri
  validasi kapasitas (0 dan negatif ditolak) dan daftar tes yang menurut saya
  paling penting, lalu mencocokkannya dengan asumsi di `docs/asumsi.md`.
- Satu hal yang saya pahami lebih baik sekarang: Strategy benar-benar berguna
  untuk mengganti aturan denda tanpa menyentuh kode layanan, dan tes buatan
  sendiri memaksa saya memikirkan kasus batas lebih awal.
