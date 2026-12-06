package com.mycompany.laporrt;

public class Warga extends User {
    private String alamat;

    public Warga(String id, String nama, String username, String password, String alamat) {
        super(id, nama, username, password);
        setAlamat(alamat);
    }

    public String getAlamat() {
        return alamat;
    }

    public void setAlamat(String alamat) {
        if (alamat == null || alamat.trim().isEmpty()) {
            throw new IllegalArgumentException("Alamat tidak boleh kosong.");
        }
        this.alamat = alamat.trim();
    }

    @Override
    public String getRole() {
        return ROLE_WARGA;
    }

    @Override
    public void tampilkanProfil() {
        super.tampilkanProfil();
        System.out.println("Alamat   : " + alamat);
    }
}
