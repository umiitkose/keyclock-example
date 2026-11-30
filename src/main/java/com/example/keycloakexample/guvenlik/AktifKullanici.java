package com.example.keycloakexample.guvenlik;

import java.util.Set;

public record AktifKullanici(String id, String kullaniciAdi, String adSoyad,
                             String email, Set<String> roller) {

    public boolean rolVarMi(String rol) {
        return roller.contains(rol);
    }
}