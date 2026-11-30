package com.example.keycloakexample.guvenlik;

import com.example.keycloakexample.basvuru.repository.BasvuruRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

@Component("basvuruYetki")
public class BasvuruYetki {

    private final BasvuruRepository basvuruRepository;

    public BasvuruYetki(BasvuruRepository basvuruRepository) {
        this.basvuruRepository = basvuruRepository;
    }

    public boolean sahibiMi(Long basvuruId, Authentication authentication) {
        if (!(authentication instanceof JwtAuthenticationToken token)) {
            return false;
        }
        String kullaniciId = token.getToken().getSubject();   // Keycloak sub
        return basvuruRepository.existsByIdAndSahipId(basvuruId, kullaniciId);
    }
}
