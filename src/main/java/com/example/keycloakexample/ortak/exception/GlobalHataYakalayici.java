package com.example.keycloakexample.ortak.exception;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

// Spring Boot'un varsayılan ProblemDetail işleyicisinden önce çalışır; alan hataları `hatalar` içinde kalır.
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
public class GlobalHataYakalayici {

    @ExceptionHandler(KayitBulunamadiException.class)
    ProblemDetail bulunamadi(KayitBulunamadiException ex) {
        return problem(HttpStatus.NOT_FOUND, "Kayıt bulunamadı", ex.getMessage());
    }

    @ExceptionHandler(IsKuraliException.class)
    ProblemDetail isKurali(IsKuraliException ex) {
        return problem(HttpStatus.CONFLICT, "İş kuralı ihlali", ex.getMessage());
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail veriButunlugu(DataIntegrityViolationException ex) {
        return problem(HttpStatus.CONFLICT, "Veri bütünlüğü hatası", "Kayıt benzersizlik veya ilişki kuralını ihlal ediyor");
    }

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    ProblemDetail eszamanliGuncelleme(ObjectOptimisticLockingFailureException ex) {
        return problem(HttpStatus.CONFLICT, "Eşzamanlı güncelleme", "Kayıt başka bir işlem tarafından değiştirildi");
    }

    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail yetkiYok(AccessDeniedException ex) {
        return problem(HttpStatus.FORBIDDEN, "Yetkisiz işlem", "Bu işlem için yetkiniz yok");
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail dogrulama(MethodArgumentNotValidException ex) {
        Map<String, String> hatalar = new LinkedHashMap<>();
        for (FieldError fe : ex.getBindingResult().getFieldErrors()) {
            hatalar.putIfAbsent(fe.getField(), fe.getDefaultMessage());
        }
        ProblemDetail pd = problem(HttpStatus.BAD_REQUEST, "Doğrulama hatası", "Gönderilen veriler geçersiz");
        pd.setProperty("hatalar", hatalar);
        return pd;
    }

    private static ProblemDetail problem(HttpStatus status, String baslik, String detay) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(status, detay);
        pd.setTitle(baslik);
        return pd;
    }
}
