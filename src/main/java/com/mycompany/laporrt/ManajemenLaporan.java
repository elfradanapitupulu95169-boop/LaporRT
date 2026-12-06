package com.mycompany.laporrt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;

public class ManajemenLaporan {
    private final ManajemenUser manajemenUser;

    public ManajemenLaporan(ManajemenUser manajemenUser) {
        this.manajemenUser = manajemenUser;
    }

    private IllegalStateException galat(SQLException e) {
        return new IllegalStateException("Kesalahan database: " + e.getMessage(), e);
    }

    public void tambah(Laporan laporan) {
        String sql = "INSERT INTO laporan (jenis, judul, kategori, deskripsi, lokasi, tanggal, "
                   + "status, catatan, username_pelapor) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, laporan.getJenis());
            ps.setString(2, laporan.getJudul());
            ps.setString(3, laporan.getKategori());
            ps.setString(4, laporan.getDeskripsi());
            ps.setString(5, laporan.getLokasi());
            ps.setString(6, laporan.getTanggal().toString());
            ps.setString(7, laporan.getStatus());
            ps.setString(8, laporan.getCatatan());
            ps.setString(9, laporan.getPelapor().getUsername());
            ps.executeUpdate();

            try (Statement st = conn.createStatement();
                 ResultSet rs = st.executeQuery("SELECT last_insert_rowid()")) {
                if (rs.next()) {
                    laporan.setIdLaporan(rs.getInt(1));
                }
            }
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    public Laporan cariById(int id) {
        String sql = "SELECT * FROM laporan WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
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

    public ArrayList<Laporan> getSemua() {
        return ambilDaftar("SELECT * FROM laporan ORDER BY id", null);
    }

    public ArrayList<Laporan> getByWarga(Warga warga) {
        return ambilDaftar("SELECT * FROM laporan WHERE username_pelapor = ? ORDER BY id",
                warga.getUsername());
    }

    private ArrayList<Laporan> ambilDaftar(String sql, String parameter) {
        ArrayList<Laporan> hasil = new ArrayList<>();
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parameter != null) {
                ps.setString(1, parameter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    hasil.add(dariBaris(rs));
                }
            }
        } catch (SQLException e) {
            throw galat(e);
        }
        return hasil;
    }

    public void simpanStatus(Laporan laporan) {
        String sql = "UPDATE laporan SET status = ?, catatan = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, laporan.getStatus());
            ps.setString(2, laporan.getCatatan());
            ps.setInt(3, laporan.getIdLaporan());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw galat(e);
        }
    }

    public boolean ubahStatus(int id, String statusBaru, String catatan) {
        Laporan l = cariById(id);
        if (l == null) {
            return false;
        }
        l.setStatus(statusBaru);
        l.setCatatan(catatan);
        simpanStatus(l);
        return true;
    }

    private Laporan dariBaris(ResultSet rs) throws SQLException {
        User pelapor = manajemenUser.cari(rs.getString("username_pelapor"));
        if (!(pelapor instanceof Warga)) {
            throw new IllegalStateException("Data pelapor laporan tidak valid.");
        }
        Laporan l = new Laporan(rs.getString("jenis"), rs.getString("judul"),
                rs.getString("kategori"), rs.getString("deskripsi"),
                rs.getString("lokasi"), (Warga) pelapor);
        l.setIdLaporan(rs.getInt("id"));
        l.setTanggal(LocalDate.parse(rs.getString("tanggal")));
        l.setStatus(rs.getString("status"));
        l.setCatatan(rs.getString("catatan"));
        return l;
    }
}
