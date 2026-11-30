package com.example.keycloakexample.ortak;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import org.springframework.data.annotation.CreatedBy;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;

@MappedSuperclass //Kendi Tablosu yok, alanları alt sınıfların tablolarına ekler
@EntityListeners(AuditingEntityListener.class)
public abstract class DenetimliVarlik {

    @CreatedDate
    @Column(name = "olusturma_zamani", nullable = false, updatable = false)
    private Instant olusturmaZamani;

    @CreatedBy
    @Column(name = "olusturan", nullable = false, updatable = false, length = 100)
    private String olusturan;

    @LastModifiedDate
    @Column(name = "guncelleme_zamani")
    private Instant guncellemeZamani;

    @LastModifiedBy
    @Column(name = "guncelleyen", length = 100)
    private String guncelleyen;

    @Version
    @Column(name = "versiyon", nullable = false)
    private Long versiyon;

    public Instant getOlusturmaZamani() {
        return olusturmaZamani;
    }

    public String getOlusturan() {
        return olusturan;
    }

    public Instant getGuncellemeZamani() {
        return guncellemeZamani;
    }

    public String getGuncelleyen() {
        return guncelleyen;
    }

    public Long getVersiyon() {
        return versiyon;
    }
}