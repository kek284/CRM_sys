# CRM System

REST API для продавцов, транзакций и аналитики.

## Что умеет

- CRUD для продавцов
- Создание и просмотр транзакций
- Аналитика: топ-продавец, продавцы с низкой суммой продаж, лучший период активности
- Централизованные ошибки
- Запуск с PostgreSQL или без БД через профиль `nodb`

## Стек

- Java 11+
- Spring Boot
- Maven
- PostgreSQL

## Секреты и доступ к БД

Для PostgreSQL используются переменные окружения:

- `DB_URL`
- `DB_USER`
- `DB_PASSWORD`

Шаблон лежит в `.env.example`. 

Пример запуска:

```bash
set -a
source .env
set +a
mvn spring-boot:run
```

## Запуск

Сборка:

```bash
mvn -DskipTests package
```

Запуск JAR:

```bash
java -jar target/crm-system-1.0-SNAPSHOT.jar
```

Обычный запуск:

```bash
mvn spring-boot:run
```

Без БД (профиль `nodb`):

```bash
mvn -Dspring-boot.run.profiles=nodb spring-boot:run
```

или с JAR:

```bash
java -jar target/crm-system-1.0-SNAPSHOT.jar --spring.profiles.active=nodb
```

При использовании профиля `nodb`:
- GET запросы возвращают пустые списки (HTTP 200)
- POST/PUT/DELETE возвращают HTTP 503 с сообщением "DB disabled (nodb)"
- Полезно для тестирования API структуры без БД

Если занят `8080`:

```bash
mvn -Dspring-boot.run.arguments=--server.port=8081 spring-boot:run
```

## Проверка

```bash
curl http://localhost:8080/ping
curl http://localhost:8080/
```

## API

### Sellers

- `GET /sellers`
- `GET /sellers/{id}`
- `POST /sellers`
- `PUT /sellers/{id}`
- `DELETE /sellers/{id}`
- `GET /sellers/{id}/transactions`

Пример:

```bash
curl -X POST 'http://localhost:8080/sellers' \
  -H 'Content-Type: application/json' \
  -d '{
    "name": "Иван",
    "contactInfo": "+7-999-111-22-33",
    "registrationDate": "2024-05-01T12:00:00"
  }'
```

### Transactions

- `GET /transactions`
- `GET /transactions/{id}`
- `POST /transactions`

Пример:

```bash
curl -X POST 'http://localhost:8080/transactions' \
  -H 'Content-Type: application/json' \
  -d '{
    "sellerId": 1,
    "amount": 123.45,
    "paymentType": "CARD",
    "transactionDate": "2024-05-10T10:00:00"
  }'
```

### Analytics

- `GET /analytics/top-seller?start=...&end=...`
- `GET /analytics/top-seller/by-period?period=MONTH&date=...`
- `GET /analytics/sellers/low-sum?limit=...&start=...&end=...`
- `GET /analytics/sellers/low-sum/by-period?limit=...&period=QUARTER&date=...`
- `GET /analytics/sellers/{id}/best-period?granularity=WEEK`

Параметры:

- `period`: `DAY | MONTH | QUARTER | YEAR`
- `granularity`: `DAY | WEEK | MONTH`

## Ошибки

Ошибки возвращаются в JSON через общий обработчик.

## Тесты

```bash
mvn test
```
