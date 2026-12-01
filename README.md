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

### Goście (`/api/guests`)
| Metoda | Ścieżka | Opis |
|---|---|---|
| GET | `/api/guests?lastName=kow` | lista gości z wyszukiwaniem po nazwisku |
| GET | `/api/guests/{id}` | gość o podanym id |
| POST | `/api/guests` | dodanie gościa |
| PUT | `/api/guests/{id}` | edycja gościa |
| DELETE | `/api/guests/{id}` | usunięcie gościa |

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

## 6. Obsługa błędów
Wszystkie błędy zwracane są w jednolitym formacie `ApiError`:
```json
{
  "timestamp": "2026-12-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Room with id 99 not found",
  "path": "/api/rooms/99",
  "validationErrors": {}
}
```
| Kod | Kiedy |
|---|---|
| 400 | błędy walidacji lub naruszenie reguły biznesowej (np. za duża pojemność pokoju) |
| 404 | zasób nie istnieje |
| 409 | duplikat (numer pokoju, e-mail lub numer dokumentu) |

## 7. Zasady SOLID
- **S (Single Responsibility):** każda klasa ma jedno zadanie: `RoomController` obsługuje HTTP,
  `RoomServiceImpl` logikę biznesową, `RoomRepository` dostęp do bazy, `RoomMapper` konwersję encja ↔ DTO.
- **O (Open/Closed):** obsługę nowego błędu dodaje się nową metodą w `GlobalExceptionHandler`
  bez zmiany istniejących. Maksymalna pojemność jest zapisana w enumie `RoomType`, więc nowy typ
  pokoju nie wymaga zmian w serwisie.
- **L (Liskov Substitution):** `RoomServiceImpl` i `GuestServiceImpl` mogą być użyte wszędzie tam,
  gdzie oczekiwany jest interfejs `RoomService` / `GuestService`.
- **I (Interface Segregation):** osobne, małe interfejsy `RoomService` i `GuestService`
  zamiast jednego dużego `HotelService`.
- **D (Dependency Inversion):** kontrolery zależą od interfejsów serwisów, a zależności
  wstrzykiwane są przez konstruktor.

## 8. Podział pracy
| Osoba | Zakres |
|---|---|
| Denis (Osoba A) | pokoje: encja `Room`, `RoomRepository`, `RoomService`, `RoomController`, testy jednostkowe i integracyjne pokoi |
| Vasyl (Osoba B) | obsługa błędów (`common`), goście: encja `Guest`, `GuestRepository`, `GuestService`, `GuestController`, testy jednostkowe i integracyjne gości |
