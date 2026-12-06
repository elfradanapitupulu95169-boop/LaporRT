package com.mycompany.laporrt;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;


public abstract class User {
    public static final String ROLE_WARGA = "Warga";
    public static final String ROLE_PENGURUS = "Pengurus RT";

    private String id;
    private String nama;
    private String username;
    private String passwordHash; 

    public User(String id, String nama, String username, String password) {
        this.id = id;
        setNama(nama);
        setUsername(username);
        setPassword(password);
    }


    public String getId() {
        return id;
    }

    public String getNama() {
        return nama;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setNama(String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama tidak boleh kosong.");
        }
        this.nama = nama.trim();
    }

    public void setUsername(String username) {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Username tidak boleh kosong.");
        }
        this.username = username.trim();
    }

    public void setPassword(String password) {
        if (password == null || password.length() < 3) {
            throw new IllegalArgumentException("Password minimal 3 karakter.");
        }
        this.passwordHash = hash(password);
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isEmpty()) {
            throw new IllegalArgumentException("Hash password tidak valid.");
        }
        this.passwordHash = passwordHash;
    }

    private static String hash(String teks) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hasil = md.digest(teks.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hasil) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("Algoritma hash tidak tersedia.", e);
        }
    }

    public boolean login(String username, String password) {
        return this.username.equals(username) && this.passwordHash.equals(hash(password));
    }

    public abstract String getRole();

    public void tampilkanProfil() {
        System.out.println("ID       : " + id);
        System.out.println("Nama     : " + nama);
        System.out.println("Username : " + username);
        System.out.println("Role     : " + getRole());
    }
}
