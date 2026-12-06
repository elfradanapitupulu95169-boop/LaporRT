package com.mycompany.laporrt;


public class Pengurus extends User {
    private String jabatan;

    public Pengurus(String id, String nama, String username, String password, String jabatan) {
        super(id, nama, username, password);
        setJabatan(jabatan);
    }

    public String getJabatan() {
        return jabatan;
    }

    public void setJabatan(String jabatan) {
        if (jabatan == null || jabatan.trim().isEmpty()) {
            throw new IllegalArgumentException("Jabatan tidak boleh kosong.");
        }
        this.jabatan = jabatan.trim();
    }

    @Override
    public String getRole() {
        return ROLE_PENGURUS;
    }

    @Override
    public void tampilkanProfil() {
        super.tampilkanProfil();
        System.out.println("Jabatan  : " + jabatan);
    }
}
