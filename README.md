# Hibernate DAO Project

Учебный проект на Java для отработки работы с базой данных через Hibernate (JPA), реализации DAO-слоя и управления транзакциями.

## Стек технологий

- **Язык:** Java 17+
- **ORM:** Hibernate 7.4.17.Final
- **База данных:** PostgreSQL
- **Сборка:** Maven
- **Логирование:** SLF4J + Logback
- **Драйвер БД:** `org.postgresql:postgresql`

## Функционал

Проект реализует базовый CRUD для сущности `User`:

- Создание пользователя (`save`)
- Поиск по ID (`findById`)
- Поиск по имени (`findByName`)
- Получение всех пользователей (`findAll`)
- Удаление пользователя (`delete`)
- Управление транзакциями (явное начало, коммит, откат при ошибке)
- Обработка исключений и логирование

## Структура проекта

- `src/main/java/.../entity/User.java` — сущность JPA.
- `src/main/java/.../dao/UserDao.java`, `UserDaoImpl.java` — DAO-интерфейс и реализация.
- `src/main/java/.../util/HibernateUtil.java`, HibernateExecutor.java` — утилиты для создания и управления `SessionFactory` и `Transaction` соответственно.
- `src/main/resources/hibernate.cfg.xml` — конфигурация Hibernate.
- `src/main/resources/db.properties` — параметры подключения к БД (не коммитится).
- `src/main/java/.../HibernateReleaseApplication.java` — точка входа, демонстрация работы DAO.
- `src/main/java/.../ConcoleAppTest.java` — тестирование Service-слоя
- `src/main/java/.../UserDaoReleaseIT.java` — тестирование Dao-слоя
- `src/main/resources/hibernate-test.cfg.xml` — конфигурация Hibernate для тестов.

## Как запустить

1. **Установите PostgreSQL** и создайте базу данных, например `hibernate_demo`.
2. **Создайте пользователя** и задайте пароль.
3. **Настройте подключение**:
   - Скопируйте `db.properties.example` в `db.properties`.
   - Заполните поля: `hibernate.connection.username`, `hibernate.connection.password`.
4. **Запустите проект** через Maven:
   ```bash
   mvn exec:java -Dexec.mainClass="AlexeyKlimanov.com.github.HibernateRelease.HibernateReleaseApplication"

## Тестирование

Проект покрыт тестами двух уровней:

### Unit-тесты (`mvn test`)
- `ConsoleAppTest` — консольный слой: проверяется разбор команд,
  обработка некорректного ввода и взаимодействие с сервисом через
  Mockito. Ввод подаётся через `ByteArrayInputStream`, вывод
  перехватывается в буфер и проверяется assertions'ами.
- `SmokeTest` — базовая проверка контекста.

### Интеграционные тесты (`mvn verify`)
- `UserDaoReleaseIT` — DAO-слой против реального PostgreSQL.
  База поднимается в Docker-контейнере через [Testcontainers](https://testcontainers.com/):
  тест сам создаёт контейнер `postgres:19`, генерирует подключение
  и разворачивает схему (`hibernate.hbm2ddl.auto=create-drop`),
  после теста всё уничтожается.

| Команда | Что запускает |
|---|---|
| `mvn test` | только unit-тесты, Docker не нужен |
| `mvn verify` | unit + интеграционные, нужен запущенный Docker |

!Для запуска интеграционных тестов требуется установленный Docker!