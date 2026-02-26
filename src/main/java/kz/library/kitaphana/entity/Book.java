package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

/**
 * Сущность книги / Кітап сутты
 * 
 * Представляет книгу в системе онлайн библиотеки
 * Онлайн кітапхана жүйесіндегі кітапты білдіреді
 * 
 * Книги могут быть получены из Open Library API или добавлены администратором вручную
 * Кітаптар Open Library API арқылы алынуы немесе әкімші қолмен қосуы мүмкін
 */
@Entity
@Table(name = "books", indexes = {
    @Index(name = "idx_book_title", columnList = "title"),
    @Index(name = "idx_book_author", columnList = "author"),
    @Index(name = "idx_book_category", columnList = "category"),
    @Index(name = "idx_book_open_library_id", columnList = "open_library_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Book extends BaseEntity {

    /**
     * ID книги в Open Library API / Open Library API-дегі кітап ID-і
     * Например: "OL45804W" или "/works/OL45804W"
     * Может быть null если книга добавлена вручную
     */
    @Column(name = "open_library_id", unique = true, length = 100)
    private String openLibraryId;

    /**
     * Название книги на русском / Кітаптың орыс тіліндегі атауы
     */
    @NotBlank(message = "Название книги не может быть пустым / Кітап атауы бос болмауы керек")
    @Size(min = 1, max = 500, message = "Название должно быть от 1 до 500 символов")
    @Column(nullable = false, length = 500)
    private String title;

    /**
     * Название книги на казахском / Кітаптың қазақ тіліндегі атауы
     * Может быть null если перевод недоступен
     */
    @Column(name = "title_kz", length = 500)
    private String titleKz;

    /**
     * Автор(ы) книги / Кітап авторы(лары)
     * Может содержать несколько авторов через запятую
     */
    @NotBlank(message = "Автор не может быть пустым / Автор бос болмауы керек")
    @Size(min = 1, max = 300, message = "Имя автора должно быть от 1 до 300 символов")
    @Column(nullable = false, length = 300)
    private String author;

    /**
     * Описание книги на русском / Кітаптың орыс тіліндегі сипаттамасы
     */
    @Column(length = 5000, columnDefinition = "TEXT")
    private String description;

    /**
     * Описание книги на казахском / Кітаптың қазақ тіліндегі сипаттамасы
     */
    @Column(name = "description_kz", length = 5000, columnDefinition = "TEXT")
    private String descriptionKz;

    /**
     * URL обложки книги / Кітап мұқабасының URL-і
     * Например: "https://covers.openlibrary.org/b/id/8739161-L.jpg"
     */
    @Column(name = "cover_url", length = 500)
    private String coverUrl;

    /**
     * Год издания / Басылым жылы
     */
    @Column(name = "publish_year")
    private Integer publishYear;

    /**
     * ISBN номер книги / Кітаптың ISBN нөмірі
     * International Standard Book Number - международный стандартный книжный номер
     */
    @Column(length = 20)
    private String isbn;

    /**
     * Категория/Жанр книги / Кітап санаты/жанры
     * Например: "Fiction", "Science", "History", "Programming"
     */
    @Column(length = 100)
    private String category;

    /**
     * Количество страниц / Беттер саны
     */
    @Column(name = "page_count")
    private Integer pageCount;

    /**
     * Язык книги / Кітап тілі
     * ISO 639-1 коды: "en", "ru", "kk" и т.д.
     */
    @Column(length = 10)
    @Builder.Default
    private String language = "en";

    /**
     * Ссылка на скачивание книги / Кітапты жүктеп алу сілтемесі
     * Может быть ссылка на PDF, EPUB или другие форматы
     */
    @Column(name = "download_url", length = 1000)
    private String downloadUrl;

    /**
     * Ссылка для чтения онлайн / Онлайн оқу сілтемесі
     */
    @Column(name = "read_online_url", length = 1000)
    private String readOnlineUrl;

    /**
     * Издательство / Баспа
     */
    @Column(length = 200)
    private String publisher;

    /**
     * Рейтинг книги (от 0.0 до 5.0) / Кітаптың рейтингі (0.0-ден 5.0-ге дейін)
     */
    @Column(columnDefinition = "DECIMAL(3,2)")
    @Builder.Default
    private Double rating = 0.0;

    /**
     * Количество просмотров / Қаралымдар саны
     */
    @Column(name = "view_count")
    @Builder.Default
    private Long viewCount = 0L;

    /**
     * Количество скачиваний / Жүктеп алулар саны
     */
    @Column(name = "download_count")
    @Builder.Default
    private Long downloadCount = 0L;

    /**
     * Доступна ли книга / Кітап қолжетімді ме
     * false - книга временно недоступна
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean available = true;

    /**
     * Записи о книге в личных библиотеках пользователей
     * Пайдаланушылардың жеке кітапханаларындағы кітап туралы жазбалар
     */
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<UserLibrary> userLibraries = new HashSet<>();

    /**
     * История чтения этой книги
     * Бұл кітапты оқу тарихы
     */
    @OneToMany(mappedBy = "book", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ReadingHistory> readingHistories = new HashSet<>();

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ / КӨМЕКШІ ӘДІСТЕР ==========

    /**
     * Получить название книги на выбранном языке
     * Таңдалған тілде кітап атауын алу
     * 
     * @param language код языка ("ru" или "kz")
     * @return название книги
     */
    public String getTitle(String language) {
        if ("kz".equalsIgnoreCase(language) && titleKz != null && !titleKz.isEmpty()) {
            return titleKz;
        }
        return title;
    }

    /**
     * Получить описание книги на выбранном языке
     * Таңдалған тілде кітап сипаттамасын алу
     * 
     * @param language код языка ("ru" или "kz")
     * @return описание книги
     */
    public String getDescription(String language) {
        if ("kz".equalsIgnoreCase(language) && descriptionKz != null && !descriptionKz.isEmpty()) {
            return descriptionKz;
        }
        return description != null ? description : "Описание отсутствует / Сипаттама жоқ";
    }

    /**
     * Увеличить счетчик просмотров / Қаралымдар санағышын арттыру
     */
    public void incrementViewCount() {
        this.viewCount++;
    }

    /**
     * Увеличить счетчик скачиваний / Жүктеп алулар санағышын арттыру
     */
    public void incrementDownloadCount() {
        this.downloadCount++;
    }

    /**
     * Получить короткое описание (первые 200 символов)
     * Қысқаша сипаттаманы алу (алғашқы 200 таңба)
     * 
     * @param language код языка
     * @return короткое описание
     */
    public String getShortDescription(String language) {
        String fullDescription = getDescription(language);
        if (fullDescription.length() <= 200) {
            return fullDescription;
        }
        return fullDescription.substring(0, 197) + "...";
    }

    /**
     * Проверить доступна ли книга для скачивания
     * Кітапты жүктеп алуға болатынын тексеру
     * 
     * @return true если есть ссылка для скачивания
     */
    public boolean isDownloadable() {
        return downloadUrl != null && !downloadUrl.isEmpty();
    }

    /**
     * Проверить доступна ли книга для чтения онлайн
     * Кітапты онлайн оқуға болатынын тексеру
     * 
     * @return true если есть ссылка для чтения
     */
    public boolean isReadableOnline() {
        return readOnlineUrl != null && !readOnlineUrl.isEmpty();
    }

    /**
     * Получить форматированную строку с информацией о книге
     * Кітап туралы ақпаратты пішімделген жолмен алу
     * 
     * @return строка с информацией
     */
    public String getFormattedInfo() {
        StringBuilder info = new StringBuilder();
        info.append("📖 ").append(title);
        if (author != null) {
            info.append(" ✍️ ").append(author);
        }
        if (publishYear != null) {
            info.append(" (").append(publishYear).append(")");
        }
        return info.toString();
    }

    @Override
    public String toString() {
        return "Book{" +
                "id=" + getId() +
                ", title='" + title + '\'' +
                ", author='" + author + '\'' +
                ", category='" + category + '\'' +
                ", publishYear=" + publishYear +
                ", isbn='" + isbn + '\'' +
                ", language='" + language + '\'' +
                ", rating=" + rating +
                ", viewCount=" + viewCount +
                ", available=" + available +
                '}';
    }
}
