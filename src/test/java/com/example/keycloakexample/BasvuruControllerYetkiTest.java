package com.example.keycloakexample;

import com.example.keycloakexample.basvuru.controller.BasvuruController;
import com.example.keycloakexample.basvuru.dto.BasvuruDto;
import com.example.keycloakexample.basvuru.service.BasvuruService;
import com.example.keycloakexample.config.SecurityConfig;
import com.example.keycloakexample.guvenlik.BasvuruYetki;
import com.example.keycloakexample.ortak.SayfaYaniti;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(BasvuruController.class)
@Import(SecurityConfig.class)
class BasvuruControllerYetkiTest {

    private static final String GECERLI_BASVURU = """
            {"plaka":"34 ABC 123","aracTipiId":1}
            """;

    private static final String GECERSIZ_PLAKA = """
            {"plaka":"ABC","aracTipiId":1}
            """;

    private static final String DEGERLENDIRME = """
            {"not":"Belgeler tam"}
            """;

    @Autowired
    MockMvc mvc;

    @MockitoBean
    BasvuruService basvuruService;

    @MockitoBean(name = "basvuruYetki")
    BasvuruYetki basvuruYetki;

    @MockitoBean
    JwtDecoder jwtDecoder;

    private static RequestPostProcessor vatandas() {
        return jwt().jwt(j -> j.subject("ali-id").claim("preferred_username", "ali"))
                .authorities(new SimpleGrantedAuthority("ROLE_vatandas"));
    }

    private static RequestPostProcessor memur() {
        return jwt().jwt(j -> j.subject("ayse-id").claim("preferred_username", "ayse"))
                .authorities(new SimpleGrantedAuthority("ROLE_memur"));
    }

    private static RequestPostProcessor admin() {
        return jwt().jwt(j -> j.subject("mehmet-id").claim("preferred_username", "mehmet"))
                .authorities(new SimpleGrantedAuthority("ROLE_admin"), new SimpleGrantedAuthority("ROLE_memur"));
    }

    @Test
    void tokensizIstek401() throws Exception {
        mvc.perform(get("/api/basvurular/benim"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void vatandasTumBasvurulariListeleyemez() throws Exception {
        mvc.perform(get("/api/basvurular").with(vatandas()))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasBaskasininBasvurusunuGoremez() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(false);
        mvc.perform(get("/api/basvurular/5").with(vatandas()))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Yetkisiz işlem"));
    }

    @Test
    void sadeceAdminSilebilir() throws Exception {
        mvc.perform(delete("/api/basvurular/1").with(memur())).andExpect(status().isForbidden());
        mvc.perform(delete("/api/basvurular/1").with(vatandas())).andExpect(status().isForbidden());
        mvc.perform(delete("/api/basvurular/1").with(admin())).andExpect(status().isNoContent());
    }

    @Test
    void memurBasvurulariListeler() throws Exception {
        given(basvuruService.listele(any(), any())).willReturn(new SayfaYaniti<>(List.of(), 0, 20, 0, 0));

        mvc.perform(get("/api/basvurular").with(memur()))
                .andExpect(status().isOk());
    }

    @Test
    void memurBasvuruOlusturamaz() throws Exception {
        mvc.perform(post("/api/basvurular").with(memur())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GECERLI_BASVURU))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasKendiBasvurusunuGorur() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(true);
        given(basvuruService.getir(5L)).willReturn(ornekYanit());

        mvc.perform(get("/api/basvurular/5").with(vatandas()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void memurSahibiOlmasaDaGorur() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(false);
        given(basvuruService.getir(5L)).willReturn(ornekYanit());

        mvc.perform(get("/api/basvurular/5").with(memur()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void gecersizPlaka400() throws Exception {
        mvc.perform(post("/api/basvurular").with(vatandas())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GECERSIZ_PLAKA))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.hatalar.plaka").exists());
    }

    @Test
    void vatandasKendiBasvurulariniListeler() throws Exception {
        given(basvuruService.benimBasvurularim(any())).willReturn(new SayfaYaniti<>(List.of(), 0, 20, 0, 0));

        mvc.perform(get("/api/basvurular/benim").with(vatandas()))
                .andExpect(status().isOk());
    }

    @Test
    void memurBenimListesiniGoremez() throws Exception {
        mvc.perform(get("/api/basvurular/benim").with(memur()))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasKendiBasvurusunuGunceller() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(true);
        given(basvuruService.guncelle(eq(5L), any())).willReturn(ornekYanit());

        mvc.perform(put("/api/basvurular/5").with(vatandas())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GECERLI_BASVURU))
                .andExpect(status().isOk());
    }

    @Test
    void vatandasBaskasininBasvurusunuGuncelleyemez() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(false);

        mvc.perform(put("/api/basvurular/5").with(vatandas())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(GECERLI_BASVURU))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasKendiBasvurusunuIptalEder() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(true);
        given(basvuruService.iptalEt(5L)).willReturn(ornekYanit());

        mvc.perform(post("/api/basvurular/5/iptal").with(vatandas()))
                .andExpect(status().isOk());
    }

    @Test
    void vatandasBaskasininBasvurusunuIptalEdemez() throws Exception {
        given(basvuruYetki.sahibiMi(eq(5L), any())).willReturn(false);

        mvc.perform(post("/api/basvurular/5/iptal").with(vatandas()))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasOnaylayamaz() throws Exception {
        mvc.perform(post("/api/basvurular/5/onay").with(vatandas())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DEGERLENDIRME))
                .andExpect(status().isForbidden());
    }

    @Test
    void vatandasReddedemez() throws Exception {
        mvc.perform(post("/api/basvurular/5/red").with(vatandas())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DEGERLENDIRME))
                .andExpect(status().isForbidden());
    }

    @Test
    void memurIstatistikGorur() throws Exception {
        given(basvuruService.istatistik()).willReturn(Map.of());

        mvc.perform(get("/api/basvurular/istatistik").with(memur()))
                .andExpect(status().isOk());
    }

    @Test
    void vatandasIstatistikGoremez() throws Exception {
        mvc.perform(get("/api/basvurular/istatistik").with(vatandas()))
                .andExpect(status().isForbidden());
    }

    @Test
    void memurBasvuruyuReddeder() throws Exception {
        given(basvuruService.reddet(eq(5L), eq("Belgeler tam"))).willReturn(ornekYanit());

        mvc.perform(post("/api/basvurular/5/red").with(memur())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(DEGERLENDIRME))
                .andExpect(status().isOk());
    }

    private static BasvuruDto.Yanit ornekYanit() {
        return new BasvuruDto.Yanit(
                5L,
                "BSV-20261130-3F9A1C2B",
                "34ABC123",
                "OTOMOBIL",
                "Otomobil",
                null,
                com.example.keycloakexample.basvuru.BasvuruDurumu.BEKLEMEDE,
                "ali",
                null,
                null,
                null,
                Instant.parse("2026-11-30T00:00:00Z"),
                null,
                null);
    }
}
