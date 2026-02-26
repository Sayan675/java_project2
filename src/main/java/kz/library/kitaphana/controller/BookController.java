package kz.library.kitaphana.controller;

import kz.library.kitaphana.dto.ApiResponseDto;
import kz.library.kitaphana.dto.BookDto;
import kz.library.kitaphana.dto.BookSearchRequestDto;
import kz.library.kitaphana.entity.Book;
import kz.library.kitaphana.service.BookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Контроллер для работы с книгами / Кітаптармен жұмыс жасайтын контроллер
 * 
 * Обрабатывает запросы:
 * - Поиск книг / Кітаптарды іздеу
 * - Получение информации о книге / Кітап туралы ақпарат алу
 * - Популярные, новые, рейтинговые книги / Танымал, жаңа, рейтингілі кітаптар
 * - Категории / Санаттар
 * 
 * Доступ: публичный (не требуется авторизация)
 * Қатынау: ашық (авторизация қажет емес)
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
@Slf4j
public class BookController {

    private final BookService bookService;

    /**
     * Поиск книг в Open Library API / Open Library API-де кітаптарды іздеу
     * 
     * GET /api/books/search/external?query=Tolstoy&limit=10
     * 
     * @param query поисковый запрос
     * @param limit максимальное количество результатов (по умолчанию 20)
     * @return список найденных книг из Open Library
     */
    @GetMapping("/search/external")
    public ResponseEntity<ApiResponseDto<List<BookDto>>> searchBooksExternal(
            @RequestParam String query,
            @RequestParam(defaultValue = "20") int limit) {
        
        log.info("🔍 Внешний поиск книг: query='{}', limit={}", query, limit);

        try {
            List<BookDto> books = bookService.searchBooksFromOpenLibrary(query, limit);

            return ResponseEntity.ok(ApiResponseDto.success(
                books,
                String.format("Найдено %d книг / %d кітап табылды", books.size(), books.size())
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка поиска книг: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(
                        "Ошибка при поиске книг / Кітаптарды іздеуде қате: " + e.getMessage()
                    ));
        }
    }

    /**
     * Поиск книг в локальной базе данных / Жергілікті дерекқорда кітаптарды іздеу
     * 
     * GET /api/books/search?query=Java&page=0&size=20
     * 
     * @param query поисковый запрос
     * @param author фильтр по автору
     * @param category фильтр по категории
     * @param language фильтр по языку
     * @param page номер страницы (по умолчанию 0)
     * @param size размер страницы (по умолчанию 20)
     * @param sortBy поле для сортировки (по умолчанию "title")
     * @param sortDirection направление (asc/desc)
     * @return страница с результатами поиска
     */
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDto<Page<BookDto>>> searchBooks(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String language,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        log.info("🔍 Поиск книг в БД: query='{}', author='{}', category='{}', page={}", 
                query, author, category, page);

        try {
            BookSearchRequestDto searchRequest = BookSearchRequestDto.builder()
                    .query(query)
                    .author(author)
                    .category(category)
                    .language(language)
                    .page(page)
                    .size(size)
                    .sortBy(sortBy)
                    .sortDirection(sortDirection)
                    .build();

            Page<Book> booksPage = bookService.searchBooksInDatabase(searchRequest);
            
            // Конвертируем в DTO
            Page<BookDto> dtoPage = booksPage.map(bookService::convertToDto);

            return ResponseEntity.ok(ApiResponseDto.success(
                dtoPage,
                String.format("Найдено %d книг / %d кітап табылды", dtoPage.getTotalElements(), dtoPage.getTotalElements())
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка поиска книг: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(
                        "Ошибка при поиске книг / Кітаптарды іздеуде қате"
                    ));
        }
    }

    /**
     * Получить детали книги / Кітап деректерін алу
     * 
     * GET /api/books/{id}
     * 
     * @param id идентификатор книги
     * @return информация о книге
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDto<BookDto>> getBookById(@PathVariable Long id) {
        log.info("📖 Получение книги: id={}", id);

        try {
            Book book = bookService.getBookById(id);
            
            // Увеличиваем счетчик просмотров
            bookService.incrementViewCount(id);

            BookDto bookDto = bookService.convertToDto(book);

            return ResponseEntity.ok(ApiResponseDto.success(bookDto));

        } catch (IllegalArgumentException e) {
            log.error("❌ Книга не найдена: {}", id);
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * Получить детали книги из Open Library / Open Library-ден кітап деректерін алу
     * 
     * GET /api/books/external/{workId}
     * 
     * @param workId идентификатор книги в Open Library
     * @return детальная информация о книге
     */
    @GetMapping("/external/{workId}")
    public ResponseEntity<ApiResponseDto<BookDto>> getBookFromOpenLibrary(@PathVariable String workId) {
        log.info("📖 Получение книги из Open Library: workId={}", workId);

        try {
            BookDto bookDto = bookService.getBookDetailsFromOpenLibrary(workId);

            if (bookDto == null) {
                return ResponseEntity.notFound().build();
            }

            return ResponseEntity.ok(ApiResponseDto.success(bookDto));

        } catch (Exception e) {
            log.error("❌ Ошибка получения книги: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(
                        "Ошибка при получении книги / Кітапты алуда қате"
                    ));
        }
    }

    /**
     * Получить все книги с пагинацией / Беттеумен барлық кітаптарды алу
     * 
     * GET /api/books?page=0&size=20&sortBy=title&sortDirection=asc
     * 
     * @param page номер страницы
     * @param size размер страницы
     * @param sortBy поле для сортировки
     * @param sortDirection направление сортировки
     * @return страница с книгами
     */
    @GetMapping
    public ResponseEntity<ApiResponseDto<Page<BookDto>>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "title") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDirection) {
        
        log.debug("📚 Получение всех книг: page={}, size={}", page, size);

        try {
            Page<Book> booksPage = bookService.getAllBooks(page, size, sortBy, sortDirection);
            Page<BookDto> dtoPage = booksPage.map(bookService::convertToDto);

            return ResponseEntity.ok(ApiResponseDto.success(dtoPage));

        } catch (Exception e) {
            log.error("❌ Ошибка получения книг: {}", e.getMessage(), e);
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Получить популярные книги / Танымал кітаптарды алу
     * 
     * GET /api/books/popular?limit=10
     * 
     * @param limit количество книг (по умолчанию 10)
     * @return список популярных книг
     */
    @GetMapping("/popular")
    public ResponseEntity<ApiResponseDto<List<BookDto>>> getPopularBooks(
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("⭐ Получение популярных книг: limit={}", limit);

        try {
            List<Book> books = bookService.getTopViewedBooks(limit);
            List<BookDto> bookDtos = books.stream()
                    .map(bookService::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponseDto.success(
                bookDtos,
                "Популярные книги / Танымал кітаптар"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения популярных книг: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Получить новые книги / Жаңа кітаптарды алу
     * 
     * GET /api/books/recent?limit=10
     * 
     * @param limit количество книг
     * @return список новых книг
     */
    @GetMapping("/recent")
    public ResponseEntity<ApiResponseDto<List<BookDto>>> getRecentBooks(
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("🆕 Получение новых книг: limit={}", limit);

        try {
            List<Book> books = bookService.getRecentBooks(limit);
            List<BookDto> bookDtos = books.stream()
                    .map(bookService::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponseDto.success(
                bookDtos,
                "Новые книги / Жаңа кітаптар"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения новых книг: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Получить топ рейтинговые книги / Ең жоғары рейтингілі кітаптарды алу
     * 
     * GET /api/books/top-rated?limit=10
     * 
     * @param limit количество книг
     * @return список рейтинговых книг
     */
    @GetMapping("/top-rated")
    public ResponseEntity<ApiResponseDto<List<BookDto>>> getTopRatedBooks(
            @RequestParam(defaultValue = "10") int limit) {
        
        log.debug("🌟 Получение рейтинговых книг: limit={}", limit);

        try {
            List<Book> books = bookService.getTopRatedBooks(limit);
            List<BookDto> bookDtos = books.stream()
                    .map(bookService::convertToDto)
                    .collect(Collectors.toList());

            return ResponseEntity.ok(ApiResponseDto.success(
                bookDtos,
                "Топ рейтинговые книги / Ең жоғары рейтингілі кітаптар"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения рейтинговых книг: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Получить книги по категории / Санат бойынша кітаптарды алу
     * 
     * GET /api/books/category/{category}?page=0&size=20
     * 
     * @param category категория
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с книгами категории
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponseDto<Page<BookDto>>> getBooksByCategory(
            @PathVariable String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        
        log.debug("📚 Получение книг категории '{}': page={}, size={}", category, page, size);

        try {
            Page<Book> booksPage = bookService.getBooksByCategory(
                category, 
                org.springframework.data.domain.PageRequest.of(page, size)
            );
            
            Page<BookDto> dtoPage = booksPage.map(bookService::convertToDto);

            return ResponseEntity.ok(ApiResponseDto.success(
                dtoPage,
                String.format("Книги категории '%s' / '%s' санатындағы кітаптар", category, category)
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения книг категории: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении книг"));
        }
    }

    /**
     * Получить все категории / Барлық санаттарды алу
     * 
     * GET /api/books/categories
     * 
     * @return список всех категорий
     */
    @GetMapping("/categories")
    public ResponseEntity<ApiResponseDto<List<String>>> getAllCategories() {
        log.debug("📋 Получение всех категорий");

        try {
            List<String> categories = bookService.getAllCategories();

            return ResponseEntity.ok(ApiResponseDto.success(
                categories,
                "Список категорий / Санаттар тізімі"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения категорий: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении категорий"));
        }
    }

    /**
     * Получить все языки книг / Кітаптардың барлық тілдерін алу
     * 
     * GET /api/books/languages
     * 
     * @return список языков
     */
    @GetMapping("/languages")
    public ResponseEntity<ApiResponseDto<List<String>>> getAllLanguages() {
        log.debug("🌐 Получение всех языков");

        try {
            List<String> languages = bookService.getAllLanguages();

            return ResponseEntity.ok(ApiResponseDto.success(
                languages,
                "Список языков / Тілдер тізімі"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения языков: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении языков"));
        }
    }

    /**
     * Получить общую статистику книг / Кітаптардың жалпы статистикасын алу
     * 
     * GET /api/books/statistics
     * 
     * @return статистика
     */
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponseDto<BookStatistics>> getBookStatistics() {
        log.debug("📊 Получение статистики книг");

        try {
            long totalBooks = bookService.getTotalBooksCount();
            List<String> categories = bookService.getAllCategories();
            List<String> languages = bookService.getAllLanguages();

            BookStatistics stats = new BookStatistics(
                totalBooks,
                categories.size(),
                languages.size()
            );

            return ResponseEntity.ok(ApiResponseDto.success(
                stats,
                "Статистика книг / Кітаптар статистикасы"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка получения статистики: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error("Ошибка при получении статистики"));
        }
    }

    /**
     * Вложенный класс для статистики книг
     */
    public static class BookStatistics {
        public final long totalBooks;
        public final int totalCategories;
        public final int totalLanguages;

        public BookStatistics(long totalBooks, int totalCategories, int totalLanguages) {
            this.totalBooks = totalBooks;
            this.totalCategories = totalCategories;
            this.totalLanguages = totalLanguages;
        }
    }
}
