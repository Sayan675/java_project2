package kz.library.kitaphana.repository;

import kz.library.kitaphana.entity.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с книгами / Кітаптармен жұмыс жасайтын репозиторий
 * 
 * Предоставляет методы для поиска, фильтрации и управления книгами
 * Кітаптарды іздеу, сүзу және басқару әдістерін қамтамасыз етеді
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Найти книгу по Open Library ID / Open Library ID бойынша кітапты табу
     * 
     * @param openLibraryId идентификатор из Open Library API
     * @return Optional<Book>
     */
    Optional<Book> findByOpenLibraryId(String openLibraryId);

    /**
     * Проверить существует ли книга с таким Open Library ID
     * Бұндай Open Library ID-і бар кітап бар ма тексеру
     * 
     * @param openLibraryId идентификатор
     * @return true если существует
     */
    boolean existsByOpenLibraryId(String openLibraryId);

    /**
     * Найти книги по названию (частичное совпадение, без учета регистра)
     * Атауы бойынша кітаптарды табу (ішінара сәйкестік, регистрді ескермей)
     * 
     * @param title название для поиска
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByTitleContainingIgnoreCase(String title, Pageable pageable);

    /**
     * Найти книги по автору (частичное совпадение, без учета регистра)
     * Автор бойынша кітаптарды табу
     * 
     * @param author автор для поиска
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByAuthorContainingIgnoreCase(String author, Pageable pageable);

    /**
     * Найти книги по категории / Санат бойынша кітаптарды табу
     * 
     * @param category категория
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByCategory(String category, Pageable pageable);

    /**
     * Найти книги по языку / Тіл бойынша кітаптарды табу
     * 
     * @param language код языка
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByLanguage(String language, Pageable pageable);

    /**
     * Найти доступные книги / Қолжетімді кітаптарды табу
     * 
     * @param available статус доступности
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByAvailable(Boolean available, Pageable pageable);

    /**
     * Найти книги по ISBN / ISBN бойынша кітапты табу
     * 
     * @param isbn ISBN номер
     * @return Optional<Book>
     */
    Optional<Book> findByIsbn(String isbn);

    /**
     * Найти книги изданные после определенного года
     * Белгілі бір жылдан кейін жарияланған кітаптарды табу
     * 
     * @param year год издания
     * @return список книг
     */
    List<Book> findByPublishYearGreaterThanEqual(Integer year);

    /**
     * Найти книги с рейтингом выше указанного
     * Көрсетілгеннен жоғары рейтингі бар кітаптарды табу
     * 
     * @param rating минимальный рейтинг
     * @param pageable параметры пагинации
     * @return страница с книгами
     */
    Page<Book> findByRatingGreaterThanEqual(Double rating, Pageable pageable);

    /**
     * Получить топ N самых просматриваемых книг
     * Ең көп қаралған N кітапты алу
     * 
     * @param pageable параметры пагинации с сортировкой
     * @return список самых популярных книг
     */
    @Query("SELECT b FROM Book b WHERE b.available = true ORDER BY b.viewCount DESC")
    List<Book> findTopViewedBooks(Pageable pageable);

    /**
     * Получить топ N самых скачиваемых книг
     * Ең көп жүктелген N кітапты алу
     * 
     * @param pageable параметры пагинации
     * @return список книг
     */
    @Query("SELECT b FROM Book b WHERE b.available = true ORDER BY b.downloadCount DESC")
    List<Book> findTopDownloadedBooks(Pageable pageable);

    /**
     * Получить топ N книг с лучшим рейтингом
     * Ең жақсы рейтингі бар N кітапты алу
     * 
     * @param pageable параметры пагинации
     * @return список книг
     */
    @Query("SELECT b FROM Book b WHERE b.available = true AND b.rating > 0 ORDER BY b.rating DESC")
    List<Book> findTopRatedBooks(Pageable pageable);

    /**
     * Полнотекстовый поиск книг по названию, автору или описанию
     * Атауы, авторы немесе сипаттамасы бойынша кітаптарды толық іздеу
     * 
     * @param searchTerm поисковый запрос
     * @param pageable параметры пагинации
     * @return страница с результатами
     */
    @Query("SELECT b FROM Book b WHERE " +
           "LOWER(b.title) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.titleKz) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.author) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.description) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(b.descriptionKz) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Book> searchBooks(@Param("searchTerm") String searchTerm, Pageable pageable);

    /**
     * Найти недавно добавленные книги
     * Жақында қосылған кітаптарды табу
     * 
     * @param pageable параметры пагинации
     * @return список новых книг
     */
    @Query("SELECT b FROM Book b WHERE b.available = true ORDER BY b.createdAt DESC")
    List<Book> findRecentBooks(Pageable pageable);

    /**
     * Получить количество книг по категории
     * Санат бойынша кітаптар санын алу
     * 
     * @param category категория
     * @return количество книг
     */
    long countByCategory(String category);

    /**
     * Получить все уникальные категории
     * Барлық бірегей санаттарды алу
     * 
     * @return список категорий
     */
    @Query("SELECT DISTINCT b.category FROM Book b WHERE b.category IS NOT NULL ORDER BY b.category")
    List<String> findAllCategories();

    /**
     * Получить все уникальные языки книг
     * Кітаптардың барлық бірегей тілдерін алу
     * 
     * @return список языков
     */
    @Query("SELECT DISTINCT b.language FROM Book b WHERE b.language IS NOT NULL ORDER BY b.language")
    List<String> findAllLanguages();

    /**
     * Поиск книг по множеству критериев
     * Бірнеше өлшемдер бойынша кітаптарды іздеу
     * 
     * @param title название (может быть null)
     * @param author автор (может быть null)
     * @param category категория (может быть null)
     * @param language язык (может быть null)
     * @param pageable параметры пагинации
     * @return страница с результатами
     */
    @Query("SELECT b FROM Book b WHERE " +
           "(:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
           "(:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) AND " +
           "(:category IS NULL OR b.category = :category) AND " +
           "(:language IS NULL OR b.language = :language) AND " +
           "b.available = true")
    Page<Book> advancedSearch(
        @Param("title") String title,
        @Param("author") String author,
        @Param("category") String category,
        @Param("language") String language,
        Pageable pageable
    );
}
