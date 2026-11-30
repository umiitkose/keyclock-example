package com.example.keycloakexample.aractipi.entity;

import com.example.keycloakexample.ortak.DenetimliVarlik;
import jakarta.persistence.*;

@Entity
@Table(name = "arac_tipi")
public class AracTipi extends DenetimliVarlik {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String kod;

    @Column(nullable = false, length = 100)
    private String ad;

    @Column(nullable = false)
    private boolean aktif = true;

    protected AracTipi() { }

    public AracTipi(String kod, String ad) {
        this.kod = kod;
        this.ad = ad;
    }

    public void guncelle(String kod, String ad) { this.kod = kod; this.ad = ad; }
    public void pasiflestir() { this.aktif = false; }
    public void aktiflestir() { this.aktif = true; }

    public Long getId() {
        return id;
    }

    public String getKod() {
        return kod;
    }

    public String getAd() {
        return ad;
    }

    public boolean isAktif() {
        return aktif;
    }

    // getter'lar: getId(), getKod(), getAd(), isAktif()
}