# Перевірка API

Запуск: `docker compose up -d --wait`, потім `bash mvnw spring-boot:run`.
Команди наведено для Windows PowerShell (`curl.exe`), також працюють у cmd; у Linux/macOS замініть `curl.exe` на `curl`.

## Пагінація (на чистій базі, до змін CRUD)

Перша сторінка — 10 ігор від найдешевшої:

```bash
curl.exe "http://localhost:8080/api/games/page?page=0&size=10&sort=price,asc"
```

Очікувані метадані: `page=0`, `size=10`, `totalElements=25`, `totalPages=3`. Ціни першої й останньої картки: 199.00 і 599.00.

Друга сторінка:

```bash
curl.exe "http://localhost:8080/api/games/page?page=1&size=10&sort=price,asc"
```

Очікувані метадані: `page=1`, `size=10`, `totalElements=25`, `totalPages=3`. Ціни першої й останньої картки: 649.00 і 1149.00. Вміст не повторюється з першою сторінкою. Повні очікувані JSON-відповіді: [page 0](examples/expected-page-0.json), [page 1](examples/expected-page-1.json).

Третя сторінка, інший напрям та фільтр:

```bash
curl.exe "http://localhost:8080/api/games/page?page=2&size=10&sort=price,asc"
curl.exe "http://localhost:8080/api/games/page?page=0&size=5&sort=price,desc"
curl.exe "http://localhost:8080/api/games/page?genre=rpg&page=0&size=5&sort=releaseYear,desc"
```

## Повнотекстовий пошук

Пошук одного слова на чистій базі:

```bash
curl.exe -G "http://localhost:8080/api/games/search" --data-urlencode "q=Зоряний"
```

Очікувано: 200, серед результатів «Зоряний маршрут». Пошук двох слів (обидва мають зустрічатися у назві/описі):

```bash
curl.exe -G "http://localhost:8080/api/games/search" --data-urlencode "q=Зоряний маршрут"
curl.exe -G "http://localhost:8080/api/games/search" --data-urlencode "q=Зорян"
```

Перший запит очікувано знаходить «Зоряний маршрут», другий повертає `[]` на чистому каталозі: `simple` не шукає підрядки. Запити з порожнім або відсутнім параметром `q` повертають 400:

```bash
curl.exe -i "http://localhost:8080/api/games/search?q="
curl.exe -i "http://localhost:8080/api/games/search"
```

Фільтр за жанром окремо й у поєднанні з пагінацією:

```bash
curl.exe "http://localhost:8080/api/games?genre=rpg"
curl.exe "http://localhost:8080/api/games/page?genre=RPG&page=0&size=3&sort=price,desc"
```

## VIEW і функція

```bash
curl.exe "http://localhost:8080/api/games/affordable"
curl.exe "http://localhost:8080/api/games/count-by-genre?genre=RPG"
```

На чистій базі VIEW поверне 12 ігор ціною до 700 грн включно; функція поверне `{"genre":"RPG","count":6}`. Після зміни даних результати зміняться.

## CRUD

```bash
curl.exe "http://localhost:8080/api/games"
curl.exe "http://localhost:8080/api/games/1"
curl.exe "http://localhost:8080/api/games?genre=RPG"
curl.exe -i -X POST "http://localhost:8080/api/games" -H "Content-Type: application/json" --data-binary "@examples/create-game.json"
```

POST повертає 201 і призначений ID. На чистій базі перша нова гра отримає ID 26. У наступних запитах використайте ID з відповіді POST, якщо він інший:

```bash
curl.exe -i -X PUT "http://localhost:8080/api/games/26" -H "Content-Type: application/json" --data-binary "@examples/update-game.json"
curl.exe -i -X DELETE "http://localhost:8080/api/games/26"
curl.exe -i "http://localhost:8080/api/games/26"
```

Очікувано: 200, 204, 404. Некоректні дані (400):

```bash
curl.exe -i -X POST "http://localhost:8080/api/games" -H "Content-Type: application/json" --data-binary "@examples/invalid-game.json"
curl.exe -i "http://localhost:8080/api/games/page?sort=unknown,asc"
```

Значення вище — очікувані на основі seed-даних; це не збережений лог фактичного запуску.
