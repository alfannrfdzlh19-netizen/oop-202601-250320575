# Catatan Minggu 11: Persistensi Data: DAO dan JDBC

## Yang saya kerjakan

Pada minggu ini saya membuat implementasi `JdbcAsetDAO` dan `JdbcPeminjamanDAO` untuk memisahkan proses akses database dari logika bisnis. Saya menggunakan JDBC dan PostgreSQL untuk menyimpan, mencari, memperbarui, serta menghapus data aset dan peminjaman. Saya juga menjalankan PostgreSQL menggunakan Docker dan menguji implementasi DAO menggunakan pengujian Minggu 11.

## Keputusan desain

Saya memilih menyimpan seluruh jenis aset, yaitu Ruang, Laptop, dan AlatLab, dalam satu tabel bernama `aset`. Kolom yang tidak digunakan oleh jenis aset tertentu dibiarkan bernilai NULL. Keputusan ini membuat struktur database lebih sederhana dan proses penyimpanan data lebih mudah dikelola.

Untuk mengakses database, saya menggunakan pola DAO agar perintah SQL hanya berada pada kelas DAO. Saya juga menggunakan `PreparedStatement` untuk menghindari penggabungan input langsung ke dalam perintah SQL.

## Kendala

Kendala yang saya temui adalah menyiapkan Docker Desktop dan menghubungkan PostgreSQL dengan aplikasi Java. Saya mengatasinya dengan menginstal Docker Desktop, menjalankan container PostgreSQL, serta mengatur variabel lingkungan `DB_URL`, `DB_USER`, dan `DB_PASSWORD`.

## Penggunaan AI

- Alat yang dipakai: ChatGPT.
- Bagian yang dibantu AI: Pemahaman dan pemeriksaan implementasi `JdbcAsetDAO`, `JdbcPeminjamanDAO`, penggunaan JDBC, serta konfigurasi Docker dan PostgreSQL.
- Prompt utama:
  1. Meminta panduan langkah demi langkah untuk mengerjakan tugas OOP Minggu 11.
  2. Meminta pemeriksaan implementasi DAO agar sesuai dengan ketentuan tugas.
  3. Meminta panduan menghubungkan PostgreSQL dengan Java menggunakan Docker.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan konfigurasi dan kode dengan struktur proyek, kelas, serta skema database yang disediakan.
- Satu hal yang saya pahami lebih baik sekarang: DAO digunakan untuk memisahkan akses database dari logika bisnis. `PreparedStatement` membantu menjalankan SQL dengan parameter secara aman, sedangkan try-with-resources membantu menutup koneksi dan sumber daya database secara otomatis.

## Hasil Pengujian

Pengujian dilakukan menggunakan perintah `.\scripts\uji.ps1 -Minggu 11`.

Hasil pengujian:
- Total tes: 83.
- Gagal: 0.
- Error: 0.
- Dilewati: 0.
- Status build: BUILD SUCCESS.