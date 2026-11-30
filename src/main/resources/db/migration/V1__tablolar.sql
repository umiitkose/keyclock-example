-- =====================================================================
-- V1: Uygulama tabloları
-- =====================================================================

-- Araç tipleri: referans (sabit) veri. Sadece admin yönetir.
create table arac_tipi (
                           id                bigserial    primary key,
                           kod               varchar(20)  not null unique,
                           ad                varchar(100) not null,
                           aktif             boolean      not null default true,

    -- denetim alanları (DenetimliVarlik)
                           olusturma_zamani  timestamp with time zone not null,
                           olusturan         varchar(100) not null,
                           guncelleme_zamani timestamp with time zone,
                           guncelleyen       varchar(100),
                           versiyon          bigint       not null default 0
);

-- Başvurular: vatandaş oluşturur, memur değerlendirir.
create table basvuru (
                         id                   bigserial     primary key,
                         basvuru_no           varchar(30)   not null unique,
                         plaka                varchar(15)   not null,
                         arac_tipi_id         bigint        not null references arac_tipi (id),
                         aciklama             varchar(1000),
                         durum                varchar(20)   not null,

    -- sahiplik: Keycloak'tan
                         sahip_id             varchar(64)   not null,   -- token'daki 'sub'
                         sahip_kullanici_adi  varchar(100)  not null,   -- token'daki 'preferred_username'

    -- memur değerlendirmesi
                         degerlendiren        varchar(100),
                         degerlendirme_notu   varchar(1000),
                         degerlendirme_zamani timestamp with time zone,

    -- denetim alanları (DenetimliVarlik)
                         olusturma_zamani     timestamp with time zone not null,
                         olusturan            varchar(100)  not null,
                         guncelleme_zamani    timestamp with time zone,
                         guncelleyen          varchar(100),
                         versiyon             bigint        not null default 0,

                         constraint chk_basvuru_durum
                             check (durum in ('BEKLEMEDE', 'ONAYLANDI', 'REDDEDILDI', 'IPTAL'))
);

-- En sık sorgular için index'ler
create index idx_basvuru_sahip on basvuru (sahip_id);   -- "benim başvurularım"
create index idx_basvuru_durum on basvuru (durum);      -- "bekleyenler"