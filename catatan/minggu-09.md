# Catatan Minggu 09: Exception dan Status Peminjaman

## Yang saya kerjakan

Pada minggu ini saya mengerjakan bagian exception dan perubahan status peminjaman. Saya memperbaiki tiga class exception, yaitu `PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`. Setelah itu, saya mengerjakan method `ubahStatus()` dan `ajukan()`. Saya juga menambahkan beberapa pengujian untuk memastikan program berjalan sesuai aturan.

## Keputusan desain

Saya memutuskan bahwa peminjaman yang masih berstatus `DIAJUKAN` tetap masuk jadwal, tetapi belum dihitung dalam kuota laptop. Kuota laptop hanya menghitung peminjaman yang sudah `DISETUJUI` dan `DIPINJAM`. Untuk status `DITOLAK`, `DIBATALKAN`, dan `DIKEMBALIKAN`, peminjaman tidak lagi masuk jadwal. Keputusan ini saya tulis di `docs/asumsi.md` bagian ## Status Peminjaman Pada Jadwal dan Kuota Laptop .

## Kendala

Awalnya saya sedikit bingung menentukan status mana saja yang masih memengaruhi jadwal dan kuota laptop. Saya mengatasinya dengan memeriksa kembali aturan yang ada, lalu mencoba membuat pengujian untuk setiap kondisi.

## Penggunaan AI

- Alat yang dipakai: ChatGPT.
- Bagian yang dibantu AI: Pengerjaan exception, method `ubahStatus()`, method `ajukan()`, dan pembuatan tes tambahan.
- Prompt utama:
  1. "Bantu saya mengerjakan method ubahStatus() sesuai aturan yang ada."
  2. "Bantu perbaiki method ajukan() untuk pengecekan jadwal dan kuota laptop."
  3. "Bantu buat pengujian tambahan untuk aturan status peminjaman."
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan aturan jadwal dan kuota laptop berdasarkan keputusan yang saya pilih sendiri dan menuliskannya di `docs/asumsi.md`.
- Satu hal yang saya pahami lebih baik sekarang: Saya jadi lebih memahami cara menggunakan exception untuk menangani kesalahan dan cara mengatur perubahan status peminjaman agar tidak sembarangan.