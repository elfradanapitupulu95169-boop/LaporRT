package com.mycompany.laporrt;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;


public class DatabaseHelper {
    private static final String URL = "jdbc:sqlite:laporrt.db";

    private DatabaseHelper() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL);
    }

    public static void init() {
        String sqlUsers = "CREATE TABLE IF NOT EXISTS users ("
                + "id TEXT PRIMARY KEY, "
                + "nama TEXT NOT NULL, "
                + "username TEXT NOT NULL UNIQUE, "
                + "password TEXT NOT NULL, "
                + "role TEXT NOT NULL, "
                + "alamat TEXT, "
                + "jabatan TEXT)";

        String sqlLaporan = "CREATE TABLE IF NOT EXISTS laporan ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "jenis TEXT NOT NULL, "
                + "judul TEXT NOT NULL, "
                + "kategori TEXT NOT NULL, "
                + "deskripsi TEXT NOT NULL, "
                + "lokasi TEXT NOT NULL, "
                + "tanggal TEXT NOT NULL, "
                + "status TEXT NOT NULL, "
                + "catatan TEXT, "
                + "username_pelapor TEXT NOT NULL, "
                + "FOREIGN KEY (username_pelapor) REFERENCES users(username))";

        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute(sqlUsers);
            st.execute(sqlLaporan);
        } catch (SQLException e) {
            throw new IllegalStateException("Gagal menyiapkan database: " + e.getMessage()
                    + "\nPastikan dependency sqlite-jdbc sudah ada di pom.xml.", e);
        }
    }
}
