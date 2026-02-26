package kz.library.kitaphana.dto;

import kz.library.kitaphana.entity.UserRole;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * DTO для отображения информации о пользователе / Пайдаланушы туралы ақпаратты көрсету үшін DTO
 * 
 * Используется для передачи данных о пользователе (без пароля!)
 * Пайдаланушы туралы деректерді беру үшін қолданылады (құпия сөзсіз!)
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDto {

    /**
     * ID пользователя / Пайдаланушы ID-і
     */
    private Long id;

    /**
     * Email / Email
     */
    private String email;

    /**
     * Имя / Аты
     */
    private String firstName;

    /**
     * Фамилия / Тегі
     */
    private String lastName;

    /**
     * Полное имя / Толық аты
     */
    private String fullName;

    /**
     * Роль / Рөл
     */
    private UserRole role;

    /**
     * Предпочитаемый язык / Таңдаулы тіл
     */
    private String preferredLanguage;

    /**
     * Активен ли аккаунт / Аккаунт белсенді ме
     */
    private Boolean enabled;

    /**
     * Дата регистрации / Тіркелген күні
     */
    private LocalDateTime createdAt;

    /**
     * Количество книг в библиотеке / Кітапханадағы кітаптар саны
     */
    private Long booksCount;

    /**
     * Количество прочитанных книг / Оқылған кітаптар саны
     */
    private Long completedBooksCount;

    /**
     * Является ли администратором / Әкімші ме
     */
    private Boolean isAdmin;
}
