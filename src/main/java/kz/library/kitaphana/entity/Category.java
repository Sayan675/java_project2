package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

/**
 * Сущность категории книг / Кітап санатының сутты
 * 
 * Представляет категорию или жанр книг в системе
 * Жүйедегі кітап санатын немесе жанрын білдіреді
 */
@Entity
@Table(name = "categories", uniqueConstraints = {
    @UniqueConstraint(columnNames = "name_ru")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Category extends BaseEntity {

    /**
     * Название категории на русском / Санат атауы орыс тілінде
     */
    @NotBlank(message = "Название категории не может быть пустым")
    @Size(min = 2, max = 100, message = "Название должно быть от 2 до 100 символов")
    @Column(name = "name_ru", nullable = false, unique = true, length = 100)
    private String nameRu;

    /**
     * Название категории на казахском / Санат атауы қазақ тілінде
     */
    @NotBlank(message = "Санат атауы бос болмауы керек")
    @Size(min = 2, max = 100)
    @Column(name = "name_kz", nullable = false, length = 100)
    private String nameKz;

    /**
     * Описание категории на русском / Санат сипаттамасы орыс тілінде
     */
    @Column(name = "description_ru", length = 500)
    private String descriptionRu;

    /**
     * Описание категории на казахском / Санат сипаттамасы қазақ тілінде
     */
    @Column(name = "description_kz", length = 500)
    private String descriptionKz;

    /**
     * Код категории для использования в URL / URL-де қолдануға арналған санат коды
     * Например: "fiction", "science", "history"
     */
    @NotBlank
    @Column(name = "code", nullable = false, unique = true, length = 50)
    private String code;

    /**
     * Иконка категории (эмодзи или CSS класс) / Санат иконкасы (эмодзи немесе CSS класы)
     */
    @Column(name = "icon", length = 50)
    @Builder.Default
    private String icon = "📚";

    /**
     * Количество книг в категории / Санаттағы кітаптар саны
     */
    @Column(name = "book_count")
    @Builder.Default
    private Long bookCount = 0L;

    /**
     * Активна ли категория / Санат белсенді ме
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean active = true;

    /**
     * Порядок отображения / Көрсету реті
     */
    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ / КӨМЕКШІ ӘДІСТЕР ==========

    /**
     * Получить название категории на выбранном языке
     * Таңдалған тілде санат атауын алу
     * 
     * @param language код языка ("ru" или "kz")
     * @return название категории
     */
    public String getName(String language) {
        return "kz".equalsIgnoreCase(language) ? nameKz : nameRu;
    }

    /**
     * Получить описание категории на выбранном языке
     * Таңдалған тілде санат сипаттамасын алу
     * 
     * @param language код языка
     * @return описание категории
     */
    public String getDescription(String language) {
        if ("kz".equalsIgnoreCase(language) && descriptionKz != null) {
            return descriptionKz;
        }
        return descriptionRu != null ? descriptionRu : "";
    }

    /**
     * Увеличить счетчик книг / Кітаптар санағышын арттыру
     */
    public void incrementBookCount() {
        this.bookCount++;
    }

    /**
     * Уменьшить счетчик книг / Кітаптар санағышын азайту
     */
    public void decrementBookCount() {
        if (this.bookCount > 0) {
            this.bookCount--;
        }
    }

    /**
     * Получить полное отображение с иконкой / Иконкамен толық көрсетуді алу
     * 
     * @param language код языка
     * @return строка с иконкой и названием
     */
    public String getFullDisplay(String language) {
        return icon + " " + getName(language);
    }

    @Override
    public String toString() {
        return "Category{" +
                "id=" + getId() +
                ", nameRu='" + nameRu + '\'' +
                ", nameKz='" + nameKz + '\'' +
                ", code='" + code + '\'' +
                ", bookCount=" + bookCount +
                ", active=" + active +
                '}';
    }
}
