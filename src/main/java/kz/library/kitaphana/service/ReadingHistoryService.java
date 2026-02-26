package kz.library.kitaphana.service;

import kz.library.kitaphana.entity.Book;
import kz.library.kitaphana.entity.ReadingHistory;
import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.repository.ReadingHistoryRepository;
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
 * Сервис для работы с историей чтения / Оқу тарихымен жұмыс жасайтын қызмет
 * 
 * Управляет записями истории чтения и статистикой
 * Оқу тарихы жазбалары мен статистиканы басқарады
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReadingHistoryService {

    private final ReadingHistoryRepository readingHistoryRepository;
    private final UserService userService;
    private final BookService bookService;

    /**
     * Начать чтение книги / Кітапты оқуды бастау
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return созданная запись истории
     */
    public ReadingHistory startReading(Long userId, Long bookId) {
        log.info("📖 Начало чтения: userId={}, bookId={}", userId, bookId);

        User user = userService.getUserById(userId);
        Book book = bookService.getBookById(bookId);

        // Создаем новую запись истории
        ReadingHistory history = ReadingHistory.builder()
                .user(user)
                .book(book)
                .startedAt(LocalDateTime.now())
                .pagesRead(0)
                .readingTimeMinutes(0L)
                .completed(false)
                .build();

        ReadingHistory saved = readingHistoryRepository.save(history);
        log.info("✅ Запись истории создана: {}", saved.getId());

        return saved;
    }

    /**
     * Завершить чтение книги / Кітапты оқуды аяқтау
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return обновленная запись
     */
    public ReadingHistory finishReading(Long userId, Long bookId) {
        log.info("✅ Завершение чтения: userId={}, bookId={}", userId, bookId);

        ReadingHistory history = getLatestReadingHistory(userId, bookId);
        history.finishReading();

        ReadingHistory saved = readingHistoryRepository.save(history);
        log.info("✅ Чтение завершено: {}", saved.getId());

        return saved;
    }

    /**
     * Обновить количество прочитанных страниц / Оқылған беттер санын жаңарту
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param pagesRead количество прочитанных страниц
     * @return обновленная запись
     */
    public ReadingHistory updatePagesRead(Long userId, Long bookId, int pagesRead) {
        log.info("📊 Обновление прочитанных страниц: userId={}, bookId={}, pages={}", 
                userId, bookId, pagesRead);

        ReadingHistory history = getLatestReadingHistory(userId, bookId);
        history.setPagesRead(pagesRead);

        return readingHistoryRepository.save(history);
    }

    /**
     * Добавить оценку книги / Кітапқа баға қосу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param rating оценка (1-5)
     * @return обновленная запись
     */
    public ReadingHistory addRating(Long userId, Long bookId, int rating) {
        log.info("⭐ Добавление оценки: userId={}, bookId={}, rating={}", userId, bookId, rating);

        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException(
                "Оценка должна быть от 1 до 5 / Баға 1-ден 5-ке дейін болуы керек"
            );
        }

        ReadingHistory history = getLatestReadingHistory(userId, bookId);
        history.setRating(rating);

        return readingHistoryRepository.save(history);
    }

    /**
     * Добавить отзыв о книге / Кітап туралы пікір қосу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @param review текст отзыва
     * @return обновленная запись
     */
    public ReadingHistory addReview(Long userId, Long bookId, String review) {
        log.info("📝 Добавление отзыва: userId={}, bookId={}", userId, bookId);

        ReadingHistory history = getLatestReadingHistory(userId, bookId);
        history.setReview(review);

        return readingHistoryRepository.save(history);
    }

    /**
     * Получить всю историю чтения пользователя / Пайдаланушының бүкіл оқу тарихын алу
     * 
     * @param userId ID пользователя
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с историей
     */
    public Page<ReadingHistory> getUserHistory(Long userId, int page, int size) {
        log.debug("📚 Получение истории чтения: userId={}, page={}, size={}", userId, page, size);

        Pageable pageable = PageRequest.of(page, size, Sort.by("startedAt").descending());
        return readingHistoryRepository.findByUserId(userId, pageable);
    }

    /**
     * Получить прочитанные книги / Оқылған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param page номер страницы
     * @param size размер страницы
     * @return страница с прочитанными книгами
     */
    public Page<ReadingHistory> getCompletedBooks(Long userId, int page, int size) {
        log.debug("✅ Получение прочитанных книг: userId={}", userId);

        Pageable pageable = PageRequest.of(page, size, Sort.by("finishedAt").descending());
        return readingHistoryRepository.findByUserIdAndCompleted(userId, true, pageable);
    }

    /**
     * Получить активные сессии чтения / Белсенді оқу сессияларын алу
     * 
     * @param userId ID пользователя
     * @return список активных сессий
     */
    public List<ReadingHistory> getActiveReadingSessions(Long userId) {
        log.debug("📖 Получение активных сессий: userId={}", userId);
        return readingHistoryRepository.findActiveReadingSessions(userId);
    }

    /**
     * Получить недавно прочитанные книги / Жақында оқылған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param limit количество книг
     * @return список книг
     */
    public List<ReadingHistory> getRecentlyCompleted(Long userId, int limit) {
        log.debug("🆕 Получение недавно прочитанных книг: userId={}, limit={}", userId, limit);
        return readingHistoryRepository.findRecentlyCompleted(userId, PageRequest.of(0, limit));
    }

    /**
     * Получить топ оцененных книг пользователем / Пайдаланушы жоғары бағалаған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param limit количество книг
     * @return список книг
     */
    public List<ReadingHistory> getTopRatedByUser(Long userId, int limit) {
        log.debug("⭐ Получение топ оцененных книг: userId={}, limit={}", userId, limit);
        return readingHistoryRepository.findTopRatedByUser(userId, PageRequest.of(0, limit));
    }

    /**
     * Получить книги прочитанные в этом году / Биылғы жылы оқылған кітаптарды алу
     * 
     * @param userId ID пользователя
     * @param year год
     * @return список книг
     */
    public List<ReadingHistory> getBooksReadInYear(Long userId, int year) {
        log.debug("📅 Получение книг прочитанных в {} году: userId={}", year, userId);
        return readingHistoryRepository.findBooksReadInYear(userId, year);
    }

    /**
     * Получить статистику чтения / Оқу статистикасын алу
     * 
     * @param userId ID пользователя
     * @return статистика
     */
    public ReadingStatistics getReadingStatistics(Long userId) {
        log.debug("📊 Получение статистики чтения: userId={}", userId);

        long totalBooks = readingHistoryRepository.countByUserId(userId);
        long completedBooks = readingHistoryRepository.countByUserIdAndCompletedTrue(userId);
        Long totalPagesRead = readingHistoryRepository.getTotalPagesRead(userId);
        Long totalReadingTime = readingHistoryRepository.getTotalReadingTime(userId);
        Double averageReadingTime = readingHistoryRepository.getAverageReadingTime(userId);

        return new ReadingStatistics(
            totalBooks,
            completedBooks,
            totalPagesRead != null ? totalPagesRead : 0L,
            totalReadingTime != null ? totalReadingTime : 0L,
            averageReadingTime != null ? averageReadingTime : 0.0
        );
    }

    /**
     * Получить статистику по месяцам / Айлар бойынша статистиканы алу
     * 
     * @param userId ID пользователя
     * @param year год
     * @return статистика по месяцам
     */
    public List<Object[]> getMonthlyStatistics(Long userId, int year) {
        log.debug("📊 Получение месячной статистики: userId={}, year={}", userId, year);
        return readingHistoryRepository.getMonthlyStatistics(userId, year);
    }

    /**
     * Проверить читал ли пользователь книгу / Пайдаланушы кітапты оқыды ма тексеру
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return true если есть запись
     */
    public boolean hasReadBook(Long userId, Long bookId) {
        return readingHistoryRepository.existsByUserIdAndBookId(userId, bookId);
    }

    /**
     * Получить среднюю оценку книги / Кітаптың орташа бағасын алу
     * 
     * @param bookId ID книги
     * @return средняя оценка
     */
    public Double getAverageBookRating(Long bookId) {
        log.debug("⭐ Получение средней оценки книги: bookId={}", bookId);
        Double rating = readingHistoryRepository.getAverageBookRating(bookId);
        return rating != null ? rating : 0.0;
    }

    /**
     * Получить количество пользователей прочитавших книгу
     * Кітапты оқыған пайдаланушылар санын алу
     * 
     * @param bookId ID книги
     * @return количество пользователей
     */
    public long getUsersWhoCompletedBook(Long bookId) {
        log.debug("👥 Получение количества читателей: bookId={}", bookId);
        return readingHistoryRepository.countUsersWhoCompletedBook(bookId);
    }

    /**
     * Получить последнюю запись истории для пользователя и книги
     * Пайдаланушы мен кітап үшін соңғы тарих жазбасын алу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return последняя запись
     * @throws IllegalArgumentException если запись не найдена
     */
    private ReadingHistory getLatestReadingHistory(Long userId, Long bookId) {
        return readingHistoryRepository.findLatestByUserAndBook(userId, bookId)
                .orElseThrow(() -> {
                    log.error("❌ История чтения не найдена: userId={}, bookId={}", userId, bookId);
                    return new IllegalArgumentException(
                        "История чтения не найдена. Начните чтение сначала. / " +
                        "Оқу тарихы табылмады. Оқуды бастаңыз."
                    );
                });
    }

    /**
     * Удалить запись истории / Тарих жазбасын жою
     * 
     * @param historyId ID записи истории
     */
    public void deleteHistory(Long historyId) {
        log.info("🗑️ Удаление записи истории: {}", historyId);

        ReadingHistory history = readingHistoryRepository.findById(historyId)
                .orElseThrow(() -> new IllegalArgumentException("История не найдена / Тарих табылмады"));

        readingHistoryRepository.delete(history);
        log.info("✅ Запись истории удалена");
    }

    /**
     * Вложенный класс для статистики чтения
     * Оқу статистикасы үшін ішкі класс
     */
    public static class ReadingStatistics {
        public final long totalBooks;          // Всего книг начато / Барлығы кітаптар басталған
        public final long completedBooks;      // Прочитано до конца / Соңына дейін оқылған
        public final long totalPagesRead;      // Всего страниц прочитано / Барлығы беттер оқылған
        public final long totalReadingTime;    // Общее время чтения (минуты) / Жалпы оқу уақыты (минут)
        public final double averageReadingTime; // Среднее время на книгу / Кітапқа орташа уақыт

        public ReadingStatistics(long totalBooks, long completedBooks, long totalPagesRead,
                               long totalReadingTime, double averageReadingTime) {
            this.totalBooks = totalBooks;
            this.completedBooks = completedBooks;
            this.totalPagesRead = totalPagesRead;
            this.totalReadingTime = totalReadingTime;
            this.averageReadingTime = averageReadingTime;
        }

        /**
         * Процент завершенных книг / Аяқталған кітаптар пайызы
         */
        public double getCompletionRate() {
            return totalBooks > 0 ? (completedBooks * 100.0) / totalBooks : 0.0;
        }

        /**
         * Форматированное время чтения / Пішімделген оқу уақыты
         */
        public String getFormattedTotalTime() {
            long hours = totalReadingTime / 60;
            long minutes = totalReadingTime % 60;
            return hours + " ч. " + minutes + " мин. / " + hours + " сағ. " + minutes + " мин.";
        }
    }
}
