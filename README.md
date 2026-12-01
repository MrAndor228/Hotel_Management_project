# Hotel Management REST API

## 1. Opis projektu
Aplikacja REST API do zarządzania hotelem, napisana w Spring Boot.
Umożliwia zarządzanie pokojami hotelowymi oraz gośćmi: dodawanie, przeglądanie,
wyszukiwanie, edycję i usuwanie danych przechowywanych w bazie danych.

## 2. Technologie
- Java 21
- Spring Boot (Spring Web, Spring Data JPA, Validation)
- Baza danych H2 (in-memory)
- JUnit 5, Mockito, MockMvc
- Maven

## 3. Uruchomienie
```bash
./mvnw spring-boot:run
```
Aplikacja działa pod adresem `http://localhost:8080`.
Konsola bazy danych: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:mem:hoteldb`).

## 4. Testy
```bash
./mvnw test
```