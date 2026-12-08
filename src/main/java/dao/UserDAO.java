package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import model.User;
import util.PasswordUtil;

/**
 * DAO untuk autentikasi, profil user, dan penggantian password pada tabel users.
 */
public class UserDAO {

    public User authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE username=? AND aktif=1";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()
                        && PasswordUtil.verify(password, rs.getString("password_hash"))) {
                    return mapRowToUser(rs);
                }
            }
        }
        return null;
    }

    public User findById(int idUser) throws SQLException {
        String sql = "SELECT id_user, username, password_hash, role, aktif, "
                + "nama_lengkap, email, no_hp, foto_profil "
                + "FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToUser(rs);
                }
            }
        }
        return null;
    }

    public boolean verifyPasswordById(int idUser, char[] plainPassword) throws SQLException {
        String sql = "SELECT password_hash FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idUser);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return PasswordUtil.verify(plainPassword, rs.getString("password_hash"));
                }
            }
        }
        return false;
    }

    public boolean updateProfile(User user) throws SQLException {
        String sql = "UPDATE users SET nama_lengkap=?, email=?, no_hp=?, foto_profil=? "
                + "WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getNamaLengkap());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getNoHp());
            ps.setString(4, user.getFotoProfil());
            ps.setInt(5, user.getIdUser());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updatePassword(int idUser, char[] newPassword) throws SQLException {
        String newHash = PasswordUtil.hash(newPassword);
        String sql = "UPDATE users SET password_hash=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, idUser);
            return ps.executeUpdate() > 0;
        }
    }

    private User mapRowToUser(ResultSet rs) throws SQLException {
        return new User(
                rs.getInt("id_user"),
                rs.getString("username"),
                rs.getString("role"),
                rs.getBoolean("aktif"),
                rs.getString("nama_lengkap"),
                rs.getString("email"),
                rs.getString("no_hp"),
                rs.getString("foto_profil")
        );
    }
}