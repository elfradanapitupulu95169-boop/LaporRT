package com.mycompany.laporrt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;


public class ManajemenUser {

    private IllegalStateException galat(SQLException e) {
        return new IllegalStateException("Kesalahan database: " + e.getMessage(), e);
    }

    public String buatIdBaru() {
        String sql = "SELECT COUNT(*) FROM users";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            int jumlah = rs.next() ? rs.getInt(1) : 0;
            return String.format("U%03d", jumlah + 1);
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    public void tambah(User user) {
        String sql = "INSERT INTO users (id, nama, username, password, role, alamat, jabatan) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getId());
            ps.setString(2, user.getNama());
            ps.setString(3, user.getUsername());
            ps.setString(4, user.getPasswordHash());
            ps.setString(5, user.getRole());

            if (user instanceof Warga) {
                ps.setString(6, ((Warga) user).getAlamat());
                ps.setString(7, null);
            } else if (user instanceof Pengurus) {
                ps.setString(6, null);
                ps.setString(7, ((Pengurus) user).getJabatan());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    public User cari(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return dariBaris(rs);
                }
                return null;
            }
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    private User dariBaris(ResultSet rs) throws SQLException {
        String role = rs.getString("role");
        String id = rs.getString("id");
        String nama = rs.getString("nama");
        String username = rs.getString("username");

        User user;
        if (User.ROLE_PENGURUS.equals(role)) {
            user = new Pengurus(id, nama, username, "tmp", rs.getString("jabatan"));
        } else {
            user = new Warga(id, nama, username, "tmp", rs.getString("alamat"));
        }
        user.setPasswordHash(rs.getString("password"));
        return user;
    }

    public User login(String username, String password) {
        User u = cari(username);
        if (u != null && u.login(username, password)) {
            return u;
        }
        return null;
    }

    public User login(String username, String password, String role) {
        User u = login(username, password);
        if (u != null && u.getRole().equals(role)) {
            return u;
        }
        return null;
    }
}
