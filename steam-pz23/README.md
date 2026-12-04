# steam-pz23

Практичне заняття 2.3: перенесення сутності `Game` у PostgreSQL (JPA + Liquibase), пагінація, сортування, фільтрація, SQL VIEW та збережена функція.

## Запуск бази та застосунку

```bash
docker compose up -d
./mvnw spring-boot:run
```

## Запуск тестів (потрібен запущений Docker і Java 21)

```bash
./mvnw test
```

## Що реалізовано

- Сутність `Game` як `@Entity` (`games`), реалізація через `GameJpaRepository` та адаптер `JpaGameRepositoryAdapter` (`@Primary`), старий `InMemoryGameRepository` залишено під `@Profile("inmemory")`.
- Міграції Liquibase (`db/changelog/db.changelog-master.yaml`), `ddl-auto: validate`:
  - `001-create-games.yaml` — таблиця `games`
  - `002-seed-games.yaml` — 20 стартових ігор
  - `003-view-and-function.yaml` — VIEW `games_budget` (ігри до $20) і функція `count_games_by_genre`
- Ендпоінти:
  - `GET /api/games/page?page=0&size=5&sort=price,asc` (+ опційний `genre`) — повертає `PageDto<GameCardDto>`
  - `GET /api/games/budget` — читає з SQL VIEW `games_budget`
  - `GET /api/games/count?genre=RPG` — викликає збережену функцію `count_games_by_genre`
  - базові CRUD-ендпоінти `/api/games`
- Інтеграційні тести з реальним PostgreSQL через Testcontainers (`GamePostgresIntegrationTest`).
