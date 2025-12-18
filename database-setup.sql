-- PostgreSQL Veritabanı Kurulum Scripti
-- Bu script'i PostgreSQL'de çalıştırarak veritabanını oluşturabilirsiniz

-- Veritabanını oluştur
CREATE DATABASE library_platform;

-- Veritabanına bağlan (psql komut satırında)
-- \c library_platform

-- Not: Spring Boot JPA otomatik olarak tabloları oluşturacaktır (ddl-auto=update)
-- Ancak manuel olarak oluşturmak isterseniz, model sınıflarına göre tablolar oluşturulabilir

