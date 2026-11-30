package com.example.keycloakexample.basvuru.controller;

import com.example.keycloakexample.basvuru.BasvuruDurumu;
import com.example.keycloakexample.basvuru.dto.BasvuruDto;
import com.example.keycloakexample.basvuru.service.BasvuruService;
import com.example.keycloakexample.ortak.SayfaYaniti;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import com.example.keycloakexample.ortak.exception.KayitBulunamadiException;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;

@RestController
@RequestMapping("/api/basvurular")
public class BasvuruController {

    private final BasvuruService service;

    public BasvuruController(BasvuruService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasRole('vatandas')")
    public ResponseEntity<BasvuruDto.Yanit> olustur(@Valid @RequestBody BasvuruDto.Istek istek) throws KayitBulunamadiException {
        BasvuruDto.Yanit yanit = service.olustur(istek);
        URI konum = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(yanit.id()).toUri();
        return ResponseEntity.created(konum).body(yanit);
    }

    @GetMapping("/benim")
    @PreAuthorize("hasRole('vatandas')")
    public SayfaYaniti<BasvuruDto.Yanit> benim(
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.benimBasvurularim(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('memur', 'admin') or @basvuruYetki.sahibiMi(#id, authentication)")
    public BasvuruDto.Yanit getir(@PathVariable Long id) throws KayitBulunamadiException {
        return service.getir(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('vatandas') and @basvuruYetki.sahibiMi(#id, authentication)")
    public BasvuruDto.Yanit guncelle(@PathVariable Long id, @Valid @RequestBody BasvuruDto.Istek istek)
            throws KayitBulunamadiException, IsKuraliException {
        return service.guncelle(id, istek);
    }

    @PostMapping("/{id}/iptal")
    @PreAuthorize("hasRole('vatandas') and @basvuruYetki.sahibiMi(#id, authentication)")
    public BasvuruDto.Yanit iptal(@PathVariable Long id) throws KayitBulunamadiException, IsKuraliException {
        return service.iptalEt(id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('memur', 'admin')")
    public SayfaYaniti<BasvuruDto.Yanit> listele(
            @RequestParam(required = false) BasvuruDurumu durum,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listele(durum, pageable);
    }

    @GetMapping("/istatistik")
    @PreAuthorize("hasAnyRole('memur', 'admin')")
    public Map<BasvuruDurumu, Long> istatistik() {
        return service.istatistik();
    }

    @PostMapping("/{id}/onay")
    @PreAuthorize("hasAnyRole('memur', 'admin')")
    public BasvuruDto.Yanit onayla(@PathVariable Long id,
                                   @Valid @RequestBody BasvuruDto.DegerlendirmeIstegi istek) throws IsKuraliException, KayitBulunamadiException {
        return service.onayla(id, istek.not());
    }

    @PostMapping("/{id}/red")
    @PreAuthorize("hasAnyRole('memur', 'admin')")
    public BasvuruDto.Yanit reddet(@PathVariable Long id,
                                   @Valid @RequestBody BasvuruDto.DegerlendirmeIstegi istek)
            throws IsKuraliException, KayitBulunamadiException {
        return service.reddet(id, istek.not());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('admin')")
    public void sil(@PathVariable Long id) throws KayitBulunamadiException {
        service.sil(id);
    }
}