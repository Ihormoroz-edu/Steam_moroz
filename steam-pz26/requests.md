# Приклади запитів (ПЗ 2.6 — MongoDB відгуки + PostgreSQL ігри)

Перед запуском підніміть PostgreSQL і MongoDB у Docker та запустіть застосунок:

```bash
docker compose up -d
./mvnw spring-boot:run
```

## 1. Додати відгук до гри (`POST /api/games/{id}/reviews` → `201 Created`)
```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"nickname":"GeraltFan","recommended":true,"hoursPlayed":120,"text":"Чудовий сюжет і атмосфера."}'
```

## 2. Додати другий відгук до тієї ж гри (`201 Created`)
```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"nickname":"RoachRider","recommended":false,"hoursPlayed":15,"text":"Занадто довга кампанія."}'
```

## 3. Перелік відгуків гри — найновіші спершу (`GET /api/games/{id}/reviews`)
```bash
curl -i http://localhost:8080/api/games/1/reviews
```

## 4. Фільтр відгуків за полем `recommended` (похідний метод)
```bash
curl -i "http://localhost:8080/api/games/1/reviews?recommended=true"
```

## 5. Відгук до неіснуючої гри (`404 Not Found`, у MongoDB нічого не зберігається)
```bash
curl -i -X POST http://localhost:8080/api/games/999/reviews \
  -H "Content-Type: application/json" \
  -d '{"nickname":"Ghost","recommended":true,"hoursPlayed":5,"text":"Неіснуюча гра."}'
```

## 6. Помилка валідації — порожній текст (`400 Bad Request`)
```bash
curl -i -X POST http://localhost:8080/api/games/1/reviews \
  -H "Content-Type: application/json" \
  -d '{"nickname":"GeraltFan","recommended":true,"hoursPlayed":10,"text":""}'
```

## 7. Додати вкладену відповідь до відгуку (підставте реальний `<reviewId>`)
```bash
curl -i -X POST http://localhost:8080/api/reviews/<reviewId>/replies \
  -H "Content-Type: application/json" \
  -d '{"nickname":"CiriFan","text":"Згоден, гра топ!"}'
```

## 8. Пошук відгуків за вкладеним полем `replies.nickname`
```bash
curl -i "http://localhost:8080/api/reviews/by-reply-author?nickname=CiriFan"
```

## 9. Видалити відгук (`DELETE /api/reviews/{reviewId}` → `204 No Content`)
```bash
curl -i -X DELETE http://localhost:8080/api/reviews/<reviewId>
```
