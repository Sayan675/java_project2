package kz.library.kitaphana.service;

import kz.library.kitaphana.dto.BookDto;
import kz.library.kitaphana.dto.BookSearchRequestDto;
import kz.library.kitaphana.entity.Book;
import kz.library.kitaphana.external.OpenLibraryService;
import kz.library.kitaphana.repository.BookRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Сервис для работы с книгами / Кітаптармен жұмыс жасайтын қызмет
 * 
 * Содержит бизнес-логику для поиска, добавления и управления книгами
 * Кітаптарды іздеу, қосу және басқару үшін бизнес-логиканы қамтиды
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class BookService {

    private final BookRepository bookRepository;
    private final OpenLibraryService openLibraryService;

    /**
     * Поиск книг в Open Library API / Open Library API-де кітаптарды іздеу
     * 
     * @param query поисковый запрос
     * @param limit максимальное количество результатов
     * @return список найденных книг из API
     */
    public List<BookDto> searchBooksFromOpenLibrary(String query, int limit) {
        log.info("🔍 Поиск книг в Open Library: query='{}', limit={}", query, limit);
        return openLibraryService.searchBooks(query, limit);
    }

    /**
     * Получить детали книги из Open Library / Open Library-ден кітап деректерін алу
     * 
     * @param workId идентификатор книги в Open Library
     * @return детальная информация о книге
     */
    public BookDto getBookDetailsFromOpenLibrary(String workId) {
        log.info("📖 Получение деталей книги из Open Library: {}", workId);
        return openLibraryService.getBookDetails(workId);
    }

    /**
     * Поиск книг в локальной базе данных / Жергілікті дерекқорда кітаптарды іздеу
     * 
     * @param searchRequest параметры поиска
     * @return страница с результатами поиска
     */
    public Page<Book> searchBooksInDatabase(BookSearchRequestDto searchRequest) {
        log.info("🔍 Поиск книг в БД: {}", searchRequest);

        Pageable pageable = createPageable(searchRequest);

        // Если все параметры пустые, вернуть все книги
        if (searchRequest.isEmpty()) {
            return bookRepository.findByAvailable(true, pageable);
        }

        // Если есть общий поисковый запрос, используем полнотекстовый поиск
        if (searchRequest.getQuery() != null && !searchRequest.getQuery().isEmpty()) {
            return bookRepository.searchBooks(searchRequest.getQuery(), pageable);
        }

        // Иначе используем расширенный поиск по критериям
        return bookRepository.advancedSearch(
            searchRequest.getTitle(),
            searchRequest.getAuthor(),
            searchRequest.getCategory(),
            searchRequest.getLanguage(),
            pageable
        );
    }

    /**
     * Найти книгу по ID / ID бойынша кітапты табу
     * 
     * @param id идентификатор книги
     * @return книга
     * @throws IllegalArgumentException если книга не найдена
     */
    public Book getBookById(Long id) {
        log.debug("🔍 Поиск книги по ID: {}", id);
        
        return bookRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Книга не найдена с ID: {}", id);
                    return new IllegalArgumentException(
                        "Книга не найдена / Кітап табылмады: " + id
                    );
                });
    }

    /**
     * Найти книгу по Open Library ID / Open Library ID бойынша кітапты табу
     * 
     * @param openLibraryId идентификатор из Open Library
     * @return Optional с книгой
     */
    public Optional<Book> getBookByOpenLibraryId(String openLibraryId) {
        log.debug("🔍 Поиск книги по Open Library ID: {}", openLibraryId);
        return bookRepository.findByOpenLibraryId(openLibraryId);
    }

    /**
     * Сохранить книгу в базу данных / Дерекқорға кітапты сақтау
     * 
     * @param bookDto данные книги
     * @return сохраненная книга
     */
    @CacheEvict(value = "books", allEntries = true)
    public Book saveBook(BookDto bookDto) {
        log.info("💾 Сохранение книги в БД: {}", bookDto.getTitle());

        // Проверяем, существует ли уже такая книга
        if (bookDto.getOpenLibraryId() != null) {
            Optional<Book> existing = bookRepository.findByOpenLibraryId(bookDto.getOpenLibraryId());
            if (existing.isPresent()) {
                log.info("ℹ️ Книга уже существует в БД, обновляем: {}", existing.get().getId());
                return updateBookFromDto(existing.get(), bookDto);
            }
        }

        // Создаем новую книгу
        Book book = Book.builder()
                .openLibraryId(bookDto.getOpenLibraryId())
                .title(bookDto.getTitle())
                .titleKz(bookDto.getTitleKz())
                .author(bookDto.getAuthor())
                .description(bookDto.getDescription())
                .descriptionKz(bookDto.getDescriptionKz())
                .coverUrl(bookDto.getCoverUrl())
                .publishYear(bookDto.getPublishYear())
                .isbn(bookDto.getIsbn())
                .category(bookDto.getCategory())
                .pageCount(bookDto.getPageCount())
                .language(bookDto.getLanguage() != null ? bookDto.getLanguage() : "en")
                .downloadUrl(bookDto.getDownloadUrl())
                .readOnlineUrl(bookDto.getReadOnlineUrl())
                .publisher(bookDto.getPublisher())
                .rating(bookDto.getRating() != null ? bookDto.getRating() : 0.0)
                .viewCount(0L)
                .downloadCount(0L)
                .available(true)
                .build();

        Book savedBook = bookRepository.save(book);
        log.info("✅ Книга сохранена: {} (ID: {})", savedBook.getTitle(), savedBook.getId());

        return savedBook;
    }

    /**
     * Обновить существующую книгу / Бар кітапты жаңарту
     * 
     * @param book существующая книга
     * @param bookDto новые данные
     * @return обновленная книга
     */
    private Book updateBookFromDto(Book book, BookDto bookDto) {
        if (bookDto.getTitle() != null) book.setTitle(bookDto.getTitle());
        if (bookDto.getTitleKz() != null) book.setTitleKz(bookDto.getTitleKz());
        if (bookDto.getAuthor() != null) book.setAuthor(bookDto.getAuthor());
        if (bookDto.getDescription() != null) book.setDescription(bookDto.getDescription());
        if (bookDto.getDescriptionKz() != null) book.setDescriptionKz(bookDto.getDescriptionKz());
        if (bookDto.getCoverUrl() != null) book.setCoverUrl(bookDto.getCoverUrl());
        if (bookDto.getPublishYear() != null) book.setPublishYear(bookDto.getPublishYear());
        if (bookDto.getIsbn() != null) book.setIsbn(bookDto.getIsbn());
        if (bookDto.getCategory() != null) book.setCategory(bookDto.getCategory());
        if (bookDto.getPageCount() != null) book.setPageCount(bookDto.getPageCount());
        if (bookDto.getLanguage() != null) book.setLanguage(bookDto.getLanguage());
        if (bookDto.getDownloadUrl() != null) book.setDownloadUrl(bookDto.getDownloadUrl());
        if (bookDto.getReadOnlineUrl() != null) book.setReadOnlineUrl(bookDto.getReadOnlineUrl());
        if (bookDto.getPublisher() != null) book.setPublisher(bookDto.getPublisher());

        return bookRepository.save(book);
    }

    /**
     * Получить все книги с пагинацией / Беттеумен барлық кітаптарды алу
     * 
     * @param page номер страницы
     * @param size размер страницы
     * @param sortBy поле для сортировки
     * @param sortDirection направление сортировки
     * @return страница с книгами
     */
    @Cacheable(value = "books", key = "#page + '_' + #size + '_' + #sortBy")
    public Page<Book> getAllBooks(int page, int size, String sortBy, String sortDirection) {
        log.debug("📚 Получение всех книг: page={}, size={}, sortBy={}", page, size, sortBy);

        Sort sort = sortDirection.equalsIgnoreCase("desc") 
            ? Sort.by(sortBy).descending() 
            : Sort.by(sortBy).ascending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return bookRepository.findByAvailable(true, pageable);
    }

    /**
     * Получить книги по категории / Санат бойынша кітаптарды алу
     * 
     * @param category категория
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    public Page<Book> getBooksByCategory(String category, Pageable pageable) {
        log.debug("📚 Получение книг категории: {}", category);
        return bookRepository.findByCategory(category, pageable);
    }

    /**
     * Получить топ популярных книг / Ең танымал кітаптарды алу
     * 
     * @param limit количество книг
     * @return список популярных книг
     */
    public List<Book> getTopViewedBooks(int limit) {
        log.debug("⭐ Получение топ {} популярных книг", limit);
        return bookRepository.findTopViewedBooks(PageRequest.of(0, limit));
    }

    /**
     * Получить топ скачиваемых книг / Ең көп жүктелетін кітаптарды алу
     * 
     * @param limit количество книг
     * @return список книг
     */
    public List<Book> getTopDownloadedBooks(int limit) {
        log.debug("⬇️ Получение топ {} скачиваемых книг", limit);
        return bookRepository.findTopDownloadedBooks(PageRequest.of(0, limit));
    }

    /**
     * Получить топ рейтинговых книг / Ең жоғары рейтингі бар кітаптарды алу
     * 
     * @param limit количество книг
     * @return список книг
     */
    public List<Book> getTopRatedBooks(int limit) {
        log.debug("🌟 Получение топ {} рейтинговых книг", limit);
        return bookRepository.findTopRatedBooks(PageRequest.of(0, limit));
    }

    /**
     * Получить недавно добавленные книги / Жақында қосылған кітаптарды алу
     * 
     * @param limit количество книг
     * @return список новых книг
     */
    public List<Book> getRecentBooks(int limit) {
        log.debug("🆕 Получение {} недавно добавленных книг", limit);
        return bookRepository.findRecentBooks(PageRequest.of(0, limit));
    }

    /**
     * Увеличить счетчик просмотров / Қаралым санағышын арттыру
     * 
     * @param bookId ID книги
     */
    public void incrementViewCount(Long bookId) {
        log.debug("👁️ Увеличение счетчика просмотров для книги: {}", bookId);
        
        Book book = getBookById(bookId);
        book.incrementViewCount();
        bookRepository.save(book);
    }

    /**
     * Увеличить счетчик скачиваний / Жүктеу санағышын арттыру
     * 
     * @param bookId ID книги
     */
    public void incrementDownloadCount(Long bookId) {
        log.debug("⬇️ Увеличение счетчика скачиваний для книги: {}", bookId);
        
        Book book = getBookById(bookId);
        book.incrementDownloadCount();
        bookRepository.save(book);
    }

    /**
     * Обновить книгу / Кітапты жаңарту
     * 
     * @param bookId ID книги
     * @param bookDto новые данные
     * @return обновленная книга
     */
    @CacheEvict(value = "books", allEntries = true)
    public Book updateBook(Long bookId, BookDto bookDto) {
        log.info("✏️ Обновление книги: {}", bookId);
        
        Book book = getBookById(bookId);
        return updateBookFromDto(book, bookDto);
    }

    /**
     * Удалить книгу / Кітапты жою
     * 
     * @param bookId ID книги
     */
    @CacheEvict(value = "books", allEntries = true)
    public void deleteBook(Long bookId) {
        log.info("🗑️ Удаление книги: {}", bookId);
        
        Book book = getBookById(bookId);
        bookRepository.delete(book);
        
        log.info("✅ Книга удалена: {}", bookId);
    }

    /**
     * Получить все категории / Барлық санаттарды алу
     * 
     * @return список категорий
     */
    public List<String> getAllCategories() {
        log.debug("📋 Получение списка всех категорий");
        return bookRepository.findAllCategories();
    }

    /**
     * Получить все языки книг / Кітаптардың барлық тілдерін алу
     * 
     * @return список языков
     */
    public List<String> getAllLanguages() {
        log.debug("🌐 Получение списка всех языков");
        return bookRepository.findAllLanguages();
    }

    /**
     * Получить количество книг / Кітаптар санын алу
     * 
     * @return общее количество книг
     */
    public long getTotalBooksCount() {
        return bookRepository.count();
    }

    /**
     * Получить количество книг по категории / Санат бойынша кітаптар санын алу
     * 
     * @param category категория
     * @return количество книг
     */
    public long getBookCountByCategory(String category) {
        return bookRepository.countByCategory(category);
    }

    /**
     * Создать объект Pageable из параметров запроса
     * Сұраныс параметрлерінен Pageable объектісін жасау
     * 
     * @param searchRequest параметры поиска
     * @return Pageable объект
     */
    private Pageable createPageable(BookSearchRequestDto searchRequest) {
        Sort sort = searchRequest.getSortDirection().equalsIgnoreCase("desc")
            ? Sort.by(searchRequest.getSortBy()).descending()
            : Sort.by(searchRequest.getSortBy()).ascending();

        return PageRequest.of(
            searchRequest.getPage(),
            searchRequest.getSize(),
            sort
        );
    }

    /**
     * Конвертировать Book в BookDto / Book-ті BookDto-ға түрлендіру
     * 
     * @param book книга
     * @return DTO книги
     */
    public BookDto convertToDto(Book book) {
        return BookDto.builder()
                .id(book.getId())
                .openLibraryId(book.getOpenLibraryId())
                .title(book.getTitle())
                .titleKz(book.getTitleKz())
                .author(book.getAuthor())
                .description(book.getDescription())
                .descriptionKz(book.getDescriptionKz())
                .coverUrl(book.getCoverUrl())
                .publishYear(book.getPublishYear())
                .isbn(book.getIsbn())
                .category(book.getCategory())
                .pageCount(book.getPageCount())
                .language(book.getLanguage())
                .downloadUrl(book.getDownloadUrl())
                .readOnlineUrl(book.getReadOnlineUrl())
                .publisher(book.getPublisher())
                .rating(book.getRating())
                .viewCount(book.getViewCount())
                .downloadCount(book.getDownloadCount())
                .available(book.getAvailable())
                .createdAt(book.getCreatedAt())
                .build();
    }
}
