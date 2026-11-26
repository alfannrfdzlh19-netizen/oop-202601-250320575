package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.laptop;
import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.TestSupport.peminjam;
import static id.ac.upb.asetpinjam.TestSupport.ruang;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("week9")
class KeputusanJadwalKuotaTest {

    @Test
    void diajukanTetapMenempatiJadwal() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(2);

        jadwal.tambah(pinjam(
                "1", peminjam("P1"), ruang("R-1"), 9, 11));

        var baru = pinjam(
                "2", peminjam("P2"), ruang("R-1"), 10, 12);

        assertThatThrownBy(() -> jadwal.ajukan(baru))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-1");

        assertThat(jadwal.semuaUrutMulai()).hasSize(1);
    }

    @Test
    void ditolakDibatalkanDanDikembalikanTidakMenempatiJadwal() {
        for (StatusPeminjaman status : new StatusPeminjaman[] {
                StatusPeminjaman.DITOLAK,
                StatusPeminjaman.DIBATALKAN,
                StatusPeminjaman.DIKEMBALIKAN
        }) {
            JadwalPeminjaman jadwal = new JadwalPeminjaman(2);

            var lama = pinjam(
                    "1", peminjam("P1"), ruang("R-1"), 9, 11);

            lama.setStatusDariPenyimpanan(status);
            jadwal.tambah(lama);

            var baru = pinjam(
                    "2", peminjam("P2"), ruang("R-1"), 10, 12);

            jadwal.ajukan(baru);

            assertThat(jadwal.semuaUrutMulai())
                    .as("Status " + status + " tidak boleh menghalangi jadwal")
                    .hasSize(2);
        }
    }

    @Test
    void diajukanTidakDihitungDalamKuotaLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        jadwal.tambah(pinjam(
                "1", peminjam("P1"), laptop("L-1"), 9, 11));

        var baru = pinjam(
                "2", peminjam("P1"), laptop("L-2"), 9, 11);

        jadwal.ajukan(baru);

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }

    @Test
    void terlambatTidakDihitungDalamKuotaLaptop() {
        JadwalPeminjaman jadwal = new JadwalPeminjaman(1);

        var lama = pinjam(
                "1", peminjam("P1"), laptop("L-1"), 9, 11);

        lama.setStatusDariPenyimpanan(StatusPeminjaman.TERLAMBAT);
        jadwal.tambah(lama);

        var baru = pinjam(
                "2", peminjam("P1"), laptop("L-2"), 9, 11);

        jadwal.ajukan(baru);

        assertThat(jadwal.semuaUrutMulai()).hasSize(2);
    }
}