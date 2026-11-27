# Лабораторная №3. REST API заказов

Вариант №9 продолжает вторую лабораторную. У заказа есть идентификатор, имя покупателя и сумма типа `double`. Контроллер принимает HTTP-запросы, сервис обрабатывает отсутствие заказа, а JDBC-репозиторий выполняет запросы к PostgreSQL.

## Сборка и запуск

Команды выполняются из корня репозитория на JDK 25 при работающем Docker.

```bash
mvn -pl lab-3 clean verify
docker compose -f lab-2/docker-compose.yml up -d --wait
java -jar lab-3/target/lab-3-1.0.0-SNAPSHOT-fat.jar
```

Приложение слушает порт 8080. Оно использует PostgreSQL из Compose второй лабораторной. При первом запуске Flyway создаёт отдельную схему `lab3` с таблицей `orders`. Для подключения к другой базе можно задать `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` и `SPRING_DATASOURCE_PASSWORD`.

## HTTP API

| Метод и адрес | Результат |
| --- | --- |
| `POST /orders` | Принимает имя и сумму. Возвращает HTTP 201 и числовой ID нового заказа. |
| `GET /orders/{id}` | Возвращает заказ по ID. |
| `GET /orders?customerName=Анна` | Ищет по точному имени. При нескольких совпадениях возвращает заказ с наименьшим ID. |
| `GET /orders` | Возвращает массив заказов по возрастанию ID. |
| `PUT /orders/{id}` | Заменяет имя и сумму. Возвращает HTTP 204. |
| `DELETE /orders/{id}` | Удаляет заказ. Возвращает HTTP 204. |

Пример создания и чтения заказа:

```bash
id=$(curl -fsS http://localhost:8080/orders \
  -H 'Content-Type: application/json' \
  -d '{"customerName":"Анна","amount":42.5}')
curl -fsS "http://localhost:8080/orders/$id"
```

Если заказ отсутствует, поиск, обновление и удаление возвращают HTTP 404. Для создания и обновления обязательны непустое имя длиной до 255 символов и сумма. При нарушении этих условий сервер возвращает HTTP 400.

## Тесты

Команда `mvn -pl lab-3 test` запускает оба набора. Unit-тесты проверяют шесть методов сервиса с Mockito. MVC-тесты запускают контекст Spring Boot и отправляют запросы через MockMvc. Testcontainers создаёт для них временный PostgreSQL 18, а Spring откатывает транзакцию каждого теста.

Для запуска только unit-тестов достаточно `mvn -pl lab-3 -Dtest=DefaultOrderServiceTest test`.
