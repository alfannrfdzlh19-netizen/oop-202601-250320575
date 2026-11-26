package id.ac.upb.asetpinjam.jadwal;

import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Jadwal peminjaman di memori.
 *
 * <p>
 * Minggu 7: bentrok, semuaUrutMulai, perAset, hapus. Minggu 9: ajukan (melempar
 * exception).
 * tambah() DISEDIAKAN dan sengaja TIDAK memeriksa apa pun.
 */
public class JadwalPeminjaman {

    private final List<Peminjaman> daftar = new ArrayList<>();
    private final int kuotaLaptop;

    public JadwalPeminjaman(int kuotaLaptop) {
        this.kuotaLaptop = kuotaLaptop;
    }

    protected int kuotaLaptop() {
        return kuotaLaptop;
    }

    protected List<Peminjaman> daftarMutable() {
        return daftar;
    }

    /** Menambah apa adanya tanpa pemeriksaan. */
    public void tambah(Peminjaman p) {
        daftar.add(p);
    }

    /**
     * TODO minggu 7: true jika {@code baru} bentrok dengan peminjaman yang sudah
     * ada untuk ASET YANG SAMA.
     * Definisi "bentrok" di batas waktu (selesai sama dengan mulai) adalah
     * KEPUTUSAN ANDA (docs/asumsi.md).
     */
    public boolean bentrok(Peminjaman baru) {
        for (Peminjaman lama : daftar) {

            boolean statusAktif = switch (lama.getStatus()) {
                case DIAJUKAN, DISETUJUI, DIPINJAM, TERLAMBAT -> true;
                case DITOLAK, DIBATALKAN, DIKEMBALIKAN -> false;
            };

            if (!statusAktif) {
                continue;
            }

            boolean asetSama = lama.getAset().getKode()
                    .equals(baru.getAset().getKode());

            boolean waktuBentrok = lama.getMulai().isBefore(baru.getSelesai())
                    && baru.getMulai().isBefore(lama.getSelesai());

            if (asetSama && waktuBentrok) {
                return true;
            }
        }

        return false;
    }

    /**
     * TODO minggu 7: semua peminjaman, diurutkan menurut waktu mulai (gunakan
     * Comparator).
     */
    public List<Peminjaman> semuaUrutMulai() {
        List<Peminjaman> hasil = new ArrayList<>(daftar);

        hasil.sort(
                java.util.Comparator.comparing(Peminjaman::getMulai));

        return hasil;
    }

    /** TODO minggu 7: peminjaman dikelompokkan menurut kode aset. */
    public Map<String, List<Peminjaman>> perAset() {
        Map<String, List<Peminjaman>> hasil = new java.util.HashMap<>();

        for (Peminjaman p : daftar) {
            String kodeAset = p.getAset().getKode();

            hasil.computeIfAbsent(kodeAset, k -> new ArrayList<>()).add(p);
        }

        return hasil;
    }

    /**
     * TODO minggu 7: hapus peminjaman berdasarkan id. True jika ada yang terhapus.
     */
    public boolean hapus(String id) {
        return daftar.removeIf(p -> p.getId().equals(id));
    }

    /**
     * Memeriksa bentrok dan kuota sebelum menambahkan peminjaman.
     */
    public void ajukan(Peminjaman baru) {

        // Periksa bentrok jadwal terlebih dahulu.
        if (bentrok(baru)) {
            throw new PeminjamanBentrokException(
                    baru.getAset().getKode());
        }

        // Kuota hanya berlaku untuk aset laptop.
        if (baru.getAset().getJenis() == JenisAset.LAPTOP) {

            int jumlahLaptopAktif = 0;

            for (Peminjaman lama : daftar) {

                boolean peminjamSama = lama.getPeminjam().id()
                        .equals(baru.getPeminjam().id());

                boolean statusAktif = lama.getStatus() == StatusPeminjaman.DISETUJUI
                        || lama.getStatus() == StatusPeminjaman.DIPINJAM;

                boolean laptop = lama.getAset().getJenis() == JenisAset.LAPTOP;

                if (peminjamSama && statusAktif && laptop) {
                    jumlahLaptopAktif++;
                }
            }

            if (jumlahLaptopAktif >= kuotaLaptop) {
                throw new KuotaHabisException(
                        baru.getPeminjam().id(), kuotaLaptop);
            }
        }

        // Tambahkan hanya jika semua pemeriksaan berhasil.
        daftar.add(baru);
    }
}
