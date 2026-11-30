# Keycloak import

Bu klasör `docker-compose.yaml` ile konteynerde `/opt/keycloak/data/import` olarak bağlanır. Keycloak başlangıçta buradaki `*.json` dosyalarını içe aktarır. Realm zaten varsa dosya yeniden uygulanmaz; yeni dosyayı görmek için realm'i admin konsolundan silip `keycloak` servisini yeniden oluşturun.

Bu depoda realm JSON'u yoktur. Kurulum admin konsolunda bir kez yapılır. Aynı kurulumun sonraki açılışta kendiliğinden gelmesi istenirse, konsoldaki realm aşağıdan dışa aktarılıp bu klasöre konur. Dosya kullanıcı ve client secret içerdiği için git'e girmez; `*.json` yok sayılır.

Dışa aktarmadan önce konsolda şunlar hazır olur:

1. Realm adı `ulastirma-lab`. Issuer `http://localhost:8080/realms/ulastirma-lab` olur. Yerel HTTP için realm SSL'i `none` olmalıdır.
2. Realm rolleri: `vatandas`, `memur`, `admin`.
3. Gruplar: `vatandaslar` rolü `vatandas`, `memurlar` rolü `memur`, `yoneticiler` rolleri `memur` ve `admin`.
4. Client `keyclock-example-api`: confidential, tarayıcı akışları ve direct access grants kapalı. Bu, API'nin audience değeridir.
5. Client `test-client`: public, direct access grants açık, PKCE `S256`.
6. Client scope `api-audience` içinde Audience mapper, hedef `keyclock-example-api`. Bu scope `test-client` üzerinde Default olur.
7. ali, veli, ayşe ve mehmet hesapları geçici şifre olmadan ilgili gruptadır. Ayşe'ye ayrıca `vatandas` rolü verilir.

Dışa aktarma, Keycloak kapalıyken yapılır. `keycloak-db` açık kalır:

```bash
docker compose stop keycloak
docker compose run --rm keycloak export \
  --dir /opt/keycloak/data/import \
  --realm ulastirma-lab \
  --users realm_file
docker compose start keycloak
```

Komut bu klasöre `ulastirma-lab-realm.json` yazar. Kullanıcılar dosyanın içindedir. Sonraki `docker compose up` bu dosyayı boş bir Keycloak veritabanına yükler.
