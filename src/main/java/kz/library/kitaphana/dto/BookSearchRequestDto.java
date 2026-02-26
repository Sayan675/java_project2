package kz.library.kitaphana.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для параметров поиска книг / Кітаптарды іздеу параметрлері үшін DTO
 * 
 * Используется для передачи параметров поиска в Open Library API и в локальной БД
 * Open Library API-ге және жергілікті ДҚ-да іздеу параметрлерін беру үшін қолданылады
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookSearchRequestDto {

    /**
     * Общий поисковый запрос / Жалпы іздеу сұранысы
     * Поиск по названию, автору, описанию
     */
    private String query;

    /**
     * Поиск по автору / Автор бойынша іздеу
     */
    private String author;

    /**
     * Поиск по названию / Атауы бойынша іздеу
     */
    private String title;

    /**
     * Фильтр по категории / Санат бойынша сүзгі
     */
    private String category;

    /**
     * Фильтр по языку / Тіл бойынша сүзгі
     */
    private String language;

    /**
     * Минимальный год издания / Минималды басылым жылы
     */
    private Integer minYear;

    /**
     * Максимальный год издания / Максималды басылым жылы
     */
    private Integer maxYear;

    /**
     * Минимальный рейтинг / Минималды рейтинг
     */
    private Double minRating;

    /**
     * Номер страницы (для пагинации) / Бет нөмірі (беттеу үшін)
     */
    @Builder.Default
    private Integer page = 0;

    /**
     * Размер страницы / Бет өлшемі
     */
    @Builder.Default
    private Integer size = 20;

    /**
     * Поле для сортировки / Сұрыптау өрісі
     * Например: "title", "author", "publishYear", "rating", "viewCount"
     */
    @Builder.Default
    private String sortBy = "title";

    /**
     * Направление сортировки / Сұрыптау бағыты
     * "asc" - по возрастанию, "desc" - по убыванию
     */
    @Builder.Default
    private String sortDirection = "asc";

    /**
     * Проверить является ли запрос пустым / Сұраныс бос ма тексеру
     * 
     * @return true если все параметры поиска пустые
     */
    public boolean isEmpty() {
        return (query == null || query.trim().isEmpty()) &&
               (author == null || author.trim().isEmpty()) &&
               (title == null || title.trim().isEmpty()) &&
               category == null &&
               language == null &&
               minYear == null &&
               maxYear == null &&
               minRating == null;
    }
}
