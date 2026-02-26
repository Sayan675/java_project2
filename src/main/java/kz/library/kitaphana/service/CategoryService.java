package kz.library.kitaphana.service;

import kz.library.kitaphana.entity.Category;
import kz.library.kitaphana.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Сервис для работы с категориями книг / Кітап санаттарымен жұмыс жасайтын қызмет
 * 
 * Управляет категориями и жанрами книг
 * Кітап санаттары мен жанрларын басқарады
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Получить все активные категории / Барлық белсенді санаттарды алу
     * 
     * @return список активных категорий
     */
    @Cacheable(value = "categories")
    public List<Category> getAllActiveCategories() {
        log.debug("📋 Получение всех активных категорий");
        return categoryRepository.findAllActiveOrderedByDisplay();
    }

    /**
     * Получить категории с книгами / Кітаптары бар санаттарды алу
     * 
     * @return список категорий у которых есть книги
     */
    @Cacheable(value = "categories", key = "'withBooks'")
    public List<Category> getCategoriesWithBooks() {
        log.debug("📚 Получение категорий с книгами");
        return categoryRepository.findCategoriesWithBooks();
    }

    /**
     * Получить категорию по ID / ID бойынша санатты алу
     * 
     * @param id ID категории
     * @return категория
     * @throws IllegalArgumentException если категория не найдена
     */
    public Category getCategoryById(Long id) {
        log.debug("🔍 Поиск категории по ID: {}", id);
        
        return categoryRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Категория не найдена: {}", id);
                    return new IllegalArgumentException(
                        "Категория не найдена / Санат табылмады: " + id
                    );
                });
    }

    /**
     * Получить категорию по коду / Код бойынша санатты алу
     * 
     * @param code код категории
     * @return категория
     * @throws IllegalArgumentException если категория не найдена
     */
    public Category getCategoryByCode(String code) {
        log.debug("🔍 Поиск категории по коду: {}", code);
        
        return categoryRepository.findByCode(code)
                .orElseThrow(() -> {
                    log.error("❌ Категория не найдена: {}", code);
                    return new IllegalArgumentException(
                        "Категория не найдена / Санат табылмады: " + code
                    );
                });
    }

    /**
     * Создать новую категорию / Жаңа санат жасау
     * 
     * @param category данные категории
     * @return созданная категория
     */
    @CacheEvict(value = "categories", allEntries = true)
    public Category createCategory(Category category) {
        log.info("➕ Создание новой категории: {}", category.getNameRu());

        // Проверяем уникальность кода
        if (categoryRepository.existsByCode(category.getCode())) {
            throw new IllegalArgumentException(
                "Категория с таким кодом уже существует / Бұл коды бар санат бұрыннан бар"
            );
        }

        Category saved = categoryRepository.save(category);
        log.info("✅ Категория создана: {} (ID: {})", saved.getNameRu(), saved.getId());

        return saved;
    }

    /**
     * Обновить категорию / Санатты жаңарту
     * 
     * @param id ID категории
     * @param updatedCategory новые данные
     * @return обновленная категория
     */
    @CacheEvict(value = "categories", allEntries = true)
    public Category updateCategory(Long id, Category updatedCategory) {
        log.info("✏️ Обновление категории: {}", id);

        Category category = getCategoryById(id);

        if (updatedCategory.getNameRu() != null) {
            category.setNameRu(updatedCategory.getNameRu());
        }
        if (updatedCategory.getNameKz() != null) {
            category.setNameKz(updatedCategory.getNameKz());
        }
        if (updatedCategory.getDescriptionRu() != null) {
            category.setDescriptionRu(updatedCategory.getDescriptionRu());
        }
        if (updatedCategory.getDescriptionKz() != null) {
            category.setDescriptionKz(updatedCategory.getDescriptionKz());
        }
        if (updatedCategory.getIcon() != null) {
            category.setIcon(updatedCategory.getIcon());
        }
        if (updatedCategory.getDisplayOrder() != null) {
            category.setDisplayOrder(updatedCategory.getDisplayOrder());
        }

        Category saved = categoryRepository.save(category);
        log.info("✅ Категория обновлена: {}", saved.getId());

        return saved;
    }

    /**
     * Увеличить счетчик книг / Кітаптар санағышын арттыру
     * 
     * @param categoryId ID категории
     */
    @CacheEvict(value = "categories", allEntries = true)
    public void incrementBookCount(Long categoryId) {
        log.debug("➕ Увеличение счетчика книг: categoryId={}", categoryId);

        Category category = getCategoryById(categoryId);
        category.incrementBookCount();
        categoryRepository.save(category);
    }

    /**
     * Уменьшить счетчик книг / Кітаптар санағышын азайту
     * 
     * @param categoryId ID категории
     */
    @CacheEvict(value = "categories", allEntries = true)
    public void decrementBookCount(Long categoryId) {
        log.debug("➖ Уменьшение счетчика книг: categoryId={}", categoryId);

        Category category = getCategoryById(categoryId);
        category.decrementBookCount();
        categoryRepository.save(category);
    }

    /**
     * Активировать категорию / Санатты қосу
     * 
     * @param id ID категории
     */
    @CacheEvict(value = "categories", allEntries = true)
    public void activateCategory(Long id) {
        log.info("✅ Активация категории: {}", id);

        Category category = getCategoryById(id);
        category.setActive(true);
        categoryRepository.save(category);
    }

    /**
     * Деактивировать категорию / Санатты өшіру
     * 
     * @param id ID категории
     */
    @CacheEvict(value = "categories", allEntries = true)
    public void deactivateCategory(Long id) {
        log.info("⛔ Деактивация категории: {}", id);

        Category category = getCategoryById(id);
        category.setActive(false);
        categoryRepository.save(category);
    }

    /**
     * Удалить категорию / Санатты жою
     * 
     * @param id ID категории
     */
    @CacheEvict(value = "categories", allEntries = true)
    public void deleteCategory(Long id) {
        log.info("🗑️ Удаление категории: {}", id);

        Category category = getCategoryById(id);

        // Проверяем, есть ли книги в категории
        if (category.getBookCount() > 0) {
            throw new IllegalStateException(
                "Нельзя удалить категорию с книгами / Кітаптары бар санатты жою мүмкін емес"
            );
        }

        categoryRepository.delete(category);
        log.info("✅ Категория удалена: {}", id);
    }

    /**
     * Поиск категорий / Санаттарды іздеу
     * 
     * @param searchTerm поисковый запрос
     * @return список найденных категорий
     */
    public List<Category> searchCategories(String searchTerm) {
        log.debug("🔍 Поиск категорий: {}", searchTerm);
        return categoryRepository.searchCategories(searchTerm);
    }

    /**
     * Получить количество активных категорий / Белсенді санаттар санын алу
     * 
     * @return количество категорий
     */
    public long getActiveCategoriesCount() {
        return categoryRepository.countByActiveTrue();
    }
}
