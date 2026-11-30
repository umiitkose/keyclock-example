package com.example.keycloakexample.ortak;

import org.springframework.data.domain.Page;

import java.util.List;

public record SayfaYaniti<T>(List<T> icerik, int sayfa, int boyut, long toplamKayit, int toplamSayfa) {
    public static <T> SayfaYaniti<T> of(Page<T> page) {
        return new SayfaYaniti<>(page.getContent(), page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }
}