package com.example.keycloakexample.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class KeycloakJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Set<GrantedAuthority> yetkiler = new HashSet<>();

        Map<String, Object> realmAccess = jwt.getClaim("realm_access");
        if (realmAccess != null && realmAccess.get("roles") instanceof List<?> roller) {
            roller.forEach(rol -> yetkiler.add(new SimpleGrantedAuthority("ROLE_" + rol)));
        }

        Map<String, Object> resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess != null) {
            resourceAccess.forEach((client, deger) -> {
                if (deger instanceof Map<?, ?> m && m.get("roles") instanceof List<?> roller) {
                    roller.forEach(rol -> yetkiler.add(new SimpleGrantedAuthority(client + ":" + rol)));
                }
            });
        }

        String ad = jwt.getClaimAsString("preferred_username");
        return new JwtAuthenticationToken(jwt, yetkiler, ad != null ? ad : jwt.getSubject());
    }
}