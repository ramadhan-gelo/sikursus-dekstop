package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PembayaranDAO {

    public List<Object[]> getAllPembayaran() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = "SELECT pb.id_pembayaran, ps.nama AS nama_peserta, ps.nim, "
                + "k.nama_kursus, kl.nama_kelas, pb.tanggal_bayar, "
                + "pb.nominal, pb.metode, pb.status "
                + "FROM pembayaran pb "
                + "JOIN pendaftaran pd ON pb.id_pendaftaran = pd.id_pendaftaran "
                + "JOIN peserta ps ON pd.id_peserta = ps.id_peserta "
                + "JOIN kelas kl ON pd.id_kelas = kl.id_kelas "
                + "JOIN kursus k ON kl.id_kursus = k.id_kursus "
                + "ORDER BY pb.id_pembayaran DESC";

        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("id_pembayaran"),
                    rs.getString("nama_peserta"),
                    rs.getString("nim"),
                    rs.getString("nama_kursus"),
                    rs.getString("nama_kelas"),
                    rs.getDate("tanggal_bayar"),
                    rs.getBigDecimal("nominal"),
                    rs.getString("metode"),
                    rs.getString("status")
                });
            }
        }
        return list;
    }
}