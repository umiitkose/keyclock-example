package com.example.keycloakexample.aractipi.service;

import com.example.keycloakexample.aractipi.dto.AracTipiDto;
import com.example.keycloakexample.aractipi.entity.AracTipi;
import com.example.keycloakexample.aractipi.repository.AracTipiRepository;
import com.example.keycloakexample.ortak.exception.IsKuraliException;
import com.example.keycloakexample.ortak.exception.KayitBulunamadiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class AracTipiService {

    private final AracTipiRepository repository;

    public AracTipiService(AracTipiRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<AracTipiDto.Yanit> aktifleriListele() {
        return repository.findAllByAktifTrueOrderByAdAsc().stream().map(AracTipiDto.Yanit::from).toList();
    }

    public AracTipiDto.Yanit olustur(AracTipiDto.Istek istek) throws IsKuraliException {
        if (repository.existsByKod(istek.kod())) {
            throw new IsKuraliException("Bu kodla bir araç tipi zaten var: " + istek.kod());
        }
        return AracTipiDto.Yanit.from(repository.save(new AracTipi(istek.kod(), istek.ad())));
    }

    public AracTipiDto.Yanit guncelle(Long id, AracTipiDto.Istek istek) throws IsKuraliException, KayitBulunamadiException {
        AracTipi tip = bul(id);
        if (repository.existsByKodAndIdNot(istek.kod(), id)) {
            throw new IsKuraliException("Bu kodla başka bir araç tipi var: " + istek.kod());
        }
        tip.guncelle(istek.kod(), istek.ad());
        return AracTipiDto.Yanit.from(tip);
    }

    private AracTipi bul(Long id) throws KayitBulunamadiException {
        return repository.findById(id)
                .orElseThrow(() -> new KayitBulunamadiException("Araç tipi bulunamadı: " + id));
    }
}