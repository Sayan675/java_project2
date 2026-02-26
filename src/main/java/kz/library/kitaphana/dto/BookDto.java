package kz.library.kitaphana.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для отображения информации о книге / Кітап туралы ақпаратты көрсету үшін DTO
 * 
 * Используется для передачи данных о книге клиенту
 * Кітап туралы деректерді клиентке беру үшін қолданылады
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDto {

    /**
     * ID книги в системе / Жүйедегі кітап ID-і
     */
    private Long id;

    /**
     * ID из Open Library / Open Library-дағы ID
     */
    private String openLibraryId;

    /**
     * Название книги / Кітап атауы
     */
    private String title;

    /**
     * Название на казахском / Қазақша атауы
     */
    private String titleKz;

    /**
     * Автор / Автор
     */
    private String author;

    /**
     * Описание / Сипаттама
     */
    private String description;

    /**
     * Описание на казахском / Қазақша сипаттама
     */
    private String descriptionKz;

    /**
     * URL обложки / Мұқаба URL-і
     */
    private String coverUrl;

    /**
     * Год издания / Басылым жылы
     */
    private Integer publishYear;

    /**
     * ISBN номер
     */
    private String isbn;

    /**
     * Категория / Санат
     */
    private String category;

    /**
     * Количество страниц / Беттер саны
     */
    private Integer pageCount;

    /**
     * Язык книги / Кітап тілі
     */
    private String language;

    /**
     * Ссылка для скачивания / Жүктеп алу сілтемесі
     */
    private String downloadUrl;

    /**
     * Ссылка для чтения онлайн / Онлайн оқу сілтемесі
     */
    private String readOnlineUrl;

    /**
     * Издательство / Баспа
     */
    private String publisher;

    /**
     * Рейтинг / Рейтинг
     */
    private Double rating;

    /**
     * Количество просмотров / Қаралымдар саны
     */
    private Long viewCount;

    /**
     * Количество скачиваний / Жүктеп алулар саны
     */
    private Long downloadCount;

    /**
     * Доступна ли книга / Қолжетімді ме
     */
    private Boolean available;

    /**
     * Дата добавления / Қосылған күні
     */
    private LocalDateTime createdAt;

    /**
     * Находится ли в библиотеке пользователя / Пайдаланушы кітапханасында бар ма
     */
    private Boolean inUserLibrary;

    /**
     * В избранном ли / Таңдаулыда ма
     */
    private Boolean isFavorite;

    /**
     * Прогресс чтения / Оқу прогресі
     */
    private Integer readingProgress;
}
