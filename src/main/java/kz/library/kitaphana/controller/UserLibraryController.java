package kz.library.kitaphana.controller;

import kz.library.kitaphana.dto.ApiResponseDto;
import kz.library.kitaphana.entity.ReadingStatus;
import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.entity.UserLibrary;
import kz.library.kitaphana.service.UserLibraryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Контроллер для работы с личной библиотекой / Жеке кітапханамен жұмыс жасайтын контроллер
 * 
 * Обрабатывает запросы:
 * - Добавление/удаление книг из библиотеки / Кітапханаға кітаптарды қосу/жою
 * - Получение книг пользователя / Пайдаланушы кітаптарын алу
 * - Управление избранным / Таңдаулыны басқару
 * - Обновление прогресса чтения / Оқу прогресін жаңарту
 * 
 * Доступ: требуется авторизация / Қатынау: авторизация қажет
 */
@RestController
@RequestMapping("/api/library")
@RequiredArgsConstructor
@Slf4j
public class UserLibraryController {

    private final UserLibraryService userLibraryService;
    private final kz.library.kitaphana.service.UserService userService;

    /**
     * Получить все книги из личной библиотеки / Жеке кітапханадан барлық кітаптарды алу
     * 
     * GET /api/library?page=0&size=20
     * 
     * @param authentication текущий пользователь
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с книгами из библиотеки
     */
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<UserLibrary>>> getUserLibrary(
            Authentication authentication,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📚 Получение библиотеки пользователя: userId={}", user.getId());

        try {
            Page<UserLibrary> library = userLibraryService.getUserBooks(user.getId(), page, size);

            return ResponseEntity.ok(ApiResponseDto.success(
                library,
                "Ваша библиотека / Сіздің кітапханаңыз"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения библиотеки: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении библиотеки"));
        }
    }

    /**
     * Добавить книгу в библиотеку / Кітапханаға кітап қосу
     * 
     * POST /api/library/add/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return добавленная запись
     */
    @PostMapping("/add/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> addBookToLibrary(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.info("➕ Добавление книги в библиотеку: userId={}, bookId={}", user.getId(), bookId);

        try {
            UserLibrary userLibrary = userLibraryService.addBookToLibrary(user.getId(), bookId);

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                "Книга добавлена в библиотеку! / Кітап кітапханаға қосылды!"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка добавления книги: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Добавить книгу из OpenLibrary API в библиотеку / OpenLibrary API-ден кітапты кітапханаға қосу
     * 
     * POST /api/library/add-from-openlibrary
     * Body: { "openLibraryId": "OL45804W", "title": "...", "author": "...", ... }
     * 
     * @param authentication текущий пользователь
     * @param bookData данные книги из OpenLibrary
     * @return добавленная запись
     */
    @PostMapping("/add-from-openlibrary")
    public ResponseEntity<ApiResponseDto<UserLibrary>> addBookFromOpenLibrary(
            Authentication authentication,
            @RequestBody java.util.Map<String, Object> bookData) {
        
        User sessionUser = (User) authentication.getPrincipal();
        // Перезагружаем пользователя из базы данных для получения ID
        User user = userService.getUserByEmail(sessionUser.getEmail()).orElse(null);
        
        if (user == null) {
            log.error("❌ Пользователь не найден: {}", sessionUser.getEmail());
            return ResponseEntity.status(401)
                    .body(ApiResponseDto.error("Пользователь не найден"));
        }
        
        log.info("➕ Добавление книги из OpenLibrary: userId={}", user.getId());

        try {
            userLibraryService.addBookFromOpenLibrary(user.getId(), bookData);

            return ResponseEntity.ok(ApiResponseDto.success(
                null,
                "Книга добавлена в избранное! / Кітап таңдаулыға қосылды!"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка добавления книги: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        } catch (Exception e) {
            log.error("❌ Непредвиденная ошибка: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponseDto.error("Ошибка при добавлении книги / Кітапты қосу кезінде қате"));
        }
    }

    /**
     * Удалить книгу из библиотеки / Кітапханадан кітапты жою
     * 
     * DELETE /api/library/remove/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return ответ об успешном удалении
     */
    @DeleteMapping("/remove/{bookId}")
    public ResponseEntity<ApiResponseDto<Void>> removeBookFromLibrary(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.info("🗑️ Удаление книги из библиотеки: userId={}, bookId={}", user.getId(), bookId);

        try {
            userLibraryService.removeBookFromLibrary(user.getId(), bookId);

            return ResponseEntity.ok(ApiResponseDto.success(
                "Книга удалена из библиотеки / Кітап кітапханадан жойылды"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка удаления книги: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Получить избранные книги / Таңдаулы кітаптарды алу
     * 
     * GET /api/library/favorites
     * 
     * @param authentication текущий пользователь
     * @return список избранных книг
     */
    @GetMapping("/favorites")
    public ResponseEntity<ApiResponseDto<List<UserLibrary>>> getFavoriteBooks(
            Authentication authentication) {
        
        User user = (User) authentication.getPrincipal();
        log.info("⭐ Получение избранных книг: userId={}", user.getId());

        try {
            List<UserLibrary> favorites = userLibraryService.getFavoriteBooks(user.getId());

            return ResponseEntity.ok(ApiResponseDto.success(
                favorites,
                "Избранные книги / Таңдаулы кітаптар"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения избранных: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении избранных"));
        }
    }

    /**
     * Переключить статус избранного / Таңдаулы мәртебесін ауыстыру
     * 
     * PUT /api/library/favorite/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return обновленная запись
     */
    @PutMapping("/favorite/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> toggleFavorite(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.info("⭐ Переключение избранного: userId={}, bookId={}", user.getId(), bookId);

        try {
            UserLibrary userLibrary = userLibraryService.toggleFavorite(user.getId(), bookId);

            String message = userLibrary.getIsFavorite() 
                ? "Добавлено в избранное / Таңдаулыға қосылды"
                : "Удалено из избранного / Таңдаулыдан жойылды";

            return ResponseEntity.ok(ApiResponseDto.success(userLibrary, message));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка переключения избранного: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Получить книги по статусу чтения / Оқу мәртебесі бойынша кітаптарды алу
     * 
     * GET /api/library/status/{status}?page=0&size=20
     * 
     * @param authentication текущий пользователь
     * @param status статус чтения (WANT_TO_READ, READING, FINISHED, ABANDONED)
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с книгами
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponseDto<Page<UserLibrary>>> getBooksByStatus(
            Authentication authentication,
            @PathVariable ReadingStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📖 Получение книг со статусом {}: userId={}", status, user.getId());

        try {
            Page<UserLibrary> books = userLibraryService.getBooksByStatus(
                user.getId(), status, page, size
            );

            return ResponseEntity.ok(ApiResponseDto.success(books));

        } catch (Exception e) {
            log.error("❌ Ошибка получения книг: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Обновить прогресс чтения / Оқу прогресін жаңарту
     * 
     * PUT /api/library/progress/{bookId}?page=150
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @param page текущая страница
     * @return обновленная запись
     */
    @PutMapping("/progress/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> updateProgress(
            Authentication authentication,
            @PathVariable Long bookId,
            @RequestParam int page) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📊 Обновление прогресса: userId={}, bookId={}, page={}", 
                user.getId(), bookId, page);

        try {
            UserLibrary userLibrary = userLibraryService.updateReadingProgress(
                user.getId(), bookId, page
            );

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                String.format("Прогресс обновлен: %d%% / Прогресс жаңартылды: %d%%", 
                    userLibrary.getReadingProgress(), userLibrary.getReadingProgress())
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка обновления прогресса: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Начать чтение книги / Кітапты оқуды бастау
     * 
     * POST /api/library/start-reading/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return обновленная запись
     */
    @PostMapping("/start-reading/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> startReading(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📖 Начало чтения: userId={}, bookId={}", user.getId(), bookId);

        try {
            UserLibrary userLibrary = userLibraryService.startReading(user.getId(), bookId);

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                "Приятного чтения! / Жақсы оқыңыз!"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка начала чтения: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Завершить чтение книги / Кітапты оқуды аяқтау
     * 
     * POST /api/library/finish-reading/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return обновленная запись
     */
    @PostMapping("/finish-reading/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> finishReading(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.info("✅ Завершение чтения: userId={}, bookId={}", user.getId(), bookId);

        try {
            UserLibrary userLibrary = userLibraryService.finishReading(user.getId(), bookId);

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                "Поздравляем с прочтением книги! / Кітапты оқып бітіргеніңізбен құттықтаймыз!"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка завершения чтения: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Обновить заметки о книге / Кітап туралы жазбаны жаңарту
     * 
     * PUT /api/library/notes/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @param notes текст заметок
     * @return обновленная запись
     */
    @PutMapping("/notes/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> updateNotes(
            Authentication authentication,
            @PathVariable Long bookId,
            @RequestBody String notes) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📝 Обновление заметок: userId={}, bookId={}", user.getId(), bookId);

        try {
            UserLibrary userLibrary = userLibraryService.updateNotes(user.getId(), bookId, notes);

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                "Заметки обновлены / Жазбалар жаңартылды"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка обновления заметок: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Обновить личную оценку книги / Кітапқа жеке баға қою
     * 
     * PUT /api/library/rating/{bookId}?rating=5
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @param rating оценка (1-5)
     * @return обновленная запись
     */
    @PutMapping("/rating/{bookId}")
    public ResponseEntity<ApiResponseDto<UserLibrary>> updateRating(
            Authentication authentication,
            @PathVariable Long bookId,
            @RequestParam int rating) {
        
        User user = (User) authentication.getPrincipal();
        log.info("⭐ Обновление оценки: userId={}, bookId={}, rating={}", 
                user.getId(), bookId, rating);

        try {
            UserLibrary userLibrary = userLibraryService.updateRating(user.getId(), bookId, rating);

            return ResponseEntity.ok(ApiResponseDto.success(
                userLibrary,
                "Спасибо за оценку! / Бағаңыз үшін рахмет!"
            ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка обновления оценки: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Поиск в личной библиотеке / Жеке кітапханада іздеу
     * 
     * GET /api/library/search?query=Java&page=0&size=20
     * 
     * @param authentication текущий пользователь
     * @param query поисковый запрос
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с результатами
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDto<Page<UserLibrary>>> searchInLibrary(
            Authentication authentication,
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        User user = (User) authentication.getPrincipal();
        log.info("🔍 Поиск в библиотеке: userId={}, query='{}'", user.getId(), query);

        try {
            Page<UserLibrary> results = userLibraryService.searchInLibrary(
                user.getId(), query, page, size
            );

            return ResponseEntity.ok(ApiResponseDto.success(results));

        } catch (Exception e) {
            log.error("❌ Ошибка поиска: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при поиске"));
        }
    }

    /**
     * Получить статистику библиотеки / Кітапхана статистикасын алу
     * 
     * GET /api/library/statistics
     * 
     * @param authentication текущий пользователь
     * @return статистика библиотеки
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponseDto<UserLibraryService.LibraryStatistics>> getStatistics(
            Authentication authentication) {
        
        User user = (User) authentication.getPrincipal();
        log.info("📊 Получение статистики библиотеки: userId={}", user.getId());

        try {
            UserLibraryService.LibraryStatistics stats = 
                userLibraryService.getLibraryStatistics(user.getId());

            return ResponseEntity.ok(ApiResponseDto.success(
                stats,
                "Статистика вашей библиотеки / Кітапхана статистикаңыз"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения статистики: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении статистики"));
        }
    }

    /**
     * Проверить есть ли книга в библиотеке / Кітапханада кітап бар ма тексеру
     * 
     * GET /api/library/check/{bookId}
     * 
     * @param authentication текущий пользователь
     * @param bookId ID книги
     * @return true если книга есть в библиотеке
     */
    @GetMapping("/check/{bookId}")
    public ResponseEntity<ApiResponseDto<Boolean>> checkBookInLibrary(
            Authentication authentication,
            @PathVariable Long bookId) {
        
        User user = (User) authentication.getPrincipal();
        log.debug("🔍 Проверка наличия книги: userId={}, bookId={}", user.getId(), bookId);

        try {
            boolean inLibrary = userLibraryService.isBookInLibrary(user.getId(), bookId);

            return ResponseEntity.ok(ApiResponseDto.success(inLibrary));

        } catch (Exception e) {
            log.error("❌ Ошибка проверки: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при проверке"));
        }
    }
}
