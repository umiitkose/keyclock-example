package com.example.keycloakexample.aractipi.dto;

import com.example.keycloakexample.aractipi.entity.AracTipi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class AracTipiDto {
    private AracTipiDto() { }

    public record Istek(
            @NotBlank(message = "Kod zorunludur") @Size(max = 20)
            @Pattern(regexp = "^[A-Z0-9_]+$", message = "Kod sadece büyük harf, rakam ve _ içerebilir")
            String kod,
            @NotBlank(message = "Ad zorunludur") @Size(max = 100)
            String ad) { }

    public record Yanit(Long id, String kod, String ad, boolean aktif) {

        public static Yanit from(AracTipi t) {
            return new Yanit(t.getId(), t.getKod(), t.getAd(), t.isAktif());
        }

    }
}