# Приклади запитів (ПЗ 2.3 — PostgreSQL, пагінація, сортування, VIEW та функція)

Перед запуском підніміть PostgreSQL у Docker і запустіть застосунок:

```bash
docker compose up -d
./mvnw spring-boot:run
```

## 1. Пагінація та сортування — сторінка 0 (`GET /api/games/page`)
```bash
curl -i "http://localhost:8080/api/games/page?page=0&size=5&sort=price,asc"
```

## 2. Пагінація та сортування — сторінка 1 (`GET /api/games/page`)
```bash
curl -i "http://localhost:8080/api/games/page?page=1&size=5&sort=price,asc"
```

## 3. Пагінація з фільтром за жанром і сортуванням за роком
```bash
curl -i "http://localhost:8080/api/games/page?genre=RPG&page=0&size=3&sort=releaseYear,desc"
```

## 4. SQL VIEW — бюджетні ігри до $20 (`GET /api/games/budget`)
```bash
curl -i http://localhost:8080/api/games/budget
```

## 5. Збережена функція — кількість ігор за жанром (`GET /api/games/count`)
```bash
curl -i "http://localhost:8080/api/games/count?genre=RPG"
```

## 6. Повний список (сумісність із Модулем 1)
```bash
curl -i http://localhost:8080/api/games
```

## 7. Одна гра за id (`200` / `404`)
```bash
curl -i http://localhost:8080/api/games/1
curl -i http://localhost:8080/api/games/999
```

## 8. Створити гру (`201 Created`)
```bash
curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"Subnautica","developer":"Unknown Worlds","price":29.99,"releaseYear":2018,"genre":"Survival","coverUrl":"/covers/subnautica.jpg","description":"Підводне виживання на чужій планеті."}'
```

## 9. Оновити гру (`200 OK`)
```bash
curl -i -X PUT http://localhost:8080/api/games/1 \
  -H "Content-Type: application/json" \
  -d '{"title":"The Witcher 3: Complete Edition","developer":"CD Projekt Red","price":49.99,"releaseYear":2015,"genre":"RPG","coverUrl":"/covers/witcher3.jpg","description":"Повне видання з доповненнями."}'
```

## 10. Видалити гру (`204 No Content`)
```bash
curl -i -X DELETE http://localhost:8080/api/games/2
```
