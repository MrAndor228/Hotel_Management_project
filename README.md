# Hotel Management REST API

## 1. Opis projektu
Aplikacja REST API do zarządzania hotelem, napisana w Spring Boot.
Umożliwia zarządzanie pokojami hotelowymi oraz gośćmi: dodawanie, przeglądanie,
wyszukiwanie, edycję i usuwanie danych przechowywanych w bazie danych.

## 2. Technologie
- Java 17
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
## 5. Endpointy

### Pokoje (`/api/rooms`)
| Metoda | Ścieżka | Opis |
|---|---|---|
| GET | `/api/rooms?type=SUITE&available=true` | lista pokoi z opcjonalnymi filtrami |
| GET | `/api/rooms/{id}` | pokój o podanym id |
| POST | `/api/rooms` | dodanie pokoju |
| PUT | `/api/rooms/{id}` | edycja pokoju |
| PATCH | `/api/rooms/{id}/availability?available=false` | zmiana dostępności |
| DELETE | `/api/rooms/{id}` | usunięcie pokoju |

Przykładowe żądanie:
```json
{
  "roomNumber": "101",
  "type": "DOUBLE",
  "capacity": 2,
  "pricePerNight": 250.00
}
```

Przykładowe żądanie:
```json
{
  "firstName": "Jan",
  "lastName": "Kowalski",
  "email": "jan@example.com",
  "phoneNumber": "+48 123 456 789",
  "documentNumber": "ABC123456"
}
```

## 8. Podział pracy
| Osoba | Zakres |
|---|---|
| Denis (Osoba A) | pokoje: encja `Room`, `RoomRepository`, `RoomService`, `RoomController`, testy jednostkowe i integracyjne pokoi |
| Vasyl (Osoba B) | obsługa błędów (`common`), goście: encja `Guest`, `GuestRepository`, `GuestService`, `GuestController`, testy jednostkowe i integracyjne gości |
