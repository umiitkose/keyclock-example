package com.example.keycloakexample.kullanici;

import com.example.keycloakexample.guvenlik.AktifKullanici;
import com.example.keycloakexample.guvenlik.AktifKullaniciServisi;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class KullaniciController {

    private final AktifKullaniciServisi aktifKullaniciServisi;

    public KullaniciController(AktifKullaniciServisi aktifKullaniciServisi) {
        this.aktifKullaniciServisi = aktifKullaniciServisi;
    }

    @GetMapping("/api/public/merhaba")
    public Map<String, String> merhaba() {
        return Map.of("mesaj", "Bu uç nokta herkese açık");
    }

    @GetMapping("/api/me")
    public AktifKullanici ben() {
        return aktifKullaniciServisi.getir();
    }

    @GetMapping("/api/me/token")
    public Map<String, Object> token(@AuthenticationPrincipal Jwt jwt) {
        return jwt.getClaims();
    }
}