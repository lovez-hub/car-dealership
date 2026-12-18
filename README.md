# Автосалон на Java и Spring Boot

Моё решение учебных задач ИТМО. Два сервиса обрабатывают заказы на автомобили со склада и сборку под заказ.

- [order-service](order-service) принимает заказы и заявки на тест-драйв. При переходе заказа в статус `PAID` сервис сохраняет событие в той же транзакции PostgreSQL. Отдельный обработчик отправляет его в Kafka.
- [storage-service](storage-service) ведёт каталог автомобилей, обрабатывает заявки на сборку и передаёт результат через Kafka.
- Для получения списка доступных машин и поиска по ID сервисы используют [gRPC](contracts/src/main/proto/storage.proto). За аутентификацию отвечает Keycloak.

## Сборка и проверка

Нужны JDK 21 и Docker с Compose. Gradle Wrapper входит в репозиторий. Из корня проекта выполните

```sh
./gradlew test bootJar
./gradlew integrationTest
```

Интеграционные тесты запускают PostgreSQL и Kafka через Testcontainers. Они проверяют в том числе [отправку событий из outbox](order-service/src/integrationTest/java/org/example/OutboxPatternIT.java) и [запросы к складу по gRPC](storage-service/src/integrationTest/java/org/example/StorageCarGrpcServiceIT.java).

## Локальный запуск

После сборки JAR запустите оба сервиса и их зависимости

```sh
docker compose up --build
```

Swagger UI доступен для [заказов](http://localhost:8080/swagger-ui.html) и [склада](http://localhost:8081/swagger-ui.html). В конфигурации используются демонстрационные учётные записи для локальной разработки. Команда `docker compose down` остановит сервисы и сохранит том PostgreSQL.
