# Кафедра — учебная платформа по ORM и Hibernate

REST API для управления курсами, расписанием, записью студентов, домашними работами, тестами и оценками. Стек — Java 21, Spring Boot 3.5.7, Spring Data JPA, Hibernate, PostgreSQL и Gradle 8.14.3.

## Запуск и проверка

Запустите сервис из корня проекта одним из способов ниже. Команда `curl http://localhost:8080/api/courses` вернёт список курсов в JSON.

| Режим | Запуск |
|---|---|
| Демо, Java 21 | `java -jar dist/orm-learning-platform.jar --spring.profiles.active=demo --server.address=127.0.0.1`. База H2 хранится в `data/`. |
| Docker + PostgreSQL 17 | Скопируйте `.env.example` в `.env`, заполните `DB_PASSWORD`, выполните `docker compose up --build -d --wait`. Порт — `APP_PORT` (8080). Остановка — `docker compose down`. |
| Своя PostgreSQL | Создайте БД и пользователя с правами на создание таблиц, задайте `DB_PASSWORD`. По умолчанию `DB_URL=jdbc:postgresql://localhost:5432/orm_platform`, `DB_USERNAME=orm_platform`. Запустите `java -jar dist/orm-learning-platform.jar` (профиль `dev`). |

**Сборка из исходников.** С JDK 21 выполните `.\gradlew.bat clean check bootJar` (Windows) или `sh gradlew clean check bootJar` (Linux/macOS). Wrapper загрузит зависимости. Команда проверит код и соберёт JAR. Для Docker скопируйте `build/libs/orm-learning-platform-1.0.0.jar` в `dist/orm-learning-platform.jar`, создав каталог при необходимости.

## REST API

Префикс `/api`, формат JSON, даты ISO 8601 с часовым поясом. Для создания, изменения и удаления заданий и тестов и для чтения ключа теста нужен параметр `?teacherId=…`.

| Метод | Путь | Поля запроса или результат |
|---|---|---|
| GET, POST | `/users`, `/categories`, `/tags`, `/courses` | Пользователь — `name, email, role` (STUDENT/TEACHER), `bio` опционально. Категория и метка — `name`. Курс — `title, description, teacherId, categoryId`, массив `tagIds` опционально. |
| GET, PUT, DELETE | `/users/{id}`, `/categories/{id}`, `/tags/{id}`, `/courses/{id}` | Курс включает модули и уроки. PUT принимает все обязательные поля. |
| POST | `/courses/{id}/modules`, `/modules/{id}/lessons` | `title, position` (от 1). Для урока также `content` и необязательное `scheduledAt`. |
| GET, PUT, DELETE | `/modules/{id}`, `/lessons/{id}` | Модуль или урок. |
| POST | `/courses/{id}/enrollments` | Запись — `{"studentId":2}`. |
| DELETE | `/courses/{id}/enrollments/{studentId}` | Отписка. История сохраняется. |
| GET | `/courses/{id}/students`, `/users/{id}/courses` | Студенты курса и курсы студента. |
| GET, POST | `/courses/{id}/reviews` | `studentId, rating` (1–5), `comment`. |
| GET, POST | `/lessons/{id}/assignments` | `title, description, dueAt, maxScore` (1–1000). |
| GET, PUT, DELETE | `/assignments/{id}`, `/quizzes/{id}` | Правки и удаление — до первой сдачи. Студент получает тест без ключа. |
| GET, POST | `/assignments/{id}/submissions` | Решения задания. Сдача один раз до дедлайна — `studentId, content`. |
| GET | `/students/{id}/submissions` | Работы студента с оценками. |
| PUT | `/submissions/{id}/grade` | Оценивание — `{"teacherId":1,"score":8,"feedback":"Зачтено"}`. Балл от 0 до `maxScore`. |
| GET, POST | `/courses/{id}/quizzes` | `title, questions[]`. У вопроса — `text, options[]`, у варианта — `text, correct`. Минимум два варианта, один верный. |
| GET | `/quizzes/{id}/key` | Ключ для преподавателя курса. |
| GET, POST | `/quizzes/{id}/attempts` | Попытки теста. Для сдачи — `studentId, answers[]`, по паре `questionId, optionId` на вопрос. |
| GET | `/courses/{id}/quiz-attempts`, `/students/{id}/quiz-attempts` | Результаты по курсу или студенту. |

## Архитектура и тесты

15 JPA-сущностей. `catalog` хранит каталог, расписание и записи, `assessment` — задания, тесты и результаты, `common` обрабатывает ошибки, `demo` заполняет БД. Пользователь и профиль связаны 1:1, курс и модули — 1:N, курсы и метки — M:N. Сервисы формируют DTO внутри транзакции с `@EntityGraph` и пакетной загрузкой. Коллекции ленивые, Open Session in View отключён.

Тесты используют H2 в памяти.
