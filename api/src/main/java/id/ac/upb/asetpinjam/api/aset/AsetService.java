package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    public AsetResponse buat(AsetRequest permintaan) {
        JenisAset jenis = permintaan.jenis();

        String[] atribut;

        switch (jenis) {
            case RUANG -> atribut = new String[] {
                    permintaan.kapasitas() == null
                            ? null
                            : permintaan.kapasitas().toString()
            };

            case LAPTOP -> atribut = new String[] {
                    permintaan.spesifikasi(),
                    permintaan.nomorInventaris()
            };

            case ALAT_LAB -> atribut = new String[] {
                    permintaan.laboratorium(),
                    permintaan.tingkatRisiko()
            };

            default -> throw new IllegalArgumentException(
                    "Jenis aset tidak dikenal");
        }

        Aset aset = AsetFactory.buat(
                jenis,
                permintaan.kode(),
                permintaan.nama(),
                atribut);

        repository.simpan(aset);

        return AsetResponse.dari(aset);
    }

    public AsetResponse cari(String kode) {
        Aset aset = repository.cariByKode(kode)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));

        return AsetResponse.dari(aset);
    }

    public List<AsetResponse> semua() {
        return repository.semua()
                .stream()
                .map(AsetResponse::dari)
                .toList();
    }

    public void hapus(String kode) {
        boolean berhasil = repository.hapus(kode);

        if (!berhasil) {
            throw new AsetTidakDitemukanException(kode);
        }
    }
}
