
package id.ac.upb.asetpinjam.dao;

import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Optional;
import java.util.function.Supplier;

public class JdbcPeminjamanDAO implements PeminjamanDAO {

    private final Supplier<Connection> sumberKoneksi;
    private final AsetDAO asetDao;

    public JdbcPeminjamanDAO(
            Supplier<Connection> sumberKoneksi, AsetDAO asetDao) {

        if (sumberKoneksi == null || asetDao == null) {
            throw new IllegalArgumentException(
                    "Sumber koneksi dan AsetDAO tidak boleh null");
        }

        this.sumberKoneksi = sumberKoneksi;
        this.asetDao = asetDao;
    }

    @Override
    public void simpan(Peminjaman peminjaman) {
        String sql = """
                INSERT INTO peminjaman
                (id, peminjam_id, aset_kode, mulai, selesai, status)
                VALUES (?, ?, ?, ?, ?, ?)
                """;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, peminjaman.getId());
            ps.setString(2, peminjaman.getPeminjam().id());
            ps.setString(3, peminjaman.getAset().getKode());
            ps.setTimestamp(4, Timestamp.valueOf(peminjaman.getMulai()));
            ps.setTimestamp(5, Timestamp.valueOf(peminjaman.getSelesai()));
            ps.setString(6, peminjaman.getStatus().name());

            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal menyimpan peminjaman", e);
        }
    }

    @Override
    public Optional<Peminjaman> cariById(String id) {
        String sql = """
                SELECT p.id, p.peminjam_id, pm.nama AS peminjam_nama,
                       p.aset_kode, p.mulai, p.selesai, p.status
                FROM peminjaman p
                JOIN peminjam pm ON p.peminjam_id = pm.id
                WHERE p.id = ?
                """;

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }

                Peminjam peminjam = new Peminjam(
                        rs.getString("peminjam_id"),
                        rs.getString("peminjam_nama"));

                Optional<Aset> aset = asetDao.cariByKode(rs.getString("aset_kode"));

                if (aset.isEmpty()) {
                    return Optional.empty();
                }

                Peminjaman peminjaman = new Peminjaman(
                        rs.getString("id"),
                        peminjam,
                        aset.get(),
                        rs.getTimestamp("mulai").toLocalDateTime(),
                        rs.getTimestamp("selesai").toLocalDateTime());

                peminjaman.setStatusDariPenyimpanan(
                        StatusPeminjaman.valueOf(rs.getString("status")));

                return Optional.of(peminjaman);
            }

        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal mencari peminjaman", e);
        }
    }

    @Override
    public boolean perbaruiStatus(String id, StatusPeminjaman status) {
        String sql = """
                UPDATE peminjaman
                SET status = ?
                WHERE id = ?
                """;

        if (status == null) {
            throw new IllegalArgumentException(
                    "Status peminjaman tidak boleh null");
        }

        try (Connection c = sumberKoneksi.get();
                PreparedStatement ps = c.prepareStatement(sql)) {

            ps.setString(1, status.name());
            ps.setString(2, id);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DataAksesException(
                    "Gagal memperbarui status peminjaman", e);
        }
    }
}
