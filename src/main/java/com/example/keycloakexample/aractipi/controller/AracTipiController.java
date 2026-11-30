package com.example.keycloakexample.aractipi.controller;

import com.example.keycloakexample.aractipi.dto.AracTipiDto;
import com.example.keycloakexample.aractipi.service.AracTipiService;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/arac-tipleri")
public class AracTipiController {

    private final AracTipiService service;

    public AracTipiController(AracTipiService service) { this.service = service; }

    @GetMapping
    public List<AracTipiDto.Yanit> aktifler() {
        return service.aktifleriListele();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('admin')")
    public AracTipiDto.Yanit olustur(@Valid @RequestBody AracTipiDto.Istek istek) throws IsKuraliException {
        return service.olustur(istek);
    }
}