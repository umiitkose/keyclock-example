package com.example.keycloakexample.basvuru.dto;

import com.example.keycloakexample.basvuru.BasvuruDurumu;
import com.example.keycloakexample.basvuru.entity.Basvuru;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.Instant;

public final class BasvuruDto {

    private BasvuruDto() {
    }          // nesne oluşturulmasın, sadece kap

    /**
     * Oluşturma ve güncelleme isteğinin gövdesi.
     */
    public record Istek(
            @NotBlank(message = "Plaka zorunludur")
            @Pattern(regexp = "^(?i)(0[1-9]|[1-7][0-9]|8[01])\\s?[A-Z]{1,3}\\s?[0-9]{2,4}$",
                    message = "Geçerli bir plaka girin (ör. 34 ABC 123)")
            String plaka,

            @NotNull(message = "Araç tipi zorunludur")
            Long aracTipiId,

            @Size(max = 1000, message = "Açıklama en fazla 1000 karakter olabilir")
            String aciklama) {
    }

    /**
     * Memurun onay/red isteğinin gövdesi.
     */
    public record DegerlendirmeIstegi(
            @NotBlank(message = "Değerlendirme notu zorunludur")
            @Size(max = 1000, message = "Not en fazla 1000 karakter olabilir")
            String not) {
    }

    /**
     * API'nin döndürdüğü başvuru. sahipId bilerek yok: iç bir değer.
     */
    public record Yanit(
            Long id,
            String basvuruNo,
            String plaka,
            String aracTipiKod,
            String aracTipiAd,
            String aciklama,
            BasvuruDurumu durum,
            String sahipKullaniciAdi,
            String degerlendiren,
            String degerlendirmeNotu,
            Instant degerlendirmeZamani,
            Instant olusturmaZamani,
            Instant guncellemeZamani,
            String guncelleyen) {

        public static Yanit from(Basvuru b) {
            return new Yanit(
                    b.getId(),
                    b.getBasvuruNo(),
                    b.getPlaka(),
                    b.getAracTipi().getKod(),      // LAZY ilişki: transaction içinde çağrılmalı (3.8)
                    b.getAracTipi().getAd(),
                    b.getAciklama(),
                    b.getDurum(),
                    b.getSahipKullaniciAdi(),
                    b.getDegerlendiren(),
                    b.getDegerlendirmeNotu(),
                    b.getDegerlendirmeZamani(),
                    b.getOlusturmaZamani(),        // DenetimliVarlik'tan
                    b.getGuncellemeZamani(),
                    b.getGuncelleyen());
        }
    }
}