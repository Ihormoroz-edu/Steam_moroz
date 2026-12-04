# steam-pz25

Практичне заняття 2.5: пагінація й сортування, повнотекстовий пошук PostgreSQL (FTS), фільтрація та тести репозиторію на `@DataJpaTest` + Testcontainers.

## Запуск бази та застосунку

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Запуск тестів (потрібен Docker і Java 21)

```bash
./mvnw test
```

## Що додано в 2.5

- Міграція Liquibase `004-add-fulltext-search.yaml`: стовпець `search_vector` (`tsvector`), заповнення з вагами (`title` — A, `developer`/`genre` — B, `description` — C), GIN-індекс і тригер `BEFORE INSERT OR UPDATE`.
- Ендпоінт `GET /api/games/search?q=...` — нативний SQL-запит із `plainto_tsquery('simple', :q)`, оператором `@@` та сортуванням за `ts_rank`.
- Пагінація, сортування та фільтр за жанром на `GET /api/games/page?page=&size=&sort=&genre=` (`PageDto<GameCardDto>`).
- Автономні тести репозиторію у `GameRepositoryDataJpaTest` (`@DataJpaTest`, `@AutoConfigureTestDatabase(replace = NONE)`, Testcontainers `postgres:16-alpine`): пошук за словом (не підрядком), звуження кількома словами, порядок за релевантністю `ts_rank`, пагінація 25 записів і фільтр за жанром.
