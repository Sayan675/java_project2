package kz.library.kitaphana.repository;

import kz.library.kitaphana.entity.Book;
import kz.library.kitaphana.entity.ReadingHistory;
import kz.library.kitaphana.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с историей чтения
 * Оқу тарихымен жұмыс жасайтын репозиторий
 */
@Repository
public interface ReadingHistoryRepository extends JpaRepository<ReadingHistory, Long> {

    /**
     * Найти всю историю чтения пользователя / Пайдаланушының бүкіл оқу тарихын табу
     * 
     * @param user пользователь
     * @param pageable параметры пагинации
     * @return страница с историей
     */
    Page<ReadingHistory> findByUser(User user, Pageable pageable);

    /**
     * Найти историю чтения пользователя по ID
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return страница с историей
     */
    Page<ReadingHistory> findByUserId(Long userId, Pageable pageable);

    /**
     * Найти историю чтения конкретной книги пользователем
     * Пайдаланушының нақты кітапты оқу тарихын табу
     * 
     * @param user пользователь
     * @param book книга
     * @return список записей истории
     */
    List<ReadingHistory> findByUserAndBook(User user, Book book);

    /**
     * Найти историю конкретной книги у пользователя (по ID)
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return список записей
     */
    List<ReadingHistory> findByUserIdAndBookId(Long userId, Long bookId);

    /**
     * Найти прочитанные книги пользователя / Пайдаланушының оқыған кітаптарын табу
     * 
     * @param user пользователь
     * @param completed статус завершения
     * @return список истории
     */
    List<ReadingHistory> findByUserAndCompleted(User user, Boolean completed);

    /**
     * Найти прочитанные книги (по ID пользователя)
     * 
     * @param userId ID пользователя
     * @param completed статус
     * @param pageable параметры пагинации
     * @return страница с историей
     */
    Page<ReadingHistory> findByUserIdAndCompleted(Long userId, Boolean completed, Pageable pageable);

    /**
     * Получить количество прочитанных книг
     * Оқылған кітаптар санын алу
     * 
     * @param userId ID пользователя
     * @return количество книг
     */
    long countByUserIdAndCompletedTrue(Long userId);

    /**
     * Получить количество всех записей истории пользователя
     * Пайдаланушының барлық тарих жазбаларының санын алу
     * 
     * @param userId ID пользователя
     * @return количество записей
     */
    long countByUserId(Long userId);

    /**
     * Найти последнюю запись о чтении конкретной книги пользователем
     * Пайдаланушының нақты кітапты оқуы туралы соңғы жазбаны табу
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return Optional<ReadingHistory>
     */
    @Query("SELECT rh FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.book.id = :bookId ORDER BY rh.startedAt DESC")
    Optional<ReadingHistory> findLatestByUserAndBook(@Param("userId") Long userId, @Param("bookId") Long bookId);

    /**
     * Найти активные сессии чтения (не завершенные)
     * Белсенді оқу сессияларын табу (аяқталмаған)
     * 
     * @param userId ID пользователя
     * @return список активных сессий
     */
    @Query("SELECT rh FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.finishedAt IS NULL ORDER BY rh.startedAt DESC")
    List<ReadingHistory> findActiveReadingSessions(@Param("userId") Long userId);

    /**
     * Найти записи истории за определенный период
     * Белгілі бір кезең ішіндегі тарих жазбаларын табу
     * 
     * @param userId ID пользователя
     * @param startDate начальная дата
     * @param endDate конечная дата
     * @return список записей
     */
    List<ReadingHistory> findByUserIdAndStartedAtBetween(Long userId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * Получить среднее время чтения для пользователя
     * Пайдаланушы үшін орташа оқу уақытын алу
     * 
     * @param userId ID пользователя
     * @return среднее время в минутах
     */
    @Query("SELECT AVG(rh.readingTimeMinutes) FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.completed = true")
    Double getAverageReadingTime(@Param("userId") Long userId);

    /**
     * Получить общее время чтения пользователя
     * Пайдаланушының жалпы оқу уақытын алу
     * 
     * @param userId ID пользователя
     * @return общее время в минутах
     */
    @Query("SELECT SUM(rh.readingTimeMinutes) FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.completed = true")
    Long getTotalReadingTime(@Param("userId") Long userId);

    /**
     * Получить общее количество прочитанных страниц
     * Оқылған беттердің жалпы санын алу
     * 
     * @param userId ID пользователя
     * @return количество страниц
     */
    @Query("SELECT SUM(rh.pagesRead) FROM ReadingHistory rh WHERE rh.user.id = :userId")
    Long getTotalPagesRead(@Param("userId") Long userId);

    /**
     * Найти последние прочитанные книги
     * Соңғы оқылған кітаптарды табу
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return список записей
     */
    @Query("SELECT rh FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.completed = true ORDER BY rh.finishedAt DESC")
    List<ReadingHistory> findRecentlyCompleted(@Param("userId") Long userId, Pageable pageable);

    /**
     * Получить топ N книг с лучшими оценками от пользователя
     * Пайдаланушының ең жақсы бағалаған N кітабын алу
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return список записей
     */
    @Query("SELECT rh FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.rating IS NOT NULL ORDER BY rh.rating DESC")
    List<ReadingHistory> findTopRatedByUser(@Param("userId") Long userId, Pageable pageable);

    /**
     * Найти книги прочитанные в этом году
     * Биылғы жылы оқылған кітаптарды табу
     * 
     * @param userId ID пользователя
     * @param year год
     * @return список записей
     */
    @Query("SELECT rh FROM ReadingHistory rh WHERE rh.user.id = :userId AND rh.completed = true AND YEAR(rh.finishedAt) = :year")
    List<ReadingHistory> findBooksReadInYear(@Param("userId") Long userId, @Param("year") int year);

    /**
     * Получить статистику чтения по месяцам
     * Айлар бойынша оқу статистикасын алу
     * 
     * @param userId ID пользователя
     * @param year год
     * @return список с количеством прочитанных книг по месяцам
     */
    @Query("SELECT MONTH(rh.finishedAt), COUNT(rh) FROM ReadingHistory rh " +
           "WHERE rh.user.id = :userId AND rh.completed = true AND YEAR(rh.finishedAt) = :year " +
           "GROUP BY MONTH(rh.finishedAt) ORDER BY MONTH(rh.finishedAt)")
    List<Object[]> getMonthlyStatistics(@Param("userId") Long userId, @Param("year") int year);

    /**
     * Найти все записи истории для конкретной книги
     * Нақты кітап үшін барлық тарих жазбаларын табу
     * 
     * @param book книга
     * @return список записей
     */
    List<ReadingHistory> findByBook(Book book);

    /**
     * Получить количество пользователей прочитавших книгу
     * Кітапты оқыған пайдаланушылар санын алу
     * 
     * @param bookId ID книги
     * @return количество пользователей
     */
    @Query("SELECT COUNT(DISTINCT rh.user) FROM ReadingHistory rh WHERE rh.book.id = :bookId AND rh.completed = true")
    long countUsersWhoCompletedBook(@Param("bookId") Long bookId);

    /**
     * Получить средний рейтинг книги от пользователей
     * Пайдаланушылардан кітаптың орташа рейтингін алу
     * 
     * @param bookId ID книги
     * @return средний рейтинг
     */
    @Query("SELECT AVG(rh.rating) FROM ReadingHistory rh WHERE rh.book.id = :bookId AND rh.rating IS NOT NULL")
    Double getAverageBookRating(@Param("bookId") Long bookId);

    /**
     * Проверить читал ли пользователь эту книгу
     * Пайдаланушы бұл кітапты оқыды ма тексеру
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return true если есть запись
     */
    boolean existsByUserIdAndBookId(Long userId, Long bookId);
}
