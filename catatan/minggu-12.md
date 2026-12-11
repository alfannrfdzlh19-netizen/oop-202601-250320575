# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan

Pada minggu 12, saya membuat REST API untuk mengelola data aset menggunakan Spring Boot. Saya mengimplementasikan `AsetController` sebagai penerima request HTTP dan `AsetService` sebagai penghubung antara controller, repository, dan `AsetFactory`. Endpoint yang dibuat meliputi tambah aset, melihat seluruh aset, mencari aset berdasarkan kode, dan menghapus aset. Saya juga melengkapi `GlobalExceptionHandler` untuk menangani kesalahan dan menghasilkan respons HTTP yang sesuai.

## Keputusan desain

Saya menggunakan `AsetFactory.buat()` dari modul core untuk membuat objek aset berdasarkan jenisnya, yaitu RUANG, LAPTOP, dan ALAT_LAB. Atribut dari `AsetRequest` dipetakan sesuai jenis aset, sedangkan atribut yang tidak digunakan dibiarkan `null`. Repository yang digunakan adalah `InMemoryAsetRepository` sesuai ketentuan minggu 12.

Controller hanya menangani request dan response, sedangkan proses pembuatan, pencarian, dan penghapusan aset dikerjakan melalui service. Exception dipetakan menjadi respons HTTP, yaitu 404 untuk aset tidak ditemukan, 409 untuk aset yang sudah ada, dan 400 untuk kesalahan input atau validasi.

## Kendala

Kendala yang saya alami adalah kesalahan import pada `GlobalExceptionHandler` karena kelas `AsetSudahAdaException` dan `AsetTidakDitemukanException` berada di package `id.ac.upb.asetpinjam.api.aset`, bukan di package exception modul core. Saya mengatasinya dengan memeriksa lokasi file dan menyesuaikan import. Setelah diperbaiki, seluruh 6 pengujian API minggu 12 berhasil tanpa kegagalan.

## Penggunaan AI

- Alat yang dipakai: ChatGPT.
- Bagian yang dibantu AI: `AsetController`, `AsetService`, `GlobalExceptionHandler`, dan pemeriksaan error saat pengujian.
- Prompt utama:
  1. Bantu saya mengerjakan minggu-12 dan jelaskan.
  2. Bantu memetakan `AsetRequest` ke `AsetFactory` berdasarkan jenis aset.
  3. Bantu implementasi REST API minggu 12 menggunakan Spring Boot sesuai ketentuan project.
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Saya menyesuaikan import exception berdasarkan lokasi package yang sebenarnya di project agar sesuai dengan struktur kode.
- Satu hal yang saya pahami lebih baik sekarang: Controller bertugas menangani request dan response, sedangkan service menangani proses aplikasi. Saya juga memahami bahwa exception dapat dipetakan menjadi status HTTP melalui `@RestControllerAdvice`.
