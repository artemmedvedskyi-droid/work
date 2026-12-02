# Магазин відеоігор — ГЗ 1.4

**Курсант:** Медведський Артем Дмитрович, 231 навчальна група, №20.

Групове заняття 1.4 — тестування, валідація та глобальна обробка помилок. Основа — CRUD з ПЗ 1.3. Предметна область — каталог відеоігор (`VideoGame`), продовження ГЗ 1.1–1.2. Дані зберігаються в оперативній пам'яті, без PostgreSQL.

## Запуск

Java 21, Spring Boot 3.4.13, Maven. В IntelliJ IDEA відкрити папку проєкту через `pom.xml`, вибрати JDK 21 і запустити клас `GamesApplication`.

Або в Git Bash / Linux / macOS (Java 21):

```bash
./mvnw spring-boot:run
```

Після запуску: http://localhost:8080/api/games. Якщо порт зайнятий, можна передати `--server.port=8081` у параметрах запуску застосунку.

## Структура

Усі Java-класи знаходяться в `src/main/java/com/ua/medvedskyi/games/`.

| Пакет | Призначення |
| --- | --- |
| `domain` | Модель VideoGame з полями, конструкторами, гетерами та сетерами |
| `repository` | Інтерфейс VideoGameRepository та реалізація на ConcurrentHashMap і AtomicLong |
| `config` | GameSeeder додає п'ять ігор; WebConfig налаштовує CORS |
| `service` | Інтерфейс та реалізація CRUD; перевірка існування гри |
| `service/mapper` | Перетворення моделі на DTO та запиту на модель |
| `web/dto` | Record: картка, деталі, вхідний запит без id та ErrorResponse |
| `web` | REST-контролер з п'ятьма операціями CRUD |
| `exception` | GameNotFoundException; GlobalExceptionHandler знаходиться у web |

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

## Глобальна обробка помилок

`GlobalExceptionHandler` позначено `@RestControllerAdvice`. Виняток `GameNotFoundException` більше не має `@ResponseStatus`: статус та JSON формує обробник. Для `MethodArgumentNotValidException` до `details` записуються назви некоректних полів і повідомлення. Також обробляються некоректний JSON і неправильний тип ID.

Приклад відповіді 404:

```json
{"status":404,"error":"Not Found","message":"Гру з id=99 не знайдено","details":[]}
```

## Перевірка тестами

Java 21. У Git Bash або Linux/macOS:

```bash
./mvnw test
```

У Windows PowerShell:

```powershell
.\mvnw.cmd test
```

У проєкт додано прості скрипти запуску Maven 3.9.11 (при першому запуску завантажують його з Maven Central; це не стандартні згенеровані скрипти Apache Maven Wrapper). Якщо Maven уже встановлений, можна виконати `mvn clean test`. В IntelliJ IDEA — Maven → Lifecycle → test.

### Короткий звіт про покриття сценаріїв

| Рівень | Сценарії |
| --- | --- |
| VideoGameServiceImplTest (Mockito) | Список, фільтр, пошук за ID, відсутній ID, створення з призначеним ID, оновлення з незмінним ID, помилка оновлення, видалення та помилка видалення. Репозиторій і маппер — mock. |
| VideoGameControllerTest (@WebMvcTest, MockMvc, @MockBean) | GET список/фільтр/деталі, POST 201, PUT 200/404, DELETE 204/404, GET 404 із тілом, POST/PUT 400 із деталями, некоректний JSON та ID. |
| VideoGameApiIntegrationTest (@SpringBootTest) | Реальний in-memory репозиторій, порожній список, власні тестові записи, повний CRUD, фільтрація та помилки. Перед кожним тестом викликається deleteAll(); тести не залежать від сідера. |
| Репозиторій та маппер | Збереження, CRUD, фільтрація та перетворення DTO. |

Не покрито навантажувальні та конкурентні сценарії, авторизацію і роботу з БД: вони не входять до теми ГЗ 1.4. Не перевірено кожну комбінацію обмежень валідації; є репрезентативні перевірки порожньої назви та недопустимої ціни. Відсоток покриття рядків не вимірювався.

Результат прогону: у середовищі підготовки Maven Central недоступний, тому повний прогін не підтверджено. Перед здачею необхідно виконати `./mvnw test` на Java 21.

Після перезапуску програми всі зміни в каталозі зникають, а п'ять стартових ігор створюються заново. Docker, база даних і Node.js для цієї роботи не потрібні.

Еталонний проєкт викладача (окремого README із завданням у папці немає): https://github.com/LyukSergey/l1b/tree/main/amazonua-gz14

## Додатково

`WebConfig` дозволяє запити з локального фронтенду `http://localhost:5173`. Обкладинки п’яти стартових ігор — локальні SVG у `src/main/resources/static/images`. Сам фронтенд не додавався.
