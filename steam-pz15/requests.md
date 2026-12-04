# Приклади запитів (ПЗ 1.5 — CRUD сутності `Game` + глобальна обробка помилок)

Перед виконанням запустіть застосунок (під Java 21):

```bash
./mvnw spring-boot:run
```

> Помилки `404` та `400` повертаються у єдиному JSON-форматі `ErrorResponse` (`status`, `error`, `message`, `details`).

## 1. Перелік ігор (`GET /api/games` → `200 OK`)
```bash
curl -i http://localhost:8080/api/games
```

## 2. Фільтр за жанром (`GET /api/games?genre=...` → `200 OK`)
```bash
curl -i "http://localhost:8080/api/games?genre=RPG"
```

## 3. Одна гра за id (`GET /api/games/{id}` → `200 OK`)
```bash
curl -i http://localhost:8080/api/games/1
```

## 4. Неіснуюча гра (`GET /api/games/{id}` → `404 Not Found`)
```bash
curl -i http://localhost:8080/api/games/999
```

## 5. Створити гру (`POST /api/games` → `201 Created`)
```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"Hollow Knight","developer":"Team Cherry","price":14.99,"releaseYear":2017,"genre":"Metroidvania","coverUrl":"/covers/hollow-knight.jpg","description":"Атмосферна пригодницька гра у підземному королівстві комах."}'
```

## 6. Помилка валідації при створенні (`POST /api/games` → `400 Bad Request`)

Порожня назва (`@NotBlank`) і від'ємна ціна (`@Positive`):

```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"","developer":"Team Cherry","price":-5.00,"releaseYear":2017,"genre":"Metroidvania","coverUrl":"/covers/hollow-knight.jpg","description":"Невалідні дані"}'
```

## 7. Оновити гру (`PUT /api/games/{id}` → `200 OK`)
```bash
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Witcher 3: Complete Edition","developer":"CD Projekt Red","price":49.99,"releaseYear":2015,"genre":"RPG","coverUrl":"/covers/witcher3-complete.jpg","description":"Повне видання з доповненнями Hearts of Stone та Blood and Wine."}'
```

## 8. Оновити неіснуючу гру (`PUT /api/games/{id}` → `404 Not Found`)
```bash
curl -i -X PUT http://localhost:8080/api/games/999 \
  -H "Content-Type: application/json" \
  -d '{"title":"Unknown","developer":"Studio","price":19.99,"releaseYear":2024,"genre":"RPG","coverUrl":"/covers/x.jpg","description":"Опис"}'
```

## 9. Видалити гру (`DELETE /api/games/{id}` → `204 No Content`)
```bash
curl -i -X DELETE http://localhost:8080/api/games/2
```

## 10. Видалити неіснуючу гру (`DELETE /api/games/{id}` → `404 Not Found`)
```bash
curl -i -X DELETE http://localhost:8080/api/games/999
```
