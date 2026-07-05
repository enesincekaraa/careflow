# CareFlow

Production seviyesinde bir hasta yönetim sistemi — mikroservis mimarisi, gRPC, Kafka ve Kubernetes ile inşa ediliyor.

Bu proje, mikroservis mimarisini, servisler arası senkron (gRPC) ve asenkron (Kafka) iletişimi, ve container orkestrasyonunu (Kubernetes) uçtan uca öğrenmek/uygulamak amacıyla geliştiriliyor.

## Mimari

```
                     ┌─────────────────┐
                     │  patient-service │
                     │   (Java 21)      │
                     └────────┬─────────┘
                              │
                 ┌────────────┼────────────┐
                 │ gRPC                    │ Kafka (async)
                 ▼                         ▼
        ┌─────────────────┐      ┌──────────────────┐
        │ billing-service  │      │ analytics-service │
        │  (Java 21)       │      │   (Java 21)        │
        └─────────────────┘      └──────────────────┘
```

- **patient-service** — hasta CRUD işlemleri, sistemin ana giriş noktası
- **billing-service** — patient-service'ten **gRPC + Protobuf** üzerinden senkron çağrılarla tetiklenen faturalama hesabı yönetimi
- **analytics-service** — patient-service'in **Kafka**'ya yayınladığı event'leri tüketen, gerçek zamanlı istatistik üreten servis (şehir bazlı dağılım, yaş grubu dağılımı, günlük kayıt sayıları)

## Teknoloji Yığını

- **Dil / Framework:** Java 21, Spring Boot 3.5
- **Veritabanı:** PostgreSQL (servis başına ayrı veritabanı)
- **Servisler arası iletişim:** gRPC (Protobuf), Apache Kafka
- **Containerization:** Docker, Docker Compose
- **Orkestrasyon:** Kubernetes (Minikube) — geliştirme aşamasında
- **ID stratejisi:** TSID (zaman sıralı, dağıtık sistemlere uygun benzersiz ID)
- **Monitoring/Test araçları:** Kafka UI, grpcurl/grpcui, k6 (load testing)

## Mimari Kararlar

- **TSID over auto-increment:** Mikroservis mimarisinde ID çakışmalarını önlemek için her serviste TSID kullanıldı.
- **Paylaşılan Protobuf modülü:** `careflow-grpc-proto`, patient-service ve billing-service arasında `.proto` sözleşmesini tek kaynaktan yöneten ayrı bir Maven modülü olarak tasarlandı.
- **Compensating transaction:** patient-service, billing-service'e gRPC çağrısı başarısız olursa oluşturduğu hasta kaydını geri alır (rollback) — dağıtık sistemlerde tutarlılığı korumak için basit bir Saga Pattern uygulaması.
- **Best-effort event publishing:** Kafka'ya event yayınlama başarısız olsa bile, ana iş akışı (hasta/billing kaydı) etkilenmez — sadece loglanır.

## Faz Durumu

- [x] **Faz 0** — Ortam kurulumu (Minikube, kubectl, Docker)
- [x] **Faz 1** — patient-service (CRUD, PostgreSQL, validation, Docker)
- [x] **Faz 2** — billing-service entegrasyonu (gRPC, Protobuf, paylaşılan proto modülü)
- [x] **Faz 3** — analytics-service (Kafka producer/consumer, gerçek zamanlı istatistikler)
- [ ] **Faz 4** — auth-service (JWT) + api-gateway (Spring Cloud Gateway)
- [ ] **Faz 5** — Kubernetes deployment (Deployment, Service, ConfigMap, Secret, Ingress)

## Performans

Faz 3 sonunda, tüm pipeline (patient-service → billing-service gRPC çağrısı → Kafka event yayını → analytics-service tüketimi) [k6](https://k6.io) ile yük testine tabi tutuldu:

- **~2.800 istek/saniye** işlem kapasitesi
- **%100 başarı oranı** (0 hata)
- Ortalama gecikme: **3.5ms**, p95: **8.84ms**

## Yerel Geliştirme

```bash
# Tüm servisleri ve altyapıyı (PostgreSQL, Kafka) ayağa kaldır
docker compose up -d

# Kafka mesajlarını görsel olarak izlemek için
open http://localhost:8080

# Bir hasta oluştur (patient-service -> billing-service + analytics-service zincirini tetikler)
curl -X POST http://localhost:4000/patients \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Patient","email":"test@example.com","address":"Istanbul, Turkey","dateOfBirth":"1995-05-10"}'
```

## Servis Portları

| Servis | REST Port | gRPC Port |
|---|---|---|
| patient-service | 4000 | - |
| billing-service | 4001 | 9001 |
| analytics-service | 4002 | - |
| Kafka UI | 8080 | - |

---

Geliştirme sürecinde her fazın notları ve kararları [buradaki commit geçmişinde](../../commits/main) takip edilebilir.
