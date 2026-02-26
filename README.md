# 📚 Онлайн Кітапхана - Электронная Библиотека

**Полнофункциональная система онлайн библиотеки для чтения и скачивания электронных книг**

Қазақша: Кітаптарды оқуға және жүктеп алуға арналған толық функционалды онлайн кітапхана жүйесі

---

## 🎯 О проекте / Жоба туралы

**Онлайн Кітапхана** - это современное веб-приложение для управления электронной библиотекой с интеграцией Open Library API.

### Основные возможности / Негізгі мүмкіндіктер:

✅ Регистрация и авторизация пользователей (Spring Security)  
✅ Поиск книг через Open Library API  
✅ Добавление книг в личную библиотеку  
✅ Управление избранным и прогрессом чтения  
✅ История чтения и статистика  
✅ Категории и жанры книг  
✅ Многоязычность (русский/казахский)  
✅ Админ панель для управления  
✅ REST API для фронтенда  

---

## 🛠️ Технологический стек / Технологиялық стек

### Backend:
- **Java 17+**
- **Spring Boot 3.5.7**
- **Spring Security** - аутентификация и авторизация
- **Spring Data JPA** - работа с БД
- **Hibernate** - ORM
- **PostgreSQL** - база данных
- **Lombok** - упрощение кода
- **Caffeine** - кеширование
- **WebClient** - HTTP клиент для внешних API
- **JWT** - токен-based аутентификация

### Внешние API:
- **Open Library API** - поиск и информация о книгах

### Инструменты:
- **Maven** - управление зависимостями
- **pgAdmin 4** - управление PostgreSQL
- **Postman** - тестирование API

---

## 📋 Предварительные требования / Алдын ала талаптар

Перед началом убедитесь что у вас установлено:

### 1. Java Development Kit (JDK) 17 или выше
```bash
# Проверка версии / Нұсқаны тексеру
java -version
```
📥 Скачать: https://adoptium.net/

### 2. PostgreSQL 15+
```bash
# Проверка / Тексеру
psql --version
```
📥 Скачать: https://www.postgresql.org/download/

### 3. Maven (опционально, встроен в проект)
```bash
mvn -version
```

### 4. Git (для клонирования репозитория)
```bash
git --version
```

---

## 🚀 Установка и запуск / Орнату және іске қосу

### Шаг 1: Клонирование репозитория

```bash
git clone https://github.com/yourusername/online-kitaphana.git
cd online-kitaphana
```

### Шаг 2: Создание базы данных PostgreSQL

1. Откройте **pgAdmin 4**
2. Подключитесь к серверу PostgreSQL
3. Создайте новую базу данных:
   - Правый клик на `Databases` → `Create` → `Database`
   - Имя: `online_kitaphana`
   - Owner: `postgres`
   - Нажмите `Save`

Или через командную строку:
```bash
# Windows
psql -U postgres
CREATE DATABASE online_kitaphana;
\q

# Linux/Mac
sudo -u postgres psql
CREATE DATABASE online_kitaphana;
\q
```

### Шаг 3: Настройка application.properties

Откройте `src/main/resources/application.properties` и измените:

```properties
# ⚠️ ВАЖНО: Смените пароль на свой!
spring.datasource.password=ВАШ_ПАРОЛЬ_ОТ_POSTGRESQL
```

### Шаг 4: Установка зависимостей Maven

```bash
# Windows PowerShell
.\mvnw.cmd clean install

# Linux/Mac
./mvnw clean install
```

### Шаг 5: Запуск приложения

#### Способ 1: Через Maven
```bash
# Windows
.\mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

#### Способ 2: Через IntelliJ IDEA
1. Откройте проект в IntelliJ IDEA
2. Найдите файл `OnlineKitaphanaApplication.java`
3. Нажмите зеленую кнопку ▶️ `Run` (или `Shift+F10`)

#### Способ 3: Через JAR файл
```bash
# Сначала создайте JAR
.\mvnw.cmd clean package

# Затем запустите
java -jar target/online-kitaphana-1.0.0-SNAPSHOT.jar
```

### Шаг 6: Проверка запуска

Если всё прошло успешно, вы увидите в консоли:

```
╔══════════════════════════════════════════════════════════════╗
║        🎓 ОНЛАЙН КІТАПХАНА / ONLINE LIBRARY 📚               ║
║        ✅ Приложение успешно запущено!                       ║
║        🌐 URL: http://localhost:8080                         ║
╚══════════════════════════════════════════════════════════════╝
```

Откройте браузер и перейдите по адресу: **http://localhost:8080**

---

## 📡 API Endpoints

### Аутентификация / Authentication

| Метод | Endpoint | Описание | Доступ |
|-------|----------|----------|--------|
| POST | `/api/auth/register` | Регистрация нового пользователя | Публичный |
| POST | `/api/auth/login` | Вход в систему | Публичный |
| GET | `/api/auth/me` | Информация о текущем пользователе | Аутентифицированный |
| POST | `/api/auth/logout` | Выход из системы | Аутентифицированный |

### Книги / Books

| Метод | Endpoint | Описание | Доступ |
|-------|----------|----------|--------|
| GET | `/api/books/search/external?query=...` | Поиск в Open Library | Публичный |
| GET | `/api/books/search?query=...` | Поиск в локальной БД | Публичный |
| GET | `/api/books/{id}` | Детали книги | Публичный |
| GET | `/api/books/popular` | Популярные книги | Публичный |
| GET | `/api/books/recent` | Новые книги | Публичный |
| GET | `/api/books/categories` | Все категории | Публичный |

### Личная библиотека / User Library

| Метод | Endpoint | Описание | Доступ |
|-------|----------|----------|--------|
| GET | `/api/library` | Моя библиотека | Пользователь |
| POST | `/api/library/add/{bookId}` | Добавить книгу | Пользователь |
| DELETE | `/api/library/remove/{bookId}` | Удалить книгу | Пользователь |
| GET | `/api/library/favorites` | Избранные книги | Пользователь |
| PUT | `/api/library/favorite/{bookId}` | Добавить/убрать из избранного | Пользователь |
| PUT | `/api/library/progress/{bookId}?page=...` | Обновить прогресс | Пользователь |
| GET | `/api/library/statistics` | Статистика библиотеки | Пользователь |

---

## 🧪 Тестирование API

### Примеры запросов с помощью curl:

#### 1. Регистрация пользователя
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "password": "password123",
    "confirmPassword": "password123",
    "firstName": "Иван",
    "lastName": "Иванов",
    "preferredLanguage": "ru"
  }'
```

#### 2. Поиск книг в Open Library
```bash
curl "http://localhost:8080/api/books/search/external?query=Tolstoy&limit=5"
```

#### 3. Получение популярных книг
```bash
curl "http://localhost:8080/api/books/popular?limit=10"
```

### Использование Postman:
1. Импортируйте коллекцию запросов (если предоставлена)
2. Установите базовый URL: `http://localhost:8080`
3. Для защищенных endpoints используйте Cookie после входа

---

## 🗂️ Структура проекта / Жоба құрылымы

```
online-kitaphana/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── kz/library/kitaphana/
│   │   │       ├── config/           # Конфигурации
│   │   │       │   ├── SecurityConfig.java
│   │   │       │   ├── WebConfig.java
│   │   │       │   └── CacheConfig.java
│   │   │       ├── controller/       # REST Controllers
│   │   │       │   ├── AuthController.java
│   │   │       │   ├── BookController.java
│   │   │       │   └── UserLibraryController.java
│   │   │       ├── dto/              # Data Transfer Objects
│   │   │       │   ├── UserRegistrationDto.java
│   │   │       │   ├── BookDto.java
│   │   │       │   └── ApiResponseDto.java
│   │   │       ├── entity/           # JPA Entities
│   │   │       │   ├── User.java
│   │   │       │   ├── Book.java
│   │   │       │   ├── UserLibrary.java
│   │   │       │   └── ReadingHistory.java
│   │   │       ├── repository/       # JPA Repositories
│   │   │       │   ├── UserRepository.java
│   │   │       │   ├── BookRepository.java
│   │   │       │   └── ...
│   │   │       ├── service/          # Business Logic
│   │   │       │   ├── UserService.java
│   │   │       │   ├── BookService.java
│   │   │       │   └── ...
│   │   │       ├── external/         # External API Integration
│   │   │       │   └── OpenLibraryService.java
│   │   │       ├── exception/        # Exception Handlers
│   │   │       │   └── GlobalExceptionHandler.java
│   │   │       └── OnlineKitaphanaApplication.java
│   │   └── resources/
│   │       ├── application.properties  # Конфигурация
│   │       ├── static/                 # CSS, JS, Images
│   │       └── templates/              # HTML шаблоны
│   └── test/                           # Тесты
├── target/                             # Скомпилированные файлы
├── pom.xml                             # Maven зависимости
└── README.md                           # Этот файл
```

---

## 🔧 Решение проблем / Мәселелерді шешу

### ❌ Проблема: "Connection refused" к PostgreSQL

**Решение:**
1. Убедитесь что PostgreSQL запущен:
   ```bash
   # Windows
   services.msc → найдите PostgreSQL → Запустить
   
   # Linux
   sudo systemctl status postgresql
   sudo systemctl start postgresql
   ```
2. Проверьте порт (по умолчанию 5432)
3. Проверьте пароль в `application.properties`

### ❌ Проблема: "Port 8080 already in use"

**Решение:**
1. Измените порт в `application.properties`:
   ```properties
   server.port=8081
   ```
2. Или остановите процесс на порту 8080:
   ```bash
   # Windows
   netstat -ano | findstr :8080
   taskkill /PID <номер_процесса> /F
   
   # Linux
   lsof -i :8080
   kill -9 <PID>
   ```

### ❌ Проблема: Ошибки компиляции с Lombok

**Решение:**
1. Установите Lombok plugin в IntelliJ IDEA:
   - `File` → `Settings` → `Plugins` → найдите "Lombok" → `Install`
2. Включите Annotation Processing:
   - `Settings` → `Build, Execution, Deployment` → `Compiler` → `Annotation Processors`
   - Поставьте галочку "Enable annotation processing"

### ❌ Проблема: Open Library API не отвечает

**Решение:**
- Проверьте интернет соединение
- API может быть временно недоступен
- Используйте локальный поиск: `/api/books/search`

---

## 📚 Дальнейшая разработка / Әрі қарай әзірлеу

### Планируемые функции:
- [ ] Frontend на React/Vue
- [ ] Email уведомления
- [ ] Рецензии и рейтинги
- [ ] Рекомендательная система
- [ ] Социальные функции
- [ ] PWA для офлайн чтения
- [ ] Интеграция с другими API (Google Books, Librivox)
- [ ] Мобильное приложение

---

## 🤝 Вклад в проект / Жобаға үлес

Contributions are welcome! / Үлестер қош келдіңіздер!

1. Fork the project
2. Create your feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

---

## 📝 Лицензия / Лицензия

Этот проект создан в образовательных целях.

---

## 👨‍💻 Автор / Автор

**Онлайн Кітапхана Team**

- 📧 Email: support@onlinekitaphana.kz
- 🌐 Website: https://onlinekitaphana.kz

---

## 🙏 Благодарности / Алғыс айту

- [Spring Boot](https://spring.io/projects/spring-boot)
- [Open Library](https://openlibrary.org/)
- [PostgreSQL](https://www.postgresql.org/)
- [Lombok](https://projectlombok.org/)

---

**Приятного использования! Жақсы пайдаланыңыз! 📚✨**
