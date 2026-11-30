package com.example.keycloakexample.basvuru;

import com.example.keycloakexample.aractipi.entity.AracTipi;
import com.example.keycloakexample.basvuru.entity.Basvuru;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class BasvuruDurumTest {

    @Test
    void beklemedeykenGuncellenir() throws IsKuraliException {
        Basvuru basvuru = yeniBasvuru();

        basvuru.guncelle("34ABC124", aracTipi(), "yeni açıklama");

        assertEquals("34ABC124", basvuru.getPlaka());
        assertEquals(BasvuruDurumu.BEKLEMEDE, basvuru.getDurum());
    }

    @Test
    void onaylanmisBasvuruGuncellenemez() throws IsKuraliException {
        Basvuru basvuru = yeniBasvuru();
        basvuru.onayla("ayse", "Belgeler tam");

        assertThrows(IsKuraliException.class, () -> basvuru.guncelle("34ABC124", aracTipi(), "değişti"));
        assertEquals(BasvuruDurumu.ONAYLANDI, basvuru.getDurum());
    }

    @Test
    void reddedilmisBasvuruOnaylanamaz() throws IsKuraliException {
        Basvuru basvuru = yeniBasvuru();
        basvuru.reddet("ayse", "Eksik belge");

        assertThrows(IsKuraliException.class, () -> basvuru.onayla("mehmet", "Belgeler tam"));
        assertEquals(BasvuruDurumu.REDDEDILDI, basvuru.getDurum());
    }

    @Test
    void iptalEdilmisBasvuruOnaylanamaz() throws IsKuraliException {
        Basvuru basvuru = yeniBasvuru();
        basvuru.iptalEt();

        assertThrows(IsKuraliException.class, () -> basvuru.onayla("ayse", "Belgeler tam"));
        assertEquals(BasvuruDurumu.IPTAL, basvuru.getDurum());
    }

    private static Basvuru yeniBasvuru() {
        return new Basvuru("34ABC123", aracTipi(), "ilk kayıt", "ali-id", "ali");
    }

    private static AracTipi aracTipi() {
        return new AracTipi("OTOMOBIL", "Otomobil");
    }
}
