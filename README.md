# Практичне заняття 2.3 — CRUD у PostgreSQL, пагінація та сортування

**Виконавець:** Медведський Артем Дмитрович, група 231, №20.

Предметна область — магазин відеоігор (`VideoGame`). Проєкт продовжує ГЗ 1.2: збережено поля сутності, DTO, мапер, URL `/api/games` та CRUD-операції.

## Запуск

Потрібні JDK 21, Maven 3.9+, Docker Desktop (з Compose), IntelliJ IDEA або термінал.

У папці `amazonua-pz23`:

```bash
docker compose up -d --wait
mvn spring-boot:run
```

API: `http://localhost:8080/api/games`. База `games`, користувач `games`, порт 5432. Пароль `games` — тільки для локальної навчальної БД. Змінні `DB_URL`, `DB_USER`, `DB_PASSWORD`, `SERVER_PORT` перевизначають параметри застосунку. Якщо порт 5432 зайнятий, змініть `POSTGRES_PORT` і `DB_URL` відповідно.

У IntelliJ IDEA можна відкрити `pom.xml` як Maven-проєкт, вибрати JDK 21, запустити Docker Compose, а потім `GamesApplication`.

Зупинка БД: `docker compose down` (дані зберігаються). Для повторної демонстрації на чистій базі: `docker compose down -v` (видаляє всі локальні дані цієї БД), потім `docker compose up -d --wait`.

## Реалізація

- `VideoGame` — JPA-сутність з `@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`.
- `VideoGameRepository` — контракт сховища. `JpaVideoGameRepositoryAdapter` (`@Primary`, `@Profile("!inmemory")`) делегує CRUD у `VideoGameJpaRepository extends JpaRepository<VideoGame, Long>`.
- `InMemoryVideoGameRepository` та старий сидер залишені під профілем `inmemory`. Сервіс і контролер не залежать від конкретної реалізації сховища. До них додано лише нові можливості та перевірку поля сортування; старі CRUD-методи збережені.
- Liquibase створює таблицю `video_games`, додає 25 ігор (перші п'ять із ГЗ 1.2), створює VIEW і SQL-функцію. Hibernate перевіряє схему (`ddl-auto: validate`). ID генерує сама БД.
- `Pageable` формується Spring MVC з параметрів `page`, `size`, `sort`. Репозиторій повертає `Page<VideoGame>`, сервіс перетворює його на `PageDto<VideoGameCardDto>`. Для стабільного сортування при однакових значеннях додається `id`.
- Фільтр жанру реалізовано похідними запитами Spring Data (`findByGenreIgnoreCase`).
- VIEW `affordable_games` — ігри з ціною до 700 грн включно; функція `count_games_by_genre(text)` підраховує ігри за жанром без урахування регістру. Обидва викликаються нативними `@Query`.

## API

| Метод | URL | Призначення |
|---|---|---|
| GET | `/api/games` | Перелік (опційний `genre`) |
| GET | `/api/games/{id}` | Деталі гри |
| POST | `/api/games` | Створення (201) |
| PUT | `/api/games/{id}` | Оновлення (200) |
| DELETE | `/api/games/{id}` | Видалення (204) |
| GET | `/api/games/page?page=0&size=10&sort=price,asc` | Сторінка карток |
| GET | `/api/games/page?genre=RPG&page=0&size=5` | Сторінка з фільтром |
| GET | `/api/games/affordable` | SQL VIEW |
| GET | `/api/games/count-by-genre?genre=RPG` | SQL-функція |

Повні запити — [requests.md](requests.md).

## Тести

За запущеного Docker Desktop:

```bash
mvn clean test
```

Testcontainers сам піднімає окремий PostgreSQL 16, підключення задає `@DynamicPropertySource`. Compose для тестів не потрібен. Перед кожним інтеграційним тестом таблиця очищається через `deleteAllInBatch`, а тест готує власні дані. Перевіряються CRUD, 404, 400, дві сторінки на 25 записах, сортування в обох напрямах, фільтр, VIEW та функція. Старі unit-тести залишені.

Альтернативний запуск без PostgreSQL (старе сховище, лише 5 стартових ігор):

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=inmemory
```

## Джерело завдання

[Методичка ПЗ 2.3](https://github.com/LyukSergey/l1b/blob/main/amazonua-pz23/README.md).
