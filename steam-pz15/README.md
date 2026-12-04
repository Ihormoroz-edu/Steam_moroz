# steam-pz15

Практичне заняття 1.5: тести для сутності `Game` та глобальна обробка помилок (`GlobalExceptionHandler` + `ErrorResponse`).

## Запуск тестів

Запускати під Java 21 (на JDK 25 Mockito не працює):

```bash
./mvnw test
```

## Звіт про покриття тестами

### Що покрито

**Сервіс (`GameServiceImplTest`, Mockito — репозиторій і маппер замокані):**
- `findAll` — без фільтра, з порожнім рядком і з фільтром `genre`
- `findById` — існуюча гра (повертає `GameDetailDto`) і неіснуюча (кидає `GameNotFoundException`)
- `create` — збереження нової гри й повернення з призначеним `id`
- `update` — оновлення існуючої та виняток для неіснуючої (без виклику `save`)
- `delete` — видалення існуючої та виняток для неіснуючої

**Контролер і помилки (`GameControllerTest`, `@WebMvcTest` + `MockMvc`):**
- `GET /api/games` і `GET /api/games?genre=RPG` — `200`
- `GET /api/games/1` — `200`, `GET /api/games/999` — `404` з тілом `ErrorResponse`
- `POST /api/games` — `201` для валідного запиту, `400` з масивом `details` при помилках валідації та `400` для битого JSON
- `PUT /api/games/1` — `200`, `PUT /api/games/999` — `404`, невалідне тіло — `400` з `details`
- `DELETE /api/games/2` — `204`, `DELETE /api/games/999` — `404` з `ErrorResponse`

### Що не покрито і чому

- `GameMapper` — звичайне перенесення полів між об'єктами без логіки, окремі тести зараз зайві.
- `InMemoryGameRepository` і `GameSeeder` — тимчасове зберігання в пам'яті для 1-го модуля, далі буде переведено на БД.
- Окремі тести на реальному запущеному сервері — для ПЗ 1.5 достатньо швидких тестів сервісу та `MockMvc`, а реальні запити перевірялись через `curl` (див. `requests.md`).
