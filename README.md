# Keycloak Example

Keycloak ile korunan bir araç tescil başvuru API'si. Vatandaş başvuru açar, memur değerlendirir, admin kayıt ve araç tiplerini yönetir.

Uygulama bir OAuth2 resource server'dır: access token'ı Keycloak imzalar, Spring imza, süre, `iss` ve `aud` alanlarını doğrular. Roller token'daki `realm_access.roles` claim'inden gelir. Başvurunun sahibi token'daki `sub` değeridir; kullanıcı adı değişse de sahiplik bozulmaz.

## Sürümler

| Parça | Sürüm |
| --- | --- |
| Java | 21 |
| Spring Boot | 4.2 |
| Keycloak | 26.8.2 |
| PostgreSQL | 17 |

Java paketleri `com.example.keycloakexample` altındadır. Keycloak client kimliği kasıtlı olarak `keyclock-example-api` yazılır; `application.yml` içindeki `audiences` değeri bununla aynıdır.

## Çalıştırma

```bash
docker compose up -d
./mvnw spring-boot:run
```

| Servis | Adres |
| --- | --- |
| Keycloak | http://localhost:8080 (`admin` / `admin`) |
| Uygulama | http://localhost:8081 |
| Uygulama veritabanı | `localhost:5433/basvuru` (`app` / `app`) |

`docker compose` Keycloak ve iki PostgreSQL başlatır. Realm ayarları admin konsolunda bir kez yapılır. Aynı kurulumun dosyadan yüklenmesi istenirse realm, [keycloak/import/README.md](keycloak/import/README.md) içindeki adımlarla dışa aktarılıp `keycloak/import` klasörüne konur; Keycloak başlangıçta bu JSON'u içe aktarır. Keycloak'un kendi veritabanı dışarı açılmaz.

### Keycloak

1. Realm adı `ulastirma-lab`. Issuer adresi `http://localhost:8080/realms/ulastirma-lab` olmalı.
2. Realm rolleri: `vatandas`, `memur`, `admin`.
3. Gruplar: `vatandaslar` → vatandas, `memurlar` → memur, `yoneticiler` → memur ve admin.
4. Client `keyclock-example-api`: confidential, tarayıcı akışları kapalı. Bu, API'nin audience değeridir.
5. Client `test-client`: public, Direct access grants açık, PKCE `S256`. Token almak için kullanılır.
6. Client scope `api-audience` içinde Audience mapper, hedef `keyclock-example-api`. Bu scope `test-client` üzerinde Default olmalıdır. Yoksa token'da `aud` bulunmaz ve API 401 döner.

Aşağıdaki hesaplar yalnızca yerel deneme içindir. Şifreler geçici olmamalıdır.

| Kullanıcı | Şifre | Roller |
| --- | --- | --- |
| ali | `Ali123!` | vatandas |
| veli | `Veli123!` | vatandas |
| ayse | `Ayse123!` | memur, vatandas |
| mehmet | `Mehmet123!` | memur, admin |

Token:

```bash
curl -s -X POST http://localhost:8080/realms/ulastirma-lab/protocol/openid-connect/token \
  -d grant_type=password -d client_id=test-client \
  -d username=ali -d password='Ali123!'
```

Aynı istekler [requests.http](requests.http) dosyasındadır. IntelliJ HTTP Client token'ı `{{ali}}` gibi değişkenlere yazar.

Postman'a aktarmak için **Import** penceresine şu iki dosyayı bırakın:

- [keycloak-example.postman_collection.json](postman/keycloak-example.postman_collection.json)
- [Yerel.postman_environment.json](postman/Yerel.postman_environment.json)

Çalıştırmadan önce **Yerel** environment'ını seçin. **Kimlik** klasöründeki her giriş, bu environment içindeki `token` değerini son access token ile değiştirir. **Kimim** dahil sonraki istekler bu değeri kullanır. Yeni başvurunun numarası `{{basvuruId}}` olur.

## Uç noktalar

Kimlik doğrulama `Authorization: Bearer <access_token>` ile yapılır. `/api/public/**` ve `/actuator/health` açıktır. Diğer `/api/**` yolları token ister. Eşleşmeyen adresler reddedilir.

| Adres | vatandas | memur | admin |
| --- | --- | --- | --- |
| `GET /api/me` | kendi profili | kendi profili | kendi profili |
| `GET /api/arac-tipleri` | evet | evet | evet |
| `POST /api/arac-tipleri` | hayır | hayır | evet |
| `POST /api/basvurular` | evet | hayır | hayır |
| `GET /api/basvurular/benim` | kendi kayıtları | hayır | hayır |
| `GET /api/basvurular/{id}` | sadece kendi | evet | evet |
| `PUT /api/basvurular/{id}` | sadece kendi, `BEKLEMEDE` | hayır | hayır |
| `POST /api/basvurular/{id}/iptal` | sadece kendi, `BEKLEMEDE` | hayır | hayır |
| `GET /api/basvurular` | hayır | evet | evet |
| `GET /api/basvurular/istatistik` | hayır | evet | evet |
| `POST /api/basvurular/{id}/onay` | hayır | evet, kendi kaydı hariç | evet, kendi kaydı hariç |
| `POST /api/basvurular/{id}/red` | hayır | evet, kendi kaydı hariç | evet, kendi kaydı hariç |
| `DELETE /api/basvurular/{id}` | hayır | hayır | evet |

Plaka kayda geçmeden büyük harfe çevrilir ve boşlukları silinir: `34 abc 123` → `34ABC123`. Onay, red, güncelleme ve iptal yalnızca `BEKLEMEDE` durumundayken geçerlidir. Ayşe hem memur hem vatandaştır; kendi başvurusunu onaylayamaz.

Liste uçları `page`, `size` ve `sort` kabul eder. Varsayılan sayfa boyu 20, sıra `id` azalan.

## Hatalar

Gövde [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) ProblemDetail biçimindedir.

| HTTP | Ne zaman | `title` |
| --- | --- | --- |
| 401 | Token yok, imza, süre, `iss` veya `aud` hatalı | gövde boş olabilir; sebep `WWW-Authenticate` başlığındadır |
| 400 | `@Valid` başarısız | Doğrulama hatası (`hatalar` alanında alan adı → mesaj) |
| 403 | Rol veya sahiplik uymuyor | Yetkisiz işlem |
| 404 | Kayıt yok | Kayıt bulunamadı |
| 409 | Durum, çıkar çatışması, tekrarlayan kod, eşzamanlı güncelleme | İş kuralı ihlali, Veri bütünlüğü hatası veya Eşzamanlı güncelleme |

## Test

```bash
./mvnw test
```

Yetki testleri Keycloak ve veritabanı açmaz; sahte JWT kullanır. `BasvuruDurumTest` durum geçişlerini bellekte doğrular: onay, red ve iptal sonrası başvuru kilitlenir.

## Kapsam dışı

Bu örnek yerel geliştirme içindir. Production Keycloak (`start --optimized`), SMTP, e-posta doğrulama ve token'ın anında iptali yoktur. Kullanıcı devre dışı kalsa da eldeki access token süresi dolana kadar geçerlidir. Realm export'u kullanıcı ve secret içeriyorsa git'e konmaz.
