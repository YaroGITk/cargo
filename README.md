# Cargo Transport System


## 1. Стек и версии

### Backend
- Java: 21+

### Frontend
- Node.js: 20+

## 2. Структура проекта
- `cargo-transport-backend` — Spring Boot REST API
- `cargo-transport-frontend` — React SPA

## 3. Требования к окружению
- Запущенный PostgreSQL
- Созданная БД и пользователь:
  - БД: `cargo_transport`
  - Пользователь: `cargo_user`
  - Пароль: `cargo_pass`
- Порт backend: 8080
- Порт frontend dev: 5173/5174 (Vite может выбрать свободный)

## 4. Конфиг backend (`application.yml`)
Файл: `cargo-transport-backend/src/main/resources/application.yml`

Используется по умолчанию:
- `spring.datasource.url=jdbc:postgresql://localhost:5432/cargo_transport`
- `spring.datasource.username=cargo_user`
- `spring.datasource.password=cargo_pass`
- `spring.jpa.hibernate.ddl-auto=validate`
- `spring.flyway.enabled=true`
- `server.port=8080`
- `app.jwt.secret=<secret>`
- `app.jwt.expiration-minutes=240`

## 6. Дефолтные данные

### Пользователи (логин/пароль)
Пароль для всех: `password`
- Dispatcher: `dispatcher`
- Accountant: `accountant`
- Driver: `driver1`
- Driver: `driver2`

## 7. Как запустить

### 7.1 Backend
```powershell
cd cargo-transport-backend
mvn clean install
mvn spring-boot:run
```

API будет доступен на `http://localhost:8080`.

### 7.2 Frontend
```powershell
cd cargo-transport-frontend
npm install
npm run dev
```