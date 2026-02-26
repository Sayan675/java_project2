package kz.library.kitaphana.repository;

import kz.library.kitaphana.entity.Book;
import kz.library.kitaphana.entity.ReadingStatus;
import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.entity.UserLibrary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с личной библиотекой пользователей
 * Пайдаланушылардың жеке кітапханасымен жұмыс жасайтын репозиторий
 */
@Repository
public interface UserLibraryRepository extends JpaRepository<UserLibrary, Long> {

    /**
     * Найти все книги пользователя / Пайдаланушының барлық кітаптарын табу
     * 
     * @param user пользователь
     * @param pageable параметры пагинации
     * @return страница с книгами из библиотеки
     */
    Page<UserLibrary> findByUser(User user, Pageable pageable);

    /**
     * Найти все книги пользователя по ID
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<UserLibrary> findByUserId(Long userId, Pageable pageable);

    /**
     * Найти избранные книги пользователя / Пайдаланушының таңдаулы кітаптарын табу
     * 
     * @param user пользователь
     * @return список избранных книг
     */
    List<UserLibrary> findByUserAndIsFavoriteTrue(User user);

    /**
     * Найти книги пользователя по статусу чтения
     * Оқу мәртебесі бойынша пайдаланушы кітаптарын табу
     * 
     * @param user пользователь
     * @param status статус чтения
     * @return список книг
     */
    List<UserLibrary> findByUserAndReadingStatus(User user, ReadingStatus status);

    /**
     * Найти книги пользователя по статусу чтения (с пагинацией)
     * 
     * @param userId ID пользователя
     * @param status статус
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<UserLibrary> findByUserIdAndReadingStatus(Long userId, ReadingStatus status, Pageable pageable);

    /**
     * Найти конкретную книгу в библиотеке пользователя
     * Пайдаланушы кітапханасында нақты кітапты табу
     * 
     * @param user пользователь
     * @param book книга
     * @return Optional<UserLibrary>
     */
    Optional<UserLibrary> findByUserAndBook(User user, Book book);

    /**
     * Найти запись по ID пользователя и ID книги
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return Optional<UserLibrary>
     */
    Optional<UserLibrary> findByUserIdAndBookId(Long userId, Long bookId);

    /**
     * Проверить есть ли книга у пользователя в библиотеке
     * Пайдаланушы кітапханасында кітап бар ма тексеру
     * 
     * @param user пользователь
     * @param book книга
     * @return true если книга есть
     */
    boolean existsByUserAndBook(User user, Book book);

    /**
     * Проверить есть ли книга у пользователя (по ID)
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     * @return true если книга есть
     */
    boolean existsByUserIdAndBookId(Long userId, Long bookId);

    /**
     * Удалить книгу из библиотеки пользователя
     * Пайдаланушы кітапханасынан кітапты жою
     * 
     * @param user пользователь
     * @param book книга
     */
    void deleteByUserAndBook(User user, Book book);

    /**
     * Удалить книгу из библиотеки (по ID)
     * 
     * @param userId ID пользователя
     * @param bookId ID книги
     */
    void deleteByUserIdAndBookId(Long userId, Long bookId);

    /**
     * Получить количество книг в библиотеке пользователя
     * Пайдаланушы кітапханасындағы кітаптар санын алу
     * 
     * @param user пользователь
     * @return количество книг
     */
    long countByUser(User user);

    /**
     * Получить количество книг пользователя по ID
     * 
     * @param userId ID пользователя
     * @return количество книг
     */
    long countByUserId(Long userId);

    /**
     * Получить количество избранных книг
     * Таңдаулы кітаптар санын алу
     * 
     * @param userId ID пользователя
     * @return количество избранных
     */
    long countByUserIdAndIsFavoriteTrue(Long userId);

    /**
     * Найти последние добавленные книги пользователя
     * Пайдаланушының соңғы қосылған кітаптарын табу
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return список книг
     */
    @Query("SELECT ul FROM UserLibrary ul WHERE ul.user.id = :userId ORDER BY ul.addedAt DESC")
    List<UserLibrary> findRecentlyAdded(@Param("userId") Long userId, Pageable pageable);

    /**
     * Найти книги которые недавно читали
     * Жақында оқылған кітаптарды табу
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return список книг
     */
    @Query("SELECT ul FROM UserLibrary ul WHERE ul.user.id = :userId AND ul.lastReadAt IS NOT NULL ORDER BY ul.lastReadAt DESC")
    List<UserLibrary> findRecentlyRead(@Param("userId") Long userId, Pageable pageable);

    /**
     * Найти книги с наибольшим прогрессом чтения
     * Ең үлкен оқу прогресі бар кітаптарды табу
     * 
     * @param userId ID пользователя
     * @param pageable параметры пагинации
     * @return список книг
     */
    @Query("SELECT ul FROM UserLibrary ul WHERE ul.user.id = :userId AND ul.readingProgress > 0 ORDER BY ul.readingProgress DESC")
    List<UserLibrary> findMostProgress(@Param("userId") Long userId, Pageable pageable);

    /**
     * Получить статистику по статусам чтения
     * Оқу мәртебелері бойынша статистиканы алу
     * 
     * @param userId ID пользователя
     * @param status статус
     * @return количество книг с данным статусом
     */
    long countByUserIdAndReadingStatus(Long userId, ReadingStatus status);

    /**
     * Найти все записи для конкретной книги (у всех пользователей)
     * Нақты кітап үшін барлық жазбаларды табу (барлық пайдаланушыларда)
     * 
     * @param book книга
     * @return список записей
     */
    List<UserLibrary> findByBook(Book book);

    /**
     * Получить количество пользователей, у которых есть эта книга
     * Бұл кітапты кітапханасында ұстаған пайдаланушылар санын алу
     * 
     * @param bookId ID книги
     * @return количество пользователей
     */
    long countByBookId(Long bookId);

    /**
     * Поиск в библиотеке пользователя по названию книги или автору
     * Кітап атауы немесе авторы бойынша пайдаланушы кітапханасында іздеу
     * 
     * @param userId ID пользователя
     * @param searchTerm поисковый запрос
     * @param pageable параметры пагинации
     * @return страница с результатами
     */
    @Query("SELECT ul FROM UserLibrary ul WHERE ul.user.id = :userId AND " +
           "(LOWER(ul.book.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(ul.book.author) LIKE LOWER(CONCAT('%', :searchTerm, '%')))")
    Page<UserLibrary> searchInUserLibrary(
        @Param("userId") Long userId,
        @Param("searchTerm") String searchTerm,
        Pageable pageable
    );
}
