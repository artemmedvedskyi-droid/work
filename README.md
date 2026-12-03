# Практичне заняття 2.5 — Складні запити, пагінація і пошук власної моделі

Медведський Артем Дмитрович, група 231, №20.

Предметна область: каталог відеоігор (`VideoGame`). Це продовження ПЗ 2.3: залишено CRUD, DTO, репозиторій-адаптер, PostgreSQL, Liquibase, пагінацію, фільтр, VIEW і функцію. Додано повнотекстовий пошук за назвою та описом гри.

## Запуск

Потрібні JDK 21, Docker Desktop (з Linux-контейнерами) та доступ до Maven Central під час першого завантаження залежностей. В IntelliJ IDEA відкрити папку з `pom.xml`, обрати Project SDK 21. У Git Bash:

```bash
java -version
docker compose up -d --wait
bash mvnw spring-boot:run
```

У PowerShell замість `bash mvnw` використовувати `.\mvnw.cmd`. Якщо Maven уже встановлено, підійде `mvn spring-boot:run`. За замовчуванням сервер працює на порту 8080, PostgreSQL — на 5432. При зайнятому порту сервера: `bash mvnw spring-boot:run -Dspring-boot.run.arguments=--server.port=8081`.

Схему і стартові 25 записів створює Liquibase; Hibernate лише перевіряє схему (`ddl-auto: validate`). Міграції 001–003 з ПЗ 2.3 не змінено, додано 004. Якщо попередня БД використовується повторно, Liquibase застосує тільки відсутню міграцію. Не потрібно видаляти дані або змінювати checksum.

## Що реалізовано

| Ендпоінт | Призначення |
|---|---|
| `GET /api/games` | Перелік; необов'язковий `genre` |
| `GET /api/games/page?page=0&size=10&sort=price,desc` | Пагінація та сортування |
| `GET /api/games/page?genre=RPG&page=0&size=5` | Пагінація з фільтром |
| `GET /api/games/search?q=...` | Пошук за словами, порядок за релевантністю |
| `GET /api/games/{id}` | Деталі гри |
| `POST /api/games` | Створення |
| `PUT /api/games/{id}` | Оновлення |
| `DELETE /api/games/{id}` | Видалення |
| `GET /api/games/affordable` | SQL VIEW з попередньої роботи |
| `GET /api/games/count-by-genre?genre=RPG` | SQL-функція з попередньої роботи |

Приклади запитів і очікувані відповіді — у [requests.md](requests.md).

## Повнотекстовий пошук

`004-full-text-search.yaml` додає колонку `search_vector` типу `tsvector`, заповнює її з назви та опису, створює GIN-індекс і тригер `BEFORE INSERT OR UPDATE`. Колонка не мапиться в JPA. Назва має вагу A, опис — D. Конфігурація `simple` не робить стемінг: слово «космос» не дорівнює «мікрокосмос» і не дорівнює «космосу». `plainto_tsquery` нормалізує слова запиту і поєднує їх через AND. `@@` визначає збіг, `ts_rank` оцінює релевантність; за однакової оцінки використовується `id ASC`.

Запит нативний, бо JPQL не підтримує PostgreSQL-оператор `@@`. Значення `q` передається параметром, а не конкатенується з SQL. Порожній параметр `q` повертає 400; відсутність збігів — порожній список з кодом 200.

Ланцюг: `VideoGameController.search` → `VideoGameServiceImpl.search` → `VideoGameRepository.searchFullText` → `JpaVideoGameRepositoryAdapter.searchFullText` → `VideoGameJpaRepository.searchFullText`. Сервіс перетворює результати на `VideoGameCardDto`. Старий профіль `inmemory` збережено для сумісності: він має спрощений пошук за словами, а не PostgreSQL FTS.

Фільтр жанру працює через похідні методи `findByGenreIgnoreCase` і `findByGenreIgnoreCaseOrderByIdAsc`. Для сторінок контролер приймає `Pageable`, сервіс віддає `PageDto` з полями `content`, `page`, `size`, `totalElements`, `totalPages`. `Page` містить загальну кількість елементів, а `Slice` лише інформацію про наступну порцію. Для стабільного порядку при однакових значеннях сортування додано ID.

## Тестування

Docker Desktop має бути запущений; окремо піднімати `docker compose` для тестів не потрібно. Testcontainers створює власний PostgreSQL 16 Alpine.

```bash
bash mvnw clean test
bash mvnw -Dtest=VideoGameRepositoryDataJpaTest test
```

Для Rancher Desktop, якщо Ryuk не може підключитися до Docker socket: `bash mvnw -Prancher test`. Профіль вимикає Ryuk лише при явному виборі; після аварійного завершення контейнери можуть потребувати ручного очищення.

`VideoGameRepositoryDataJpaTest` використовує `@DataJpaTest`, `@AutoConfigureTestDatabase(replace = NONE)`, `@Testcontainers`, `@Container`, `@ServiceConnection` і `TestEntityManager`. Перед кожним тестом видаляються всі записи, тест створює свої дані й після завершення транзакція відкочується. Тести не залежать від стартових ID чи порядку запуску.

Покриті сценарії: дві сторінки і остання неповна, метадані, спадне сортування та фільтр, ціле слово замість підрядка, AND для кількох слів, ранжування назви вище опису, однаковий ранг, оновлення вектора тригером, відсутність збігів, кількість SQL-запитів для плоскої моделі. Додано HTTP-тести пошуку, порожнього та відсутнього параметра. Збережено попередні CRUD-тести.

Фактичний прогін у середовищі підготовки не виконано: Docker відсутній, Maven Central недоступний. Зелений статус необхідно підтвердити командою `bash mvnw clean test` на своєму ПК; очікувані результати у документації не є логами реального запуску.

## Самостійна робота: N+1

У поточній моделі `VideoGame` поле `studio` має тип `String`, а не `@ManyToOne`. У сутності немає JPA-зв'язків, тому читання студії, жанру чи інших полів не породжує додаткових SELECT. Не додавав штучний зв'язок лише заради демонстрації. Тест `flatModelLoadsListAndStudioWithoutExtraQueries` перевіряє через Hibernate Statistics, що звичайний непагінований перелік і читання студії використовують один SQL-запит. Для `Page` може додатково виконуватися COUNT — це не N+1.

Для перегляду SQL запустити:

```bash
bash mvnw spring-boot:run -Dspring-boot.run.profiles=sql
```

Потім зробити `GET /api/games` і переглянути консоль. Профіль `sql` вмикає `show-sql` та статистику Hibernate. Якщо в майбутньому студія стане окремою сутністю з лінивим зв'язком, N+1 можна прибрати за допомогою `@EntityGraph(attributePaths = "studio")` або `JOIN FETCH`; зараз така анотація для String була б некоректною. Реальні SQL-логи не прикладено, оскільки запуск контейнера тут недоступний.

## Методичка

https://github.com/LyukSergey/l1b/tree/main/amazonua-pz25
