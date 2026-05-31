# SIMBADA PANGAN

**Sistem Informasi Manajemen Basis Data Pangan**

Tema: Ketahanan Pangan (Smart Food Security System)

---

## Deskripsi

SIMBADA PANGAN adalah sistem informasi berbasis teknologi modern yang dirancang untuk mengelola data pangan di tingkat desa/kecamatan. Sistem ini dibangun menggunakan pendekatan **Pemrograman Berorientasi Objek (OOP)** dengan framework **Spring Boot 3.x** pada bahasa pemrograman Java 17+.

---

## Prinsip OOP yang Diterapkan

| Prinsip | Implementasi |
|---------|-------------|
| **Encapsulation** | Semua entity menggunakan private fields dengan getter/setter |
| **Inheritance** | `BaseEntity` sebagai superclass untuk semua entity |
| **Polymorphism** | Method `@Override` pada ServiceImpl dan `konfirmasi()`/`batalkan()` pada Distribusi |
| **Interface** | Service layer dipisahkan menjadi interface dan implementation |
| **Abstract Class** | `BaseEntity` sebagai abstract class dengan atribut umum |

---

## Technology Stack

- **Java 17+**
- **Spring Boot 3.2.0**
- **Spring Data JPA** (Hibernate)
- **Spring Security** (Basic Auth)
- **MySQL** (Database)
- **Maven**
- **Lombok**

---

## Entity/Database Structure

### 6 Tabel Utama:
1. `users` - Data pengguna sistem
2. `kelompok_tani` - Data kelompok tani
3. `petani` - Data individu petani
4. `komoditas` - Data komoditas pangan
5. `stok_pangan` - Data stok per gudang
6. `distribusi` - Data transaksi distribusi

### Junction Table:
- `komoditas_kelompok_tani` - Many-to-Many relationship

### Relasi:
- **One-to-Many**: kelompok_tani → petani
- **One-to-Many**: komoditas → stok_pangan
- **One-to-Many**: komoditas → distribusi
- **One-to-Many**: users → stok_pangan
- **One-to-Many**: users → distribusi
- **Many-to-Many**: komoditas ↔ kelompok_tani

---

## REST API Endpoints

Base URL: `/api/v1`

### Auth (1 endpoint)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| POST | `/auth/login` | Login sistem |

### Petani (5 endpoints)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/petani` | Get all petani |
| GET | `/petani/{id}` | Get petani by ID |
| POST | `/petani` | Create petani |
| PUT | `/petani/{id}` | Update petani |
| DELETE | `/petani/{id}` | Delete petani |

### Kelompok Tani (4 endpoints)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/kelompok-tani` | Get all kelompok tani |
| GET | `/kelompok-tani/{id}` | Get kelompok tani by ID |
| POST | `/kelompok-tani` | Create kelompok tani |
| DELETE | `/kelompok-tani/{id}` | Delete kelompok tani |

### Komoditas (4 endpoints)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/komoditas` | Get all komoditas |
| GET | `/komoditas/{id}` | Get komoditas by ID |
| POST | `/komoditas` | Create komoditas |
| DELETE | `/komoditas/{id}` | Delete komoditas |

### Stok Pangan (4 endpoints)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/stok` | Get all stok |
| GET | `/stok/{id}` | Get stok by ID |
| POST | `/stok` | Create stok |
| DELETE | `/stok/{id}` | Delete stok |

### Distribusi (6 endpoints)
| Method | Endpoint | Deskripsi |
|--------|----------|-----------|
| GET | `/distribusi` | Get all distribusi |
| GET | `/distribusi/{id}` | Get distribusi by ID |
| POST | `/distribusi` | Create distribusi |
| PATCH | `/distribusi/{id}/konfirmasi` | Konfirmasi distribusi (Polymorphism) |
| PATCH | `/distribusi/{id}/batalkan` | Batalkan distribusi (Polymorphism) |
| DELETE | `/distribusi/{id}` | Delete distribusi |

---

## Cara Menjalankan

### 1. Setup Database
Pastikan MySQL sudah terinstall dan buat database:
```sql
CREATE DATABASE IF NOT EXISTS simbada_pangan;
```

### 2. Konfigurasi
Edit file `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/simbada_pangan
spring.datasource.username=root
spring.datasource.password=password_anda
```

### 3. Build dan Run
```bash
# Build project
mvn clean install

# Run application
mvn spring-boot:run
```

### 4. Akses API
- Base URL: `http://localhost:8080/api/v1`
- Swagger UI: `http://localhost:8080/swagger-ui.html` (jika dikonfigurasi)

---

## Arsitektur Layered

```
Controller (REST API)
    ↓
DTO (Request/Response)
    ↓
Service Interface (Contract)
    ↓
Service Implementation (Business Logic)
    ↓
Repository (Data Access)
    ↓
Entity (Database Model)
```

---

## Deployment dengan Cloudflare Tunnel

### Install cloudflared:
```bash
curl -L --output cloudflared https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64
```

### Setup Tunnel:
```bash
# Login ke Cloudflare
cloudflared tunnel login

# Buat tunnel
cloudflared tunnel create simbada-pangan

# Route DNS
cloudflared tunnel route dns simbada-pangan api.simbadapangan.com

# Jalankan tunnel
cloudflared tunnel run simbada-pangan
```

### Akses Publik:
`https://api.simbadapangan.com/api/v1/...`

---

## Struktur Project

```
simbada-pangan/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/com/simbadapangan/
        │   ├── SimbadaPanganApplication.java
        │   ├── config/
        │   │   ├── SecurityConfig.java
        │   │   └── GlobalExceptionHandler.java
        │   ├── controller/
        │   │   ├── AuthController.java
        │   │   ├── PetaniController.java
        │   │   ├── KelompokTaniController.java
        │   │   ├── KomoditasController.java
        │   │   ├── StokPanganController.java
        │   │   └── DistribusiController.java
        │   ├── dto/
        │   │   ├── ApiResponse.java
        │   │   ├── LoginRequest.java
        │   │   ├── PetaniRequest.java
        │   │   ├── PetaniResponse.java
        │   │   └── ... (dto lainnya)
        │   ├── model/
        │   │   ├── entity/
        │   │   │   ├── BaseEntity.java
        │   │   │   ├── User.java
        │   │   │   ├── KelompokTani.java
        │   │   │   ├── Petani.java
        │   │   │   ├── Komoditas.java
        │   │   │   ├── StokPangan.java
        │   │   │   ├── Distribusi.java
        │   │   │   └── KomoditasKelompokTani.java
        │   │   └── enums/
        │   │       ├── Role.java
        │   │       ├── KategoriEnum.java
        │   │       ├── JenisDistribusi.java
        │   │       └── StatusDistribusi.java
        │   ├── repository/
        │   │   ├── UserRepository.java
        │   │   ├── PetaniRepository.java
        │   │   ├── KelompokTaniRepository.java
        │   │   ├── KomoditasRepository.java
        │   │   ├── StokPanganRepository.java
        │   │   └── DistribusiRepository.java
        │   └── service/
        │       ├── PetaniService.java
        │       ├── KelompokTaniService.java
        │       ├── KomoditasService.java
        │       ├── StokPanganService.java
        │       ├── DistribusiService.java
        │       └── impl/
        │           ├── PetaniServiceImpl.java
        │           ├── KelompokTaniServiceImpl.java
        │           ├── KomoditasServiceImpl.java
        │           ├── StokPanganServiceImpl.java
        │           └── DistribusiServiceImpl.java
        └── resources/
            └── application.properties
```

---

## Tim Pengembang

- Sindi Salwa Fauziah (15-2024-153)
- Faza Nailah (15-2024-163)
- Zalfa Ardellro (15-2024-118)
- Sajid Ahmad Mubarak (15-2024-104)

**Institut Teknologi Nasional - Bandung**
**2026**
