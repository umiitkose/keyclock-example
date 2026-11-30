package com.example.keycloakexample.basvuru.service;

import com.example.keycloakexample.aractipi.entity.AracTipi;
import com.example.keycloakexample.aractipi.repository.AracTipiRepository;
import com.example.keycloakexample.basvuru.BasvuruDurumu;
import com.example.keycloakexample.basvuru.dto.BasvuruDto;
import com.example.keycloakexample.basvuru.entity.Basvuru;
import com.example.keycloakexample.basvuru.repository.BasvuruRepository;
import com.example.keycloakexample.guvenlik.AktifKullanici;
import com.example.keycloakexample.guvenlik.AktifKullaniciServisi;
import com.example.keycloakexample.ortak.SayfaYaniti;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import com.example.keycloakexample.ortak.exception.KayitBulunamadiException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

@Service
@Transactional
public class BasvuruService {

    private final BasvuruRepository basvuruRepository;
    private final AracTipiRepository aracTipiRepository;
    private final AktifKullaniciServisi aktifKullaniciServisi;

    public BasvuruService(BasvuruRepository basvuruRepository, AracTipiRepository aracTipiRepository, AktifKullaniciServisi aktifKullaniciServisi) {
        this.basvuruRepository = basvuruRepository;
        this.aracTipiRepository = aracTipiRepository;
        this.aktifKullaniciServisi = aktifKullaniciServisi;
    }


    public BasvuruDto.Yanit olustur(BasvuruDto.Istek istek) throws KayitBulunamadiException {
        AktifKullanici kullanici = aktifKullaniciServisi.getir();
        Basvuru basvuru = new Basvuru(
                plakaNormalize(istek.plaka()),
                aktifAracTipi(istek.aracTipiId()),
                istek.aciklama(),
                kullanici.id(),             // Keycloak sub → sahip_id
                kullanici.kullaniciAdi());  // preferred_username → sahip_kullanici_adi
        return BasvuruDto.Yanit.from(basvuruRepository.saveAndFlush(basvuru));
    }

    @Transactional(readOnly = true)
    public SayfaYaniti<BasvuruDto.Yanit> benimBasvurularim(Pageable pageable) {
        String kullaniciId = aktifKullaniciServisi.getir().id();
        return SayfaYaniti.of(basvuruRepository.findBySahipId(kullaniciId, pageable)
                .map(BasvuruDto.Yanit::from));
    }

    private void sahibiOlmali(Basvuru basvuru) throws KayitBulunamadiException {
        if (!basvuru.sahibi(aktifKullaniciServisi.getir().id())) {
            throw new KayitBulunamadiException("Başvuru bulunamadı: " + basvuru.getId());
        }
    }

    public BasvuruDto.Yanit guncelle(Long id, BasvuruDto.Istek istek) throws KayitBulunamadiException, IsKuraliException {
        Basvuru basvuru = bul(id);
        sahibiOlmali(basvuru);
        basvuru.guncelle(plakaNormalize(istek.plaka()), aktifAracTipi(istek.aracTipiId()), istek.aciklama());
        return BasvuruDto.Yanit.from(basvuruRepository.saveAndFlush(basvuru));
    }

    // ===================== Yardımcılar =====================

    private Basvuru bul(Long id) throws KayitBulunamadiException {
        return basvuruRepository.findWithAracTipiById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Başvuru bulunamadı: " + id));
    }

    private AracTipi aktifAracTipi(Long id) throws KayitBulunamadiException {
        return aracTipiRepository.findById(id)
                .filter(AracTipi::isAktif)
                .orElseThrow(() -> new KayitBulunamadiException("Aktif araç tipi bulunamadı: " + id));
    }

    private static String plakaNormalize(String plaka) {
        return plaka.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);   // "34 abc 123" → "34ABC123"
    }
    // ===================== Vatandaş =====================

    public BasvuruDto.Yanit iptalEt(Long id) throws KayitBulunamadiException, IsKuraliException {
        Basvuru basvuru = bul(id);
        sahibiOlmali(basvuru);
        basvuru.iptalEt();
        return BasvuruDto.Yanit.from(basvuruRepository.saveAndFlush(basvuru));
    }

    // ===================== Ortak (sahibi veya memur/admin) =====================

    @Transactional(readOnly = true)
    public BasvuruDto.Yanit getir(Long id) throws KayitBulunamadiException {
        return BasvuruDto.Yanit.from(bul(id));
    }

    // ===================== Memur / admin =====================

    @Transactional(readOnly = true)
    public SayfaYaniti<BasvuruDto.Yanit> listele(BasvuruDurumu durum, Pageable pageable) {
        Page<Basvuru> sayfa = (durum == null)
                ? basvuruRepository.findAll(pageable)
                : basvuruRepository.findByDurum(durum, pageable);
        return SayfaYaniti.of(sayfa.map(BasvuruDto.Yanit::from));
    }

    @Transactional(readOnly = true)
    public Map<BasvuruDurumu, Long> istatistik() {
        Map<BasvuruDurumu, Long> sonuc = new EnumMap<>(BasvuruDurumu.class);
        for (BasvuruDurumu d : BasvuruDurumu.values()) {
            sonuc.put(d, basvuruRepository.countByDurum(d));
        }
        return sonuc;
    }

    public BasvuruDto.Yanit onayla(Long id, String not) throws IsKuraliException, KayitBulunamadiException {
        return degerlendir(id, not, true);
    }

    public BasvuruDto.Yanit reddet(Long id, String not) throws IsKuraliException, KayitBulunamadiException {
        return degerlendir(id, not, false);
    }

    public void sil(Long id) throws KayitBulunamadiException {
        basvuruRepository.delete(bul(id));
    }

    private BasvuruDto.Yanit degerlendir(Long id, String not, boolean onay) throws KayitBulunamadiException, IsKuraliException {
        AktifKullanici memur = aktifKullaniciServisi.getir();
        Basvuru basvuru = bul(id);

        // İş kuralı: memur kendi başvurusunu değerlendiremez
        if (basvuru.sahibi(memur.id())) {
            throw new IsKuraliException("Kendi başvurunuzu değerlendiremezsiniz");
        }

        if (onay) {
            basvuru.onayla(memur.kullaniciAdi(), not);
        } else {
            basvuru.reddet(memur.kullaniciAdi(), not);
        }
        return BasvuruDto.Yanit.from(basvuruRepository.saveAndFlush(basvuru));
    }
}