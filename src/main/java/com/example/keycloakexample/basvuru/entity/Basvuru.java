package com.example.keycloakexample.basvuru.entity;

import com.example.keycloakexample.aractipi.entity.AracTipi;
import com.example.keycloakexample.basvuru.BasvuruDurumu;
import com.example.keycloakexample.ortak.DenetimliVarlik;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import jakarta.persistence.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;

@Entity
@Table(name = "basvuru")
public class Basvuru extends DenetimliVarlik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "basvuru_no", nullable = false, unique = true, length = 30)
    private String basvuruNo;

    @Column(nullable = false, length = 15)
    private String plaka;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "arac_tipi_id", nullable = false)
    private AracTipi aracTipi;

    @Column(length = 1000)
    private String aciklama;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BasvuruDurumu durum = BasvuruDurumu.BEKLEMEDE;

    @Column(name = "sahip_id", nullable = false, length = 64)
    private String sahipId;                 // Keycloak sub

    @Column(name = "sahip_kullanici_adi", nullable = false, length = 100)
    private String sahipKullaniciAdi;       // Keycloak preferred_username

    @Column(length = 100)
    private String degerlendiren;

    @Column(name = "degerlendirme_notu", length = 1000)
    private String degerlendirmeNotu;

    @Column(name = "degerlendirme_zamani")
    private Instant degerlendirmeZamani;

    protected Basvuru() {
    }

    public Basvuru(String plaka, AracTipi aracTipi, String aciklama,
                   String sahipId, String sahipKullaniciAdi) {
        this.basvuruNo = yeniBasvuruNo();
        this.plaka = plaka;
        this.aracTipi = aracTipi;
        this.aciklama = aciklama;
        this.sahipId = sahipId;
        this.sahipKullaniciAdi = sahipKullaniciAdi;
    }

    public void guncelle(String plaka, AracTipi aracTipi, String aciklama) throws IsKuraliException {
        beklemedeOlmali("güncellenemez");
        this.plaka = plaka;
        this.aracTipi = aracTipi;
        this.aciklama = aciklama;
    }

    public void iptalEt() throws IsKuraliException {
        beklemedeOlmali("iptal edilemez");
        this.durum = BasvuruDurumu.IPTAL;
    }

    public void onayla(String memur, String not) throws IsKuraliException {
        beklemedeOlmali("onaylanamaz");
        this.durum = BasvuruDurumu.ONAYLANDI;
        degerlendirmeyiKaydet(memur, not);
    }

    public void reddet(String memur, String not) throws IsKuraliException {
        beklemedeOlmali("reddedilemez");
        this.durum = BasvuruDurumu.REDDEDILDI;
        degerlendirmeyiKaydet(memur, not);
    }

    public boolean sahibi(String kullaniciId) {
        return sahipId.equals(kullaniciId);
    }

    private void degerlendirmeyiKaydet(String memur, String not) {
        this.degerlendiren = memur;
        this.degerlendirmeNotu = not;
        this.degerlendirmeZamani = Instant.now();
    }

    private void beklemedeOlmali(String islem) throws IsKuraliException {
        if (durum != BasvuruDurumu.BEKLEMEDE) {
            throw new IsKuraliException("Durumu " + durum + " olan başvuru " + islem);
        }
    }

    private static String yeniBasvuruNo() {
        String tarih = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String rastgele = UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
        return "BSV-" + tarih + "-" + rastgele;   // ör. BSV-20261126-3F9A1C2B
    }

    public Long getId() {
        return id;
    }

    public String getBasvuruNo() {
        return basvuruNo;
    }

    public String getPlaka() {
        return plaka;
    }

    public AracTipi getAracTipi() {
        return aracTipi;
    }

    public String getAciklama() {
        return aciklama;
    }

    public BasvuruDurumu getDurum() {
        return durum;
    }

    public String getSahipId() {
        return sahipId;
    }

    public String getSahipKullaniciAdi() {
        return sahipKullaniciAdi;
    }

    public String getDegerlendiren() {
        return degerlendiren;
    }

    public String getDegerlendirmeNotu() {
        return degerlendirmeNotu;
    }

    public Instant getDegerlendirmeZamani() {
        return degerlendirmeZamani;
    }

    // tüm alanlar için getter'lar
}
