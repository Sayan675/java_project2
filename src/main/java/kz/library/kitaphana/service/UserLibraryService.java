package kz.library.kitaphana.service;

import kz.library.kitaphana.entity.*;
import kz.library.kitaphana.repository.UserLibraryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Сервис для работы с личной библиотекой пользователей
 * Пайдаланушылардың жеке кітапханасымен жұмыс жасайтын қызмет
 * 
 * Управляет книгами в библиотеках пользователей
 * Пайдаланушылар кітапханаларындағы кітаптарды басқарады
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserLibraryService {

    private final UserLibraryRepository userLibraryRepository;
    private final UserService userService;
    private final BookService bookService;
    private final kz.library.kitaphana.repository.BookRepository bookRepository;

    /**
     * Добавить книгу из OpenLibrary API в библиотеку / OpenLibrary API-ден кітапты кітапханаға қосу
     * 
     * @param userId ID пользователя
     * @param bookData данные книги из OpenLibrary
     * @return созданная запись
     * @throws IllegalArgumentException если книга уже в библиотеке
     */
    public UserLibrary addBookFromOpenLibrary(Long userId, java.util.Map<String, Object> bookData) {
        log.info("📚 Добавление книги из OpenLibrary в библиотеку пользователя {}", userId);

        User user = userService.getUserById(userId);
        
        // Извлекаем данные книги
        String openLibraryId = (String) bookData.get("openLibraryId");
        String title = (String) bookData.get("title");
        String author = (String) bookData.get("author");
        String description = (String) bookData.get("description");
        String coverUrl = (String) bookData.get("coverUrl");
        Integer publishYear = bookData.get("publishYear") != null ? 
            Integer.parseInt(bookData.get("publishYear").toString()) : null;
        String isbn = (String) bookData.get("isbn");

        // Проверяем, есть ли уже такая книга в базе
        Book book = bookRepository.findByOpenLibraryId(openLibraryId).orElse(null);
        
        if (book == null) {
            // Создаем новую книгу
            book = Book.builder()
                    .openLibraryId(openLibraryId)
                    .title(title)
                    .author(author != null ? author : "Неизвестный автор")
                    .description(description)
                    .coverUrl(coverUrl)
                    .publishYear(publishYear)
                    .isbn(isbn)
                    .build();
            
            book = bookRepository.save(book);
            log.info("✅ Новая книга создана: {}", book.getId());
        }

        // Проверяем, нет ли уже этой книги в библиотеке
        if (userLibraryRepository.existsByUserIdAndBookId(userId, book.getId())) {
            log.warn("⚠️ Книга уже есть в библиотеке пользователя");
            throw new IllegalArgumentException(
                "Книга уже есть в вашей библиотеке / Кітап сіздің кітапханаңызда бар"
            );
        }

        // Создаем новую запись в библиотеке (сразу в избранном)
        UserLibrary userLibrary = UserLibrary.builder()
                .user(user)
                .book(book)
                .addedAt(LocalDateTime.now())
                .isFavorite(true)  // Сразу добавляем в избранное
                .readingProgress(0)
                .currentPage(0)
                .readingStatus(ReadingStatus.WANT_TO_READ)
                .build();

        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Книга добавлена в избранное: {}", saved.getId());

        return saved;
    }

    /**
     * Добавить книгу в личную библиотеку / Жеке кітапханаға кітап қосу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return созданная запись
     * @throws IllegalArgumentException если книга уже в библиотеке
     */
    public UserLibrary addBookToLibrary(Long userId, Long bookId) {
        log.info("📚 Добавление книги {} в библиотеку пользователя {}", bookId, userId);

        User user = userService.getUserById(userId);
        Book book = bookService.getBookById(bookId);

        // Проверяем, нет ли уже этой книги в библиотеке
        if (userLibraryRepository.existsByUserIdAndBookId(userId, bookId)) {
            log.warn("⚠️ Книга уже есть в библиотеке пользователя");
            throw new IllegalArgumentException(
                "Книга уже есть в вашей библиотеке / Кітап сіздің кітапханаңызда бар"
            );
        }

        // Создаем новую запись
        UserLibrary userLibrary = UserLibrary.builder()
                .user(user)
                .book(book)
                .addedAt(LocalDateTime.now())
                .isFavorite(false)
                .readingProgress(0)
                .currentPage(0)
                .readingStatus(ReadingStatus.WANT_TO_READ)
                .build();

        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Книга добавлена в библиотеку: {}", saved.getId());

        return saved;
    }

    /**
     * Удалить книгу из библиотеки / Кітапханадан кітапты жою
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     */
    public void removeBookFromLibrary(Long userId, Long bookId) {
        log.info("🗑️ Удаление книги {} из библиотеки пользователя {}", bookId, userId);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibraryRepository.delete(userLibrary);

        log.info("✅ Книга удалена из библиотеки");
    }

    /**
     * Получить все книги пользователя / Пайдаланушының барлық кітаптарын алу
     * 
     * @param userId ID пользователя
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с книгами
     */
    public Page<UserLibrary> getUserBooks(Long userId, int page, int size) {
        log.debug("📚 Получение книг пользователя: userId={}, page={}, size={}", userId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("addedAt").descending());
        return userLibraryRepository.findByUserId(userId, pageable);
    }

    /**
     * Получить избранные книги / Таңдаулы кітаптарды алу
     * 
     * @param userId ID пользователя
     * @return список избранных книг
     */
    public List<UserLibrary> getFavoriteBooks(Long userId) {
        log.debug("⭐ Получение избранных книг пользователя: {}", userId);

        User user = userService.getUserById(userId);
        return userLibraryRepository.findByUserAndIsFavoriteTrue(user);
    }

    /**
     * Получить книги по статусу чтения / Оқу мәртебесі бойынша кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param status статус чтения
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с книгами
     */
    public Page<UserLibrary> getBooksByStatus(Long userId, ReadingStatus status, int page, int size) {
        log.debug("📖 Получение книг со статусом {}: userId={}", status, userId);

        Sort sort = Sort.by(Sort.Order.desc("lastReadAt").nullsLast());
        Pageable pageable = PageRequest.of(page, size, sort);
        return userLibraryRepository.findByUserIdAndReadingStatus(userId, status, pageable);
    }

    /**
     * Переключить статус избранного / Таңдаулы мәртебесін ауыстыру
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return обновленная запись
     */
    public UserLibrary toggleFavorite(Long userId, Long bookId) {
        log.info("⭐ Переключение избранного: userId={}, bookId={}", userId, bookId);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibrary.toggleFavorite();
        
        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Статус избранного изменен: {}", saved.getIsFavorite());

        return saved;
    }

    /**
     * Обновить прогресс чтения / Оқу прогресін жаңарту
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param currentPage текущая страница
     * @return обновленная запись
     */
    public UserLibrary updateReadingProgress(Long userId, Long bookId, int currentPage) {
        log.info("📊 Обновление прогресса: userId={}, bookId={}, page={}", userId, bookId, currentPage);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        Book book = userLibrary.getBook();

        // Обновляем прогресс
        int totalPages = book.getPageCount() != null ? book.getPageCount() : 0;
        userLibrary.updateProgress(currentPage, totalPages);

        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Прогресс обновлен: {}%", saved.getReadingProgress());

        return saved;
    }

    /**
     * Начать чтение книги / Кітапты оқуды бастау
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return обновленная запись
     */
    public UserLibrary startReading(Long userId, Long bookId) {
        log.info("📖 Начало чтения: userId={}, bookId={}", userId, bookId);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibrary.startReading();

        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Чтение начато");

        return saved;
    }

    /**
     * Завершить чтение книги / Кітапты оқуды аяқтау
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return обновленная запись
     */
    public UserLibrary finishReading(Long userId, Long bookId) {
        log.info("✅ Завершение чтения: userId={}, bookId={}", userId, bookId);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibrary.finishReading();

        UserLibrary saved = userLibraryRepository.save(userLibrary);
        log.info("✅ Чтение завершено");

        return saved;
    }

    /**
     * Обновить заметки о книге / Кітап туралы жазбаны жаңарту
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param notes заметки
     * @return обновленная запись
     */
    public UserLibrary updateNotes(Long userId, Long bookId, String notes) {
        log.info("📝 Обновление заметок: userId={}, bookId={}", userId, bookId);

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibrary.setUserNotes(notes);

        return userLibraryRepository.save(userLibrary);
    }

    /**
     * Обновить личную оценку / Жеке бағаны жаңарту
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param rating оценка (1-5)
     * @return обновленная запись
     */
    public UserLibrary updateRating(Long userId, Long bookId, int rating) {
        log.info("⭐ Обновление оценки: userId={}, bookId={}, rating={}", userId, bookId, rating);

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                "Оценка должна быть от 1 до 5 / Баға 1-ден 5-ке дейін болуы керек"
            );
        }

        UserLibrary userLibrary = getUserLibraryEntry(userId, bookId);
        userLibrary.setUserRating(rating);

        return userLibraryRepository.save(userLibrary);
    }

    /**
     * Получить недавно добавленные книги / Жақында қосылған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param limit количество книг
     * @return список книг
     */
    public List<UserLibrary> getRecentlyAdded(Long userId, int limit) {
        log.debug("🆕 Получение недавно добавленных книг: userId={}, limit={}", userId, limit);
        return userLibraryRepository.findRecentlyAdded(userId, PageRequest.of(0, limit));
    }

    /**
     * Получить недавно читаемые книги / Жақында оқылған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param limit количество книг
     * @return список книг
     */
    public List<UserLibrary> getRecentlyRead(Long userId, int limit) {
        log.debug("📖 Получение недавно читаемых книг: userId={}, limit={}", userId, limit);
        return userLibraryRepository.findRecentlyRead(userId, PageRequest.of(0, limit));
    }

    /**
     * Поиск в библиотеке пользователя / Пайдаланушы кітапханасында іздеу
     * 
     * @param userId ID пользователя
     * @param searchTerm поисковый запрос
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с результатами
     */
    public Page<UserLibrary> searchInLibrary(Long userId, String searchTerm, int page, int size) {
        log.debug("🔍 Поиск в библиотеке: userId={}, query={}", userId, searchTerm);

        Pageable pageable = PageRequest.of(page, size);
        return userLibraryRepository.searchInUserLibrary(userId, searchTerm, pageable);
    }

    /**
     * Получить статистику библиотеки / Кітапхана статистикасын алу
     * 
     * @param userId ID пользователя
     * @return статистика
     */
    public LibraryStatistics getLibraryStatistics(Long userId) {
        log.debug("📊 Получение статистики библиотеки: userId={}", userId);

        long totalBooks = userLibraryRepository.countByUserId(userId);
        long favoriteBooks = userLibraryRepository.countByUserIdAndIsFavoriteTrue(userId);
        long wantToRead = userLibraryRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.WANT_TO_READ);
        long reading = userLibraryRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.READING);
        long finished = userLibraryRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.FINISHED);
        long abandoned = userLibraryRepository.countByUserIdAndReadingStatus(userId, ReadingStatus.ABANDONED);

        return new LibraryStatistics(totalBooks, favoriteBooks, wantToRead, reading, finished, abandoned);
    }

    /**
     * Проверить есть ли книга в библиотеке / Кітапханада кітап бар ма тексеру
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return true если книга есть
     */
    public boolean isBookInLibrary(Long userId, Long bookId) {
        return userLibraryRepository.existsByUserIdAndBookId(userId, bookId);
    }

    /**
     * Получить запись из библиотеки / Кітапханадан жазбаны алу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return запись библиотеки
     * @throws IllegalArgumentException если запись не найдена
     */
    private UserLibrary getUserLibraryEntry(Long userId, Long bookId) {
        return userLibraryRepository.findByUserIdAndBookId(userId, bookId)
                .orElseThrow(() -> {
                    log.error("❌ Книга не найдена в библиотеке: userId={}, bookId={}", userId, bookId);
                    return new IllegalArgumentException(
                        "Книга не найдена в библиотеке / Кітап кітапханада табылмады"
                    );
                });
    }

    /**
     * Вложенный класс для статистики библиотеки
     * Кітапхана статистикасы үшін ішкі класс
     */
    public static class LibraryStatistics {
        public final long totalBooks;
        public final long favoriteBooks;
        public final long wantToRead;
        public final long reading;
        public final long finished;
        public final long abandoned;

        public LibraryStatistics(long totalBooks, long favoriteBooks, long wantToRead, 
                                long reading, long finished, long abandoned) {
            this.totalBooks = totalBooks;
            this.favoriteBooks = favoriteBooks;
            this.wantToRead = wantToRead;
            this.reading = reading;
            this.finished = finished;
            this.abandoned = abandoned;
        }
    }
}
