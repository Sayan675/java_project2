package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.Duration;

/**
 * Сущность истории чтения / Оқу тарихының сутты
 * 
 * Хранит информацию о том, когда пользователь начал и закончил читать книгу
 * Пайдаланушы кітапты қашан оқуды бастағаны және аяқтағаны туралы ақпаратты сақтайды
 * 
 * Используется для статистики и аналитики
 */
@Entity
@Table(name = "reading_history", indexes = {
    @Index(name = "idx_history_user", columnList = "user_id"),
    @Index(name = "idx_history_book", columnList = "book_id"),
    @Index(name = "idx_history_started", columnList = "started_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReadingHistory extends BaseEntity {

    /**
     * Пользователь, который читал книгу / Кітапты оқыған пайдаланушы
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Книга, которую читали / Оқылған кітап
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    /**
     * Дата и время начала чтения / Оқуды бастаған күн мен уақыт
     */
    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    /**
     * Дата и время окончания чтения / Оқуды аяқтаған күн мен уақыт
     * Может быть null если книга еще не дочитана
     */
    @Column(name = "finished_at")
    private LocalDateTime finishedAt;

    /**
     * Количество прочитанных страниц / Оқылған беттер саны
     */
    @Column(name = "pages_read")
    @Builder.Default
    private Integer pagesRead = 0;

    /**
     * Общее время чтения в минутах / Жалпы оқу уақыты минуттармен
     * Может быть приблизительным
     */
    @Column(name = "reading_time_minutes")
    @Builder.Default
    private Long readingTimeMinutes = 0L;

    /**
     * Была ли книга прочитана до конца / Кітап соңына дейін оқылды ма
     */
    @Column(name = "completed", nullable = false)
    @Builder.Default
    private Boolean completed = false;

    /**
     * Оценка книги после прочтения (1-5) / Оқып болғаннан кейін кітапқа баға (1-5)
     */
    @Column(name = "rating")
    private Integer rating;

    /**
     * Отзыв пользователя о книге / Кітап туралы пайдаланушының пікірі
     */
    @Column(name = "review", length = 2000, columnDefinition = "TEXT")
    private String review;

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ / КӨМЕКШІ ӘДІСТЕР ==========

    /**
     * Завершить чтение книги / Кітапты оқуды аяқтау
     */
    public void finishReading() {
        this.finishedAt = LocalDateTime.now();
        this.completed = true;
        calculateReadingTime();
    }

    /**
     * Рассчитать время чтения / Оқу уақытын есептеу
     * Вычисляет разницу между началом и окончанием чтения
     */
    public void calculateReadingTime() {
        if (startedAt != null && finishedAt != null) {
            Duration duration = Duration.between(startedAt, finishedAt);
            this.readingTimeMinutes = duration.toMinutes();
        }
    }

    /**
     * Получить время чтения в читаемом формате / Оқу уақытын оқылатын форматта алу
     * 
     * @return строка вида "2 часа 30 минут" или "45 минут"
     */
    public String getFormattedReadingTime() {
        if (readingTimeMinutes == null || readingTimeMinutes == 0) {
            return "Не указано / Көрсетілмеген";
        }

        long hours = readingTimeMinutes / 60;
        long minutes = readingTimeMinutes % 60;

        if (hours > 0) {
            return hours + " ч. " + minutes + " мин. / " + hours + " сағ. " + minutes + " мин.";
        } else {
            return minutes + " мин. / " + minutes + " минут";
        }
    }

    /**
     * Проверить завершено ли чтение / Оқу аяқталды ма тексеру
     * 
     * @return true если книга прочитана до конца
     */
    public boolean isCompleted() {
        return completed != null && completed;
    }

    /**
     * Проверить оставлен ли отзыв / Пікір қалдырылды ма тексеру
     * 
     * @return true если отзыв написан
     */
    public boolean hasReview() {
        return review != null && !review.trim().isEmpty();
    }

    /**
     * Проверить оценена ли книга / Кітап бағаланды ма тексеру
     * 
     * @return true если оценка поставлена
     */
    public boolean hasRating() {
        return rating != null && rating >= 1 && rating <= 5;
    }

    /**
     * Получить прогресс чтения в процентах / Оқу прогресін пайызбен алу
     * 
     * @param totalPages общее количество страниц книги
     * @return процент прочитанного
     */
    public int getProgressPercentage(int totalPages) {
        if (totalPages <= 0 || pagesRead == null) {
            return 0;
        }
        return Math.min(100, (pagesRead * 100) / totalPages);
    }

    /**
     * Получить статус чтения / Оқу мәртебесін алу
     * 
     * @param language код языка
     * @return статус в виде строки
     */
    public String getStatus(String language) {
        if (completed) {
            return "kz".equalsIgnoreCase(language) 
                ? "✅ Оқып бітірілді" 
                : "✅ Прочитано";
        } else if (finishedAt == null && startedAt != null) {
            return "kz".equalsIgnoreCase(language) 
                ? "📖 Оқылып жатыр" 
                : "📖 Читается";
        } else {
            return "kz".equalsIgnoreCase(language) 
                ? "⏸️ Тоқтатылды" 
                : "⏸️ Приостановлено";
        }
    }

    /**
     * Получить продолжительность чтения в днях / Оқу ұзақтығын күндермен алу
     * 
     * @return количество дней между началом и окончанием
     */
    public long getDurationInDays() {
        if (startedAt == null) {
            return 0;
        }
        LocalDateTime endTime = finishedAt != null ? finishedAt : LocalDateTime.now();
        return Duration.between(startedAt, endTime).toDays();
    }

    @Override
    public String toString() {
        return "ReadingHistory{" +
                "id=" + getId() +
                ", userId=" + (user != null ? user.getId() : null) +
                ", bookId=" + (book != null ? book.getId() : null) +
                ", startedAt=" + startedAt +
                ", finishedAt=" + finishedAt +
                ", pagesRead=" + pagesRead +
                ", completed=" + completed +
                ", rating=" + rating +
                '}';
    }
}
