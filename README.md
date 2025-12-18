# Library Platform - Backend

Kitap ve Film Kütüphanesi Sosyal Platform Backend Projesi

## Proje Yapısı

Bu proje Spring Boot 3.2.0 kullanılarak geliştirilmiştir.

## Teknolojiler

- **Spring Boot 3.2.0**
- **Spring Data JPA**
- **Spring Security**
- **PostgreSQL**
- **Lombok**
- **JWT** (JSON Web Token)

## Veritabanı Modelleri

### 1. User (Kullanıcı)
- Kullanıcı bilgileri (username, email, password, bio, avatar)
- Şifre sıfırlama token'ları
- Tüm ilişkilerin merkezi

### 2. Book (Kitap)
- Harici API'lerden (Google Books, Open Library) gelen kitap verileri
- Yazar, tür, sayfa sayısı, kapak görseli gibi meta veriler

### 3. Movie (Film)
- TMDb API'den gelen film verileri
- Yönetmen, oyuncular, tür, poster görseli gibi meta veriler

### 4. Rating (Puanlama)
- Kullanıcıların kitaplara/filmlere verdiği 1-10 arası puanlar
- Her kullanıcı bir içeriğe sadece bir puan verebilir

### 5. Review (Yorum)
- Kullanıcıların kitaplar/filmler hakkında yazdığı yorumlar
- Beğeni sistemi ile desteklenir

### 6. LibraryEntry (Kütüphane Girişi)
- Kullanıcıların "Okudum", "Okunacak", "İzledim", "İzlenecek" listelerine eklediği içerikler
- Status enum ile yönetilir

### 7. CustomList (Özel Liste)
- Kullanıcıların oluşturduğu özel koleksiyonlar
- İsim ve açıklama içerir

### 8. CustomListItem (Özel Liste Öğesi)
- Özel listelere eklenen kitaplar/filmler

### 9. Follow (Takip)
- Kullanıcılar arası takip ilişkileri
- Feed (sosyal akış) için kullanılır

### 10. Like (Beğeni)
- Yorumlara ve puanlamalara verilen beğeniler

### 11. Activity (Aktivite)
- Feed için kullanılan aktivite kayıtları
- Rating ve Review aktivitelerini takip eder

## Kurulum

1. PostgreSQL veritabanını oluşturun:
```sql
CREATE DATABASE library_platform;
```

2. `application.properties` dosyasındaki veritabanı bilgilerini güncelleyin:
```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/library_platform
spring.datasource.username=your_username
spring.datasource.password=your_password
```

3. TMDb API anahtarınızı ekleyin:
```properties
tmdb.api.key=your-tmdb-api-key
```

4. JWT secret key'i güvenli bir değerle değiştirin:
```properties
jwt.secret=your-secret-key-change-this-in-production
```

5. Projeyi çalıştırın:
```bash
mvn spring-boot:run
```

## Proje Yapısı

```
src/
├── main/
│   ├── java/
│   │   └── com/yazlab2/libraryplatform/
│   │       ├── LibraryPlatformApplication.java
│   │       └── model/
│   │           ├── User.java
│   │           ├── Book.java
│   │           ├── Movie.java
│   │           ├── Rating.java
│   │           ├── Review.java
│   │           ├── LibraryEntry.java
│   │           ├── CustomList.java
│   │           ├── CustomListItem.java
│   │           ├── Follow.java
│   │           ├── Like.java
│   │           └── Activity.java
│   └── resources/
│       └── application.properties
└── pom.xml
```

## Sonraki Adımlar

- Repository katmanı (JPA Repository'ler)
- Service katmanı (İş mantığı)
- Controller katmanı (REST API endpoints)
- Security yapılandırması (JWT authentication)
- Harici API entegrasyonları (TMDb, Google Books, Open Library)
- Exception handling
- DTO (Data Transfer Object) sınıfları

