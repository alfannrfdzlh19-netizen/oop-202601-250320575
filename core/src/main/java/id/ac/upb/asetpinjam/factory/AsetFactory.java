package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /** Membuat aset sesuai jenis. Urutan atribut: RUANG [kapasitas]; LAPTOP [spesifikasi, nomorInventaris]; ALAT_LAB [laboratorium, tingkatRisiko]. */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("Jenis aset tidak boleh null");
        }

        String[] data = atribut == null ? new String[0] : atribut;

        return switch (jenis) {
            case RUANG -> buatRuang(kode, nama, data);
            case LAPTOP -> buatLaptop(kode, nama, data);
            case ALAT_LAB -> buatAlatLab(kode, nama, data);
        };
    }

    private static Aset buatRuang(String kode, String nama, String[] a) {
        if (a.length != 1) {
            throw new IllegalArgumentException(
                    "RUANG memerlukan tepat 1 atribut (kapasitas), diterima " + a.length);
        }

        int kapasitas = parseInt(a[0], "kapasitas");

        if (kapasitas <= 0) {
            throw new IllegalArgumentException("Kapasitas harus lebih dari 0");
        }

        return new Ruang(kode, nama, kapasitas);
    }

    private static Aset buatLaptop(String kode, String nama, String[] a) {
        if (a.length != 2) {
            throw new IllegalArgumentException(
                    "LAPTOP memerlukan tepat 2 atribut (spesifikasi, nomorInventaris), diterima " + a.length);
        }

        return new Laptop(kode, nama, a[0], a[1]);
    }

    private static Aset buatAlatLab(String kode, String nama, String[] a) {
        if (a.length != 2) {
            throw new IllegalArgumentException(
                    "ALAT_LAB memerlukan tepat 2 atribut (laboratorium, tingkatRisiko), diterima " + a.length);
        }

        TingkatRisiko risiko;

        try {
            risiko = TingkatRisiko.valueOf(a[1]);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new IllegalArgumentException(
                    "Tingkat risiko tidak sah: " + a[1]
                    + " (harus RENDAH, SEDANG, atau TINGGI)");
        }

        return new AlatLab(kode, nama, a[0], risiko);
    }

    private static int parseInt(String nilai, String namaField) {
        try {
            return Integer.parseInt(nilai.trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException(
                    namaField + " harus berupa angka: " + nilai);
        }
    }
}
