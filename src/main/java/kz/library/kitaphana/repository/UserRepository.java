package kz.library.kitaphana.repository;

import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.entity.UserRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с пользователями / Пайдаланушылармен жұмыс жасайтын репозиторий
 * 
 * JpaRepository предоставляет базовые CRUD операции:
 * - save() - сохранить / сақтау
 * - findById() - найти по ID / ID бойынша табу
 * - findAll() - найти все / барлығын табу
 * - delete() - удалить / жою
 * - count() - посчитать / санау
 * 
 * Мы добавляем кастомные методы для специфических запросов
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /**
     * Найти пользователя по email / Email бойынша пайдаланушыны табу
     * 
     * @param email электронная почта пользователя
     * @return Optional<User> - может быть пустым если пользователь не найден
     */
    Optional<User> findByEmail(String email);

    /**
     * Проверить существует ли пользователь с таким email
     * Бұндай email-і бар пайдаланушы бар ма тексеру
     * 
     * @param email электронная почта
     * @return true если существует
     */
    boolean existsByEmail(String email);

    /**
     * Найти всех пользователей по роли / Рөл бойынша барлық пайдаланушыларды табу
     * 
     * @param role роль пользователя (USER или ADMIN)
     * @return список пользователей
     */
    List<User> findByRole(UserRole role);

    /**
     * Найти пользователей по имени (без учета регистра)
     * Аты бойынша пайдаланушыларды табу (регистрді ескермей)
     * 
     * @param firstName имя для поиска
     * @return список найденных пользователей
     */
    List<User> findByFirstNameContainingIgnoreCase(String firstName);

    /**
     * Найти пользователей по фамилии (без учета регистра)
     * Тегі бойынша пайдаланушыларды табу
     * 
     * @param lastName фамилия для поиска
     * @return список найденных пользователей
     */
    List<User> findByLastNameContainingIgnoreCase(String lastName);

    /**
     * Найти всех активных пользователей / Барлық белсенді пайдаланушыларды табу
     * 
     * @param enabled статус активности
     * @return список пользователей
     */
    List<User> findByEnabled(Boolean enabled);

    /**
     * Найти пользователей по предпочитаемому языку
     * Таңдаулы тіл бойынша пайдаланушыларды табу
     * 
     * @param language код языка ("ru" или "kz")
     * @return список пользователей
     */
    List<User> findByPreferredLanguage(String language);

    /**
     * Получить количество пользователей по роли
     * Рөл бойынша пайдаланушылар санын алу
     * 
     * @param role роль
     * @return количество пользователей
     */
    long countByRole(UserRole role);

    /**
     * Найти пользователей с книгами в библиотеке (с использованием JPQL запроса)
     * Кітапханасында кітаптары бар пайдаланушыларды табу
     * 
     * @return список пользователей у которых есть книги
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.library lib WHERE SIZE(u.library) > 0")
    List<User> findUsersWithBooks();

    /**
     * Найти пользователей которые прочитали хотя бы одну книгу
     * Кем дегенде бір кітап оқыған пайдаланушыларды табу
     * 
     * @return список пользователей
     */
    @Query("SELECT DISTINCT u FROM User u JOIN u.readingHistory rh WHERE rh.completed = true")
    List<User> findUsersWhoCompletedBooks();

    /**
     * Получить топ N самых активных читателей (по количеству прочитанных книг)
     * Ең белсенді оқырмандардың топ N-ін алу
     * 
     * @param limit количество пользователей
     * @return список самых активных пользователей
     */
    @Query("SELECT u FROM User u JOIN u.readingHistory rh " +
           "WHERE rh.completed = true " +
           "GROUP BY u.id " +
           "ORDER BY COUNT(rh) DESC")
    List<User> findTopReaders(@Param("limit") int limit);

    /**
     * Поиск пользователей по части имени или email
     * Аты немесе email бөлігі бойынша пайдаланушыларды іздеу
     * 
     * @param searchTerm поисковый запрос
     * @return список найденных пользователей
     */
    @Query("SELECT u FROM User u WHERE " +
           "LOWER(u.firstName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.lastName) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(u.email) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<User> searchUsers(@Param("searchTerm") String searchTerm);
}
