package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Tes buatan sendiri untuk minggu 10 (Factory dan Strategy) serta keputusan
 * di docs/asumsi.md (rumus denda progresif).
 */
@Tag("week10")
class Minggu10PolaTesTest {

    private final Varian varian = Varian.aktif();

    // ---- Factory ----

    @Test
    void factoryMembuatRuangDariAtributString() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-9", "Lab Besar", "40");

        assertThat(a).isInstanceOf(Ruang.class);
        assertThat(a.getKode()).isEqualTo("R-9");
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(40);
    }

    @Test
    void factoryMembuatLaptopDariAtributString() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-9", "Laptop Kerja", "i5/8GB", "INV-99");

        assertThat(a).isInstanceOf(Laptop.class);
        assertThat(((Laptop) a).getNomorInventaris()).isEqualTo("INV-99");
        assertThat(((Laptop) a).getSpesifikasi()).isEqualTo("i5/8GB");
    }

    @Test
    void factoryMembuatAlatLabDariAtributString() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-9", "Oscilloscope", "Lab Elektronika", "SEDANG");

        assertThat(a).isInstanceOf(AlatLab.class);
        assertThat(((AlatLab) a).getLaboratorium()).isEqualTo("Lab Elektronika");
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.SEDANG);
    }

    @Test
    void factoryMenolakKapasitasNolAtauNegatif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-9", "Ruang", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-9", "Ruang", "-3"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakJumlahAtributSalah() {
        // RUANG butuh 1, diberi 2.
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-9", "Ruang", "40", "tambahan"))
                .isInstanceOf(IllegalArgumentException.class);
        // ALAT_LAB butuh 2, diberi 1.
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.ALAT_LAB, "T-9", "Alat", "Lab Saja"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    // ---- Strategy: LayananDenda ----

    @Test
    void layananDendaMemakaiStrategiYangDisuntikkanBukanDibuatDalam() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-9", "Ruang", "40");

        // Strategi pertama: lambda sederhana.
        LayananDenda layanan = new LayananDenda((aset, hari) -> 123L);
        assertThat(layanan.hitung(a, 2)).isEqualTo(123L);

        // Strategi diganti tanpa mengubah LayananDenda.
        LayananDenda layananFlat = new LayananDenda(new DendaFlat());
        assertThat(layananFlat.hitung(a, 2)).isEqualTo(a.hitungDenda(2));
    }

    @Test
    void layananDendaMenolakStrategiNull() {
        assertThatThrownBy(() -> new LayananDenda(null))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("null");
    }

    // ---- Asumsi: rumus denda progresif (docs/asumsi.md) ----

    @Test
    void dendaProgresifNolHariBernilaiNol() {
        Aset a = AsetFactory.buat(JenisAset.LAPTOP, "L-9", "Laptop", "i5/8GB", "INV-99");
        assertThat(new DendaProgresif().hitung(a, 0)).isZero();
    }

    @Test
    void dendaProgresifTidakLebihMurahDariFlatDanTidakTurun() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-9", "Alat", "Lab Kimia", "RENDAH");
        DendaFlat flat = new DendaFlat();
        DendaProgresif progresif = new DendaProgresif();

        long sebelumnya = 0;
        for (int hari = 0; hari <= 30; hari++) {
            long dendaProgresif = progresif.hitung(a, hari);
            long dendaFlat = flat.hitung(a, hari);

            assertThat(dendaProgresif)
                    .as("hari %d: progresif tidak boleh lebih murah dari flat", hari)
                    .isGreaterThanOrEqualTo(dendaFlat);
            assertThat(dendaProgresif)
                    .as("hari %d: denda tidak boleh turun", hari)
                    .isGreaterThanOrEqualTo(sebelumnya);
            sebelumnya = dendaProgresif;
        }

        // Rumus asumsi: flat + (hari x tarif varian).
        long hari10 = progresif.hitung(a, 10);
        long diharapkan = a.hitungDenda(10) + 10L * varian.dendaPerHari;
        assertThat(hari10).isEqualTo(diharapkan);
    }
}
