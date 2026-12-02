# Магазин відеоігор — ПЗ 1.3

**Курсант:** Медведський Артем Дмитрович, 231 навчальна група, №20.

Практичне заняття 1.3 — CRUD власної сутності. Предметна область — каталог відеоігор (`VideoGame`), продовження ГЗ 1.1–1.2. Дані зберігаються в оперативній пам'яті, без PostgreSQL.

## Запуск

Java 21, Spring Boot 3.4.13, Maven. В IntelliJ IDEA відкрити папку проєкту через `pom.xml`, вибрати JDK 21 і запустити клас `GamesApplication`.

Або в терміналі з установленим Maven:

```bash
mvn spring-boot:run
```

Після запуску: http://localhost:8080/api/games. Якщо порт зайнятий, можна передати `--server.port=8081` у параметрах запуску застосунку.

## Структура

Усі Java-класи знаходяться в `src/main/java/com/ua/medvedskyi/games/`.

| Пакет | Призначення |
| --- | --- |
| `domain` | Модель VideoGame з полями, конструкторами, гетерами та сетерами |
| `repository` | Інтерфейс VideoGameRepository та реалізація на ConcurrentHashMap і AtomicLong |
| `config` | GameSeeder додає п'ять ігор через ApplicationRunner |
| `service` | Інтерфейс та реалізація CRUD; перевірка існування гри |
| `service/mapper` | Перетворення моделі на DTO та запиту на модель |
| `web/dto` | Три record: картка, деталі, вхідний запит без id |
| `web` | REST-контролер з п'ятьма операціями CRUD |
| `exception` | GameNotFoundException, HTTP 404 |

Модель містить `id`, `title`, `studio`, `platform`, `genre`, `releaseYear`, `ageRating`, `price`, `coverUrl`, `description`. Поле `genre` та фільтрацію збережено з ГЗ 1.2, щоб контракт API залишався сумісним із наступною ПЗ 2.3.

## REST API

| Метод | Шлях | Результат |
| --- | --- | --- |
| GET | `/api/games` | Список карток, 200 |
| GET | `/api/games/{id}` | Деталі гри, 200 або 404 |
| POST | `/api/games` | Створення, 201 |
| PUT | `/api/games/{id}` | Оновлення, 200 або 404 |
| DELETE | `/api/games/{id}` | Видалення, 204 або 404 |
| GET | `/api/games?genre=RPG` | Фільтр за жанром, 200 |

POST і PUT приймають `VideoGameRequest`. Ідентифікатор під час створення призначає репозиторій. `@Valid` перевіряє запит: порожня назва, відсутні обов'язкові поля, неправильний рік чи ціна повертають 400. Приклади команд та JSON наведено в [requests.md](requests.md).

## Перевірка

```bash
mvn clean test
```

В IntelliJ IDEA: Maven → Lifecycle → test. У `src/test` є тести репозиторію, мапера та HTTP-контролера (MockMvc). Контекст HTTP-тестів оновлюється після кожного тесту, щоб зміни в пам'яті не впливали на інші перевірки.

Після перезапуску програми всі зміни в каталозі зникають, а п'ять стартових ігор створюються заново. Docker, база даних і Node.js для цієї роботи не потрібні.

Умова: https://github.com/LyukSergey/l1b/tree/main/amazonua-pz13
