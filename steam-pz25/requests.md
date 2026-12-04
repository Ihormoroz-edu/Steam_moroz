# Приклади запитів (ПЗ 2.5 — пагінація, повнотекстовий пошук, фільтр)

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

## 3. Повнотекстовий пошук за одним словом (`GET /api/games/search?q=...`)
```bash
curl -i "http://localhost:8080/api/games/search?q=witcher"
```

## 4. Повнотекстовий пошук за кількома словами (звужує результат)
```bash
curl -i "http://localhost:8080/api/games/search?q=witcher%20відкритим"
```

## 5. Фільтр за жанром + пагінація та сортування
```bash
curl -i "http://localhost:8080/api/games/page?genre=RPG&page=0&size=3&sort=releaseYear,desc"
```

## 6. SQL VIEW — бюджетні ігри до $20 (`GET /api/games/budget`)
```bash
curl -i http://localhost:8080/api/games/budget
```

## 7. Збережена функція — кількість ігор за жанром (`GET /api/games/count`)
```bash
curl -i "http://localhost:8080/api/games/count?genre=RPG"
```

## 8. Базовий CRUD (`/api/games`)
```bash
curl -i http://localhost:8080/api/games/1
curl -i http://localhost:8080/api/games/999

curl -i -X POST http://localhost:8080/api/games \
  -H "Content-Type: application/json" \
  -d '{"title":"Subnautica","developer":"Unknown Worlds","price":29.99,"releaseYear":2018,"genre":"Survival","coverUrl":"/covers/subnautica.jpg","description":"Підводне виживання на чужій планеті."}'
```
