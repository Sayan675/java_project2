package kz.library.kitaphana.repository;

import kz.library.kitaphana.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Репозиторий для работы с категориями книг
 * Кітап санаттарымен жұмыс жасайтын репозиторий
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Найти категорию по коду / Код бойынша санатты табу
     * 
     * @param code код категории (например, "fiction", "science")
     * @return Optional<Category>
     */
    Optional<Category> findByCode(String code);

    /**
     * Найти категорию по русскому названию
     * Орыс атауы бойынша санатты табу
     * 
     * @param nameRu название на русском
     * @return Optional<Category>
     */
    Optional<Category> findByNameRu(String nameRu);

    /**
     * Найти категорию по казахскому названию
     * Қазақ атауы бойынша санатты табу
     * 
     * @param nameKz название на казахском
     * @return Optional<Category>
     */
    Optional<Category> findByNameKz(String nameKz);

    /**
     * Проверить существует ли категория с таким кодом
     * Бұндай коды бар санат бар ма тексеру
     * 
     * @param code код категории
     * @return true если существует
     */
    boolean existsByCode(String code);

    /**
     * Найти все активные категории / Барлық белсенді санаттарды табу
     * 
     * @param active статус активности
     * @return список категорий
     */
    List<Category> findByActive(Boolean active);

    /**
     * Найти активные категории отсортированные по порядку отображения
     * Көрсету ретімен сұрыпталған белсенді санаттарды табу
     * 
     * @return список категорий
     */
    @Query("SELECT c FROM Category c WHERE c.active = true ORDER BY c.displayOrder ASC, c.nameRu ASC")
    List<Category> findAllActiveOrderedByDisplay();

    /**
     * Найти все категории отсортированные по количеству книг (от большего к меньшему)
     * Кітаптар саны бойынша сұрыпталған барлық санаттарды табу
     * 
     * @return список категорий
     */
    @Query("SELECT c FROM Category c WHERE c.active = true ORDER BY c.bookCount DESC")
    List<Category> findAllOrderedByBookCount();

    /**
     * Найти категории с книгами / Кітаптары бар санаттарды табу
     * 
     * @return список категорий у которых есть книги
     */
    @Query("SELECT c FROM Category c WHERE c.active = true AND c.bookCount > 0 ORDER BY c.nameRu")
    List<Category> findCategoriesWithBooks();

    /**
     * Поиск категорий по названию (частичное совпадение)
     * Атау бойынша санаттарды іздеу (ішінара сәйкестік)
     * 
     * @param searchTerm поисковый запрос
     * @return список найденных категорий
     */
    @Query("SELECT c FROM Category c WHERE " +
           "LOWER(c.nameRu) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.nameKz) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.code) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Category> searchCategories(String searchTerm);

    /**
     * Получить общее количество активных категорий
     * Белсенді санаттардың жалпы санын алу
     * 
     * @return количество активных категорий
     */
    long countByActiveTrue();
}
