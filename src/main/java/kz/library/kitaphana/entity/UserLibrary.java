package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

/**
 * Сущность личной библиотеки пользователя / Пайдаланушының жеке кітапханасының сутты
 * 
 * Связывает пользователя и книгу, хранит информацию о прогрессе чтения
 * Пайдаланушы мен кітапты байланыстырады, оқу прогресі туралы ақпаратты сақтайды
 * 
 * Это промежуточная таблица many-to-many между User и Book
 */
@Entity
@Table(name = "user_library", uniqueConstraints = {
    @UniqueConstraint(columnNames = {"user_id", "book_id"})  // Одна книга только один раз у пользователя
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLibrary extends BaseEntity {

    /**
     * Пользователь, которому принадлежит запись / Жазба тиесілі пайдаланушы
     * 
     * @ManyToOne - много записей UserLibrary могут принадлежать одному User
     * @JoinColumn - указывает столбец внешнего ключа
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Книга в библиотеке / Кітапханадағы кітап
     * 
     * @ManyToOne - много записей UserLibrary могут ссылаться на одну Book
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    /**
     * Дата добавления книги в библиотеку / Кітапханаға кітап қосылған күн
     */
    @Column(name = "added_at", nullable = false)
    @Builder.Default
    private LocalDateTime addedAt = LocalDateTime.now();

    /**
     * Находится ли книга в избранном / Кітап таңдаулыда ма
     */
    @Column(name = "is_favorite", nullable = false)
    @Builder.Default
    private Boolean isFavorite = false;

    /**
     * Прогресс чтения в процентах (0-100) / Оқу прогресі пайызбен (0-100)
     */
    @Column(name = "reading_progress")
    @Builder.Default
    private Integer readingProgress = 0;

    /**
     * Текущая страница при чтении / Оқып жатқан ағымдағы бет
     */
    @Column(name = "current_page")
    @Builder.Default
    private Integer currentPage = 0;

    /**
     * Последний раз когда читал книгу / Кітапты оқыған соңғы уақыт
     */
    @Column(name = "last_read_at")
    private LocalDateTime lastReadAt;

    /**
     * Статус чтения / Оқу мәртебесі
     * - WANT_TO_READ: хочу прочитать / оқығым келеді
     * - READING: читаю сейчас / қазір оқып жатырмын
     * - FINISHED: прочитал / оқып бітірдім
     * - ABANDONED: не дочитал / оқып бітірмедім
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "reading_status", length = 20)
    @Builder.Default
    private ReadingStatus readingStatus = ReadingStatus.WANT_TO_READ;

    /**
     * Личная заметка пользователя о книге / Кітап туралы пайдаланушының жеке жазбасы
     */
    @Column(name = "user_notes", length = 1000, columnDefinition = "TEXT")
    private String userNotes;

    /**
     * Личная оценка пользователя (1-5 звезд) / Пайдаланушының жеке бағасы (1-5 жұлдыз)
     */
    @Column(name = "user_rating")
    private Integer userRating;

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ / КӨМЕКШІ ӘДІСТЕР ==========

    /**
     * Переключить статус избранного / Таңдаулы мәртебесін ауыстыру
     */
    public void toggleFavorite() {
        this.isFavorite = !this.isFavorite;
    }

    /**
     * Обновить прогресс чтения / Оқу прогресін жаңарту
     * 
     * @param page текущая страница
     * @param totalPages общее количество страниц
     */
    public void updateProgress(int page, int totalPages) {
        this.currentPage = page;
        this.lastReadAt = LocalDateTime.now();
        
        if (totalPages > 0) {
            this.readingProgress = (int) ((page * 100.0) / totalPages);
            
            // Если прочитано больше 95%, считаем что книга прочитана
            if (this.readingProgress >= 95) {
                this.readingStatus = ReadingStatus.FINISHED;
            } else if (this.readingProgress > 0) {
                this.readingStatus = ReadingStatus.READING;
            }
        }
    }

    /**
     * Начать чтение книги / Кітапты оқуды бастау
     */
    public void startReading() {
        this.readingStatus = ReadingStatus.READING;
        this.lastReadAt = LocalDateTime.now();
        if (this.currentPage == 0) {
            this.currentPage = 1;
        }
    }

    /**
     * Завершить чтение книги / Кітапты оқуды аяқтау
     */
    public void finishReading() {
        this.readingStatus = ReadingStatus.FINISHED;
        this.readingProgress = 100;
        this.lastReadAt = LocalDateTime.now();
    }

    /**
     * Проверить прочитана ли книга / Кітап оқылды ма тексеру
     * 
     * @return true если статус FINISHED
     */
    public boolean isFinished() {
        return readingStatus == ReadingStatus.FINISHED;
    }

    /**
     * Проверить читается ли книга сейчас / Кітап қазір оқылып жатыр ма тексеру
     * 
     * @return true если статус READING
     */
    public boolean isReading() {
        return readingStatus == ReadingStatus.READING;
    }

    /**
     * Получить форматированный прогресс / Пішімделген прогресті алу
     * 
     * @return строка вида "45%" или "Прочитано" / "45%" немесе "Оқылды" түріндегі жол
     */
    public String getFormattedProgress() {
        if (readingProgress >= 100) {
            return "✅ Прочитано / Оқылды";
        } else if (readingProgress > 0) {
            return "📖 " + readingProgress + "%";
        } else {
            return "📚 Не начата / Басталмаған";
        }
    }

    @Override
    public String toString() {
        return "UserLibrary{" +
                "id=" + getId() +
                ", userId=" + (user != null ? user.getId() : null) +
                ", bookId=" + (book != null ? book.getId() : null) +
                ", isFavorite=" + isFavorite +
                ", readingProgress=" + readingProgress +
                ", readingStatus=" + readingStatus +
                ", lastReadAt=" + lastReadAt +
                '}';
    }
}
