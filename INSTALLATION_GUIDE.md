# 📥 Руководство по установке - Онлайн Кітапхана

**Пошаговая инструкция для начинающих / Бастаушыларға арналған қадамдық нұсқаулық**

---

## 🎯 Что мы будем устанавливать

1. ☕ **Java 17** - язык программирования
2. 🗄️ **PostgreSQL** - база данных
3. 🔧 **pgAdmin 4** - инструмент управления базой данных
4. 📦 **Maven** - менеджер зависимостей (встроен в проект)

---

## Шаг 1: Установка Java 17

### Windows:

1. **Скачайте Java 17:**
   - Откройте: https://adoptium.net/
   - Нажмите кнопку **Download** для Windows x64
   - Сохраните файл `OpenJDK17U-jdk_x64_windows_hotspot_17.x.x.msi`

2. **Установите Java:**
   - Запустите скачанный файл
   - Нажимайте "Next" → "Next" → "Install"
   - Дождитесь завершения установки

3. **Проверьте установку:**
   ```powershell
   # Откройте PowerShell и выполните:
   java -version
   
   # Должно появиться что-то вроде:
   # openjdk version "17.0.x"
   ```

4. **Если команда не найдена:**
   - Откройте "Системные переменные"
   - Добавьте в PATH: `C:\Program Files\Eclipse Adoptium\jdk-17.x.x-hotspot\bin`

---

## Шаг 2: Установка PostgreSQL

### Windows:

1. **Скачайте PostgreSQL:**
   - Откройте: https://www.postgresql.org/download/windows/
   - Нажмите "Download the installer"
   - Выберите версию 15 или 16 для Windows x86-64
   - Сохраните файл `postgresql-15.x-windows-x64.exe`

2. **Установите PostgreSQL:**
   
   **Шаг 2.1:** Запустите установщик
   - Дважды кликните на скачанный файл
   - Нажмите "Next"

   **Шаг 2.2:** Выберите компоненты
   - ✅ PostgreSQL Server
   - ✅ pgAdmin 4
   - ✅ Stack Builder (можно снять галочку)
   - Нажмите "Next"

   **Шаг 2.3:** Выберите папку установки
   - Оставьте по умолчанию: `C:\Program Files\PostgreSQL\15`
   - Нажмите "Next"

   **Шаг 2.4:** ВАЖНО! Установите пароль
   - Введите пароль для суперпользователя `postgres`
   - **ЗАПОМНИТЕ ЭТОТ ПАРОЛЬ!** Он понадобится позже
   - Рекомендуется: `postgres` (для разработки)
   - Нажмите "Next"

   **Шаг 2.5:** Порт
   - Оставьте порт: `5432`
   - Нажмите "Next"

   **Шаг 2.6:** Locale
   - Оставьте по умолчанию
   - Нажмите "Next" → "Next" → "Finish"

3. **Проверьте установку:**
   ```powershell
   # В PowerShell:
   psql --version
   
   # Должно появиться:
   # psql (PostgreSQL) 15.x
   ```

---

## Шаг 3: Создание базы данных

### Способ 1: Через pgAdmin 4 (Графический интерфейс)

1. **Откройте pgAdmin 4:**
   - Найдите в меню Пуск: "pgAdmin 4"
   - Запустите приложение
   - При первом запуске установите мастер-пароль (можно тот же что и для postgres)

2. **Подключитесь к серверу:**
   - В левом меню найдите "Servers" → "PostgreSQL 15"
   - Кликните правой кнопкой → "Connect Server"
   - Введите пароль, который вы установили при установке
   - Нажмите "OK"

3. **Создайте базу данных:**
   - В левом меню: `Servers` → `PostgreSQL 15` → `Databases`
   - Правый клик на "Databases" → `Create` → `Database...`
   
   **В появившемся окне:**
   - **Database:** `online_kitaphana`
   - **Owner:** `postgres`
   - Вкладка "SQL" - здесь можно увидеть SQL команду
   - Нажмите "Save"

4. **Проверьте создание:**
   - В списке Databases должна появиться `online_kitaphana`
   - ✅ База данных готова!

### Способ 2: Через командную строку

```powershell
# Откройте PowerShell или cmd
# Подключитесь к PostgreSQL:
psql -U postgres

# Введите пароль когда попросит

# Создайте базу данных:
CREATE DATABASE online_kitaphana;

# Проверьте создание:
\l

# Выйдите:
\q
```

---

## Шаг 4: Настройка проекта

1. **Откройте проект в IntelliJ IDEA или VS Code**

2. **Измените пароль в application.properties:**
   
   Откройте файл: `src/main/resources/application.properties`
   
   Найдите строку:
   ```properties
   spring.datasource.password=postgres
   ```
   
   Замените `postgres` на ВАШ пароль от PostgreSQL:
   ```properties
   spring.datasource.password=ВАШ_ПАРОЛЬ
   ```

3. **Сохраните файл** (Ctrl+S)

---

## Шаг 5: Первый запуск приложения

### Способ 1: Через IntelliJ IDEA

1. **Откройте проект:**
   - File → Open → выберите папку `java_nash`

2. **Дождитесь индексации:**
   - IntelliJ IDEA будет загружать зависимости Maven
   - Это может занять 5-10 минут при первом запуске
   - Внизу экрана появится прогресс-бар

3. **Установите Lombok Plugin:**
   - File → Settings → Plugins
   - Найдите "Lombok" → Install
   - Перезапустите IntelliJ IDEA

4. **Включите Annotation Processing:**
   - File → Settings → Build, Execution, Deployment → Compiler → Annotation Processors
   - ✅ Enable annotation processing
   - Apply → OK

5. **Запустите приложение:**
   - Найдите файл: `OnlineKitaphanaApplication.java`
   - Нажмите зеленую кнопку ▶️ рядом с `public static void main`
   - Или нажмите Shift+F10

6. **Дождитесь запуска:**
   - В консоли появится:
   ```
   ╔══════════════════════════════════════════════════════════════╗
   ║        🎓 ОНЛАЙН КІТАПХАНА / ONLINE LIBRARY 📚               ║
   ║        ✅ Приложение успешно запущено!                       ║
   ║        🌐 URL: http://localhost:8080                         ║
   ╚══════════════════════════════════════════════════════════════╝
   ```

### Способ 2: Через Maven (командная строка)

```powershell
# Перейдите в папку проекта:
cd C:\Users\Remus\OneDrive\Desktop\java_nash

# Установите зависимости:
.\mvnw.cmd clean install

# Запустите приложение:
.\mvnw.cmd spring-boot:run
```

---

## Шаг 6: Открытие приложения

1. **Откройте браузер** (Chrome, Firefox, Edge)

2. **Перейдите по адресу:**
   ```
   http://localhost:8080
   ```

3. **Вы должны увидеть:**
   - Красивую главную страницу с фиолетовым градиентом
   - Логотип "📚 Онлайн Кітапхана"
   - Поле поиска
   - Карточки с функциями

4. **Поздравляем! 🎉 Приложение запущено!**

---

## 🧪 Тестирование API

### Через браузер:

1. **Проверьте API книг:**
   ```
   http://localhost:8080/api/books/popular?limit=5
   ```
   Должен вернуться JSON с популярными книгами

2. **Поиск в Open Library:**
   ```
   http://localhost:8080/api/books/search/external?query=Tolstoy&limit=5
   ```
   Должен вернуться список книг Толстого

3. **Получить категории:**
   ```
   http://localhost:8080/api/books/categories
   ```

### Через Postman:

1. **Установите Postman:** https://www.postman.com/downloads/

2. **Создайте новый Request:**
   - Метод: POST
   - URL: `http://localhost:8080/api/auth/register`
   - Body → raw → JSON:
   ```json
   {
     "email": "test@example.com",
     "password": "password123",
     "confirmPassword": "password123",
     "firstName": "Тест",
     "lastName": "Тестов",
     "preferredLanguage": "ru"
   }
   ```
   - Send

3. **Вы должны получить ответ:**
   ```json
   {
     "success": true,
     "message": "Регистрация прошла успешно!",
     "data": {
       "id": 1,
       "email": "test@example.com",
       ...
     }
   }
   ```

---

## ❌ Частые проблемы и решения

### Проблема 1: "Connection refused" к PostgreSQL

**Причина:** PostgreSQL не запущен

**Решение:**
1. Откройте "Диспетчер задач" (Ctrl+Shift+Esc)
2. Вкладка "Службы"
3. Найдите "postgresql-x64-15"
4. Если статус "Остановлена", кликните правой кнопкой → "Запустить"

Или через PowerShell (от администратора):
```powershell
net start postgresql-x64-15
```

### Проблема 2: "Port 8080 already in use"

**Причина:** Другое приложение использует порт 8080

**Решение 1:** Остановите процесс на порту 8080
```powershell
netstat -ano | findstr :8080
taskkill /PID <номер_процесса> /F
```

**Решение 2:** Измените порт в application.properties
```properties
server.port=8081
```

### Проблема 3: "Cannot resolve symbol 'lombok'"

**Причина:** Lombok plugin не установлен

**Решение:**
1. File → Settings → Plugins
2. Найдите "Lombok"
3. Install → Restart IntelliJ IDEA

### Проблема 4: База данных не создается

**Причина:** Неверный пароль или база уже существует

**Решение:**
1. Проверьте пароль в application.properties
2. Проверьте что база `online_kitaphana` создана в pgAdmin
3. Посмотрите логи в консоли - там будет точная ошибка

### Проблема 5: Open Library API не отвечает

**Причина:** Нет интернета или API недоступен

**Решение:**
- Проверьте интернет соединение
- Используйте локальный поиск: `/api/books/search`
- API может быть временно недоступен - попробуйте позже

---

## 📚 Следующие шаги

После успешного запуска попробуйте:

1. **Зарегистрируйтесь:**
   - Перейдите: http://localhost:8080/register
   - Создайте аккаунт

2. **Войдите в систему:**
   - http://localhost:8080/login

3. **Поищите книги:**
   - Используйте поиск на главной странице

4. **Добавьте книги в библиотеку:**
   - Используйте API: `POST /api/library/add/{bookId}`

5. **Изучите API:**
   - Откройте README.md
   - Протестируйте все endpoints через Postman

---

## 🎓 Полезные ссылки

- **Spring Boot Documentation:** https://spring.io/projects/spring-boot
- **PostgreSQL Documentation:** https://www.postgresql.org/docs/
- **Open Library API:** https://openlibrary.org/developers/api
- **Lombok Guide:** https://projectlombok.org/features/all

---

## 🆘 Нужна помощь?

Если что-то не работает:

1. **Проверьте логи в консоли** - там будет детальное описание ошибки
2. **Убедитесь что PostgreSQL запущен**
3. **Проверьте что база данных `online_kitaphana` создана**
4. **Проверьте пароль в application.properties**
5. **Попробуйте перезапустить приложение**

---

**Удачи! Жақсы сәттілік! 🚀📚**
