package kz.library.kitaphana.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Сущность пользователя системы / Жүйе пайдаланушысының сутты
 * 
 * Представляет пользователя в системе онлайн библиотеки
 * Онлайн кітапхана жүйесіндегі пайдаланушыны білдіреді
 * 
 * Реализует UserDetails для интеграции со Spring Security
 * 
 * @Entity - указывает что это JPA сущность
 * @Table - настройка таблицы в БД
 */
@Entity
@Table(name = "users", uniqueConstraints = {
    @UniqueConstraint(columnNames = "email")  // Email должен быть уникальным
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User extends BaseEntity implements UserDetails {

    /**
     * Email пользователя (используется для входа) / Пайдаланушының email-і (кіру үшін қолданылады)
     * 
     * @NotBlank - не может быть пустым
     * @Email - должен быть валидным email адресом
     * @Column(unique = true) - должен быть уникальным в БД
     */
    @NotBlank(message = "Email не может быть пустым / Email бос болмауы керек")
    @Email(message = "Неверный формат email / Email форматы дұрыс емес")
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    /**
     * Зашифрованный пароль / Шифрланған құпия сөз
     * Хранится в виде BCrypt hash (например, $2a$10$...)
     * 
     * @NotBlank - не может быть пустым
     * @Size - минимальная длина пароля
     */
    @NotBlank(message = "Пароль не может быть пустым / Құпия сөз бос болмауы керек")
    @Column(nullable = false, length = 255)
    private String password;

    /**
     * Имя пользователя / Пайдаланушының аты
     */
    @NotBlank(message = "Имя не может быть пустым / Ат бос болмауы керек")
    @Size(min = 2, max = 50, message = "Имя должно быть от 2 до 50 символов")
    @Column(name = "first_name", nullable = false, length = 50)
    private String firstName;

    /**
     * Фамилия пользователя / Пайдаланушының тегі
     */
    @NotBlank(message = "Фамилия не может быть пустой / Тегі бос болмауы керек")
    @Size(min = 2, max = 50, message = "Фамилия должна быть от 2 до 50 символов")
    @Column(name = "last_name", nullable = false, length = 50)
    private String lastName;

    /**
     * Роль пользователя в системе / Жүйедегі пайдаланушы рөлі
     * USER - обычный пользователь
     * ADMIN - администратор
     * 
     * @Enumerated(EnumType.STRING) - сохраняется как строка в БД
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private UserRole role = UserRole.USER;

    /**
     * Предпочитаемый язык интерфейса / Интерфейстің таңдалған тілі
     * "ru" - русский
     * "kz" - казахский
     */
    @Column(name = "preferred_language", length = 5)
    @Builder.Default
    private String preferredLanguage = "ru";

    /**
     * Активен ли аккаунт / Аккаунт белсенді ме
     * false - пользователь не может войти в систему
     */
    @Column(nullable = false)
    @Builder.Default
    private Boolean enabled = true;

    /**
     * Не заблокирован ли аккаунт / Аккаунт бұғатталмаған ба
     * false - аккаунт временно заблокирован
     */
    @Column(name = "account_non_locked", nullable = false)
    @Builder.Default
    private Boolean accountNonLocked = true;

    /**
     * Личная библиотека пользователя / Пайдаланушының жеке кітапханасы
     * @OneToMany - один пользователь может иметь много книг в библиотеке
     * mappedBy - указывает поле в UserLibrary которое владеет связью
     * cascade - операции каскадно применяются к связанным сущностям
     * orphanRemoval - удаляет записи если они удалены из коллекции
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<UserLibrary> library = new HashSet<>();

    /**
     * История чтения пользователя / Пайдаланушының оқу тарихы
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ReadingHistory> readingHistory = new HashSet<>();

    // ========== МЕТОДЫ ДЛЯ SPRING SECURITY / SPRING SECURITY ҮШІН ӘДІСТЕР ==========

    /**
     * Возвращает права (роли) пользователя для Spring Security
     * Пайдаланушының құқықтарын (рөлдерін) қайтарады
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return Collections.singleton(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    /**
     * Возвращает имя пользователя для Spring Security (используем email)
     * Spring Security үшін пайдаланушы атын қайтарады (email пайдаланамыз)
     */
    @Override
    public String getUsername() {
        return email;
    }

    /**
     * Аккаунт не истек / Аккаунт мерзімі өтпеген
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    /**
     * Аккаунт не заблокирован / Аккаунт бұғатталмаған
     */
    @Override
    public boolean isAccountNonLocked() {
        return accountNonLocked;
    }

    /**
     * Учетные данные не истекли / Есептік деректер мерзімі өтпеген
     */
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    /**
     * Аккаунт активен / Аккаунт белсенді
     */
    @Override
    public boolean isEnabled() {
        return enabled;
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ / КӨМЕКШІ ӘДІСТЕР ==========

    /**
     * Получить полное имя пользователя / Пайдаланушының толық атын алу
     * 
     * @return "Имя Фамилия"
     */
    public String getFullName() {
        return firstName + " " + lastName;
    }

    /**
     * Проверить является ли пользователь администратором
     * Пайдаланушы әкімші екенін тексеру
     * 
     * @return true если роль ADMIN
     */
    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }

    /**
     * Добавить книгу в личную библиотеку / Жеке кітапханаға кітап қосу
     * 
     * @param userLibrary запись о книге в библиотеке
     */
    public void addToLibrary(UserLibrary userLibrary) {
        library.add(userLibrary);
        userLibrary.setUser(this);
    }

    /**
     * Удалить книгу из личной библиотеки / Жеке кітапханадан кітапты жою
     * 
     * @param userLibrary запись о книге в библиотеке
     */
    public void removeFromLibrary(UserLibrary userLibrary) {
        library.remove(userLibrary);
        userLibrary.setUser(null);
    }

    /**
     * Добавить запись в историю чтения / Оқу тарихына жазба қосу
     * 
     * @param history запись истории
     */
    public void addToReadingHistory(ReadingHistory history) {
        readingHistory.add(history);
        history.setUser(this);
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + getId() +
                ", email='" + email + '\'' +
                ", firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", role=" + role +
                ", preferredLanguage='" + preferredLanguage + '\'' +
                ", enabled=" + enabled +
                '}';
    }
}
