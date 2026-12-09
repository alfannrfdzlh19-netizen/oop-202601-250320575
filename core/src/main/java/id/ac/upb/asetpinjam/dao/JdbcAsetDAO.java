
package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;

public class JdbcAsetDAO implements AsetDAO {

    private final Supplier<Connection> sumberKoneksi;

    public JdbcAsetDAO(Supplier<Connection> sumberKoneksi) {
        if (sumberKoneksi == null) {
            throw new IllegalArgumentException("Sumber koneksi tidak boleh null");
        }
        this.sumberKoneksi = sumberKoneksi;
    }

    @Override
    public void simpan(Aset aset) {
        String sql = """
                INSERT INTO aset
                (kode, nama, jenis, kapasitas, spesifikasi,
                 nomor_inventaris, laboratorium, tingkat_risiko)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            isiParameterAset(ps, aset);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menyimpan aset", e);
        }
    }

    @Override
    public Optional<Aset> cariByKode(String kode) {
        String sql = "SELECT * FROM aset WHERE kode = ?";

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, kode);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(bacaAset(rs));
                }
                return Optional.empty();
            }

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mencari aset", e);
        }
    }

    @Override
    public List<Aset> semua() {
        String sql = "SELECT * FROM aset ORDER BY kode";
        List<Aset> daftar = new ArrayList<>();

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                daftar.add(bacaAset(rs));
            }

            return daftar;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal mengambil semua aset", e);
        }
    }

    @Override
    public void perbarui(Aset aset) {
        String sql = """
                UPDATE aset
                SET nama = ?, status = ?, kondisi = ?
                WHERE kode = ?
                """;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, aset.getNama());
            ps.setString(2, aset.getStatus().name());
            ps.setString(3, aset.getKondisi().name());
            ps.setString(4, aset.getKode());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException("Gagal memperbarui aset", e);
        }
    }

    @Override
    public boolean hapus(String kode) {
        String sql = "DELETE FROM aset WHERE kode = ?";

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, kode);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException("Gagal menghapus aset", e);
        }
    }

    private void isiParameterAset(PreparedStatement ps, Aset aset)
            throws SQLException {

        ps.setString(1, aset.getKode());
        ps.setString(2, aset.getNama());
        ps.setString(3, aset.getJenis().name());

        if (aset instanceof Ruang ruang) {
            ps.setInt(4, ruang.getKapasitas());
            ps.setNull(5, java.sql.Types.VARCHAR);
            ps.setNull(6, java.sql.Types.VARCHAR);
            ps.setNull(7, java.sql.Types.VARCHAR);
            ps.setNull(8, java.sql.Types.VARCHAR);

        } else if (aset instanceof Laptop laptop) {
            ps.setNull(4, java.sql.Types.INTEGER);
            ps.setString(5, laptop.getSpesifikasi());
            ps.setString(6, laptop.getNomorInventaris());
            ps.setNull(7, java.sql.Types.VARCHAR);
            ps.setNull(8, java.sql.Types.VARCHAR);

        } else if (aset instanceof AlatLab alat) {
            ps.setNull(4, java.sql.Types.INTEGER);
            ps.setNull(5, java.sql.Types.VARCHAR);
            ps.setNull(6, java.sql.Types.VARCHAR);
            ps.setString(7, alat.getLaboratorium());
            ps.setString(8, alat.getTingkatRisiko().name());

        } else {
            throw new IllegalArgumentException("Jenis aset tidak dikenal");
        }
    }

    private Aset bacaAset(ResultSet rs) throws SQLException {
        String jenis = rs.getString("jenis");
        String kode = rs.getString("kode");
        String nama = rs.getString("nama");

        Aset aset = switch (jenis) {
            case "RUANG" -> AsetFactory.buat(
                    id.ac.upb.asetpinjam.model.JenisAset.RUANG,
                    kode, nama,
                    String.valueOf(rs.getInt("kapasitas")));

            case "LAPTOP" -> AsetFactory.buat(
                    id.ac.upb.asetpinjam.model.JenisAset.LAPTOP,
                    kode, nama,
                    rs.getString("spesifikasi"),
                    rs.getString("nomor_inventaris"));

            case "ALAT_LAB" -> AsetFactory.buat(
                    id.ac.upb.asetpinjam.model.JenisAset.ALAT_LAB,
                    kode, nama,
                    rs.getString("laboratorium"),
                    rs.getString("tingkat_risiko"));

            default -> throw new IllegalArgumentException(
                    "Jenis aset tidak dikenal: " + jenis);
        };

        aset.setStatus(StatusAset.valueOf(rs.getString("status")));
        aset.setKondisi(Kondisi.valueOf(rs.getString("kondisi")));

        return aset;
    }
}
