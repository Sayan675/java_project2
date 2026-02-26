package kz.library.kitaphana.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для регистрации нового пользователя / Жаңа пайдаланушыны тіркеу үшін DTO
 * 
 * Используется для передачи данных при регистрации
 * Тіркеу кезінде деректерді беру үшін қолданылады
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegistrationDto {

    /**
     * Email пользователя / Пайдаланушының email-і
     */
    @NotBlank(message = "Email не может быть пустым / Email бос болмауы керек")
    @Email(message = "Неверный формат email / Email форматы дұрыс емес")
    private String email;

    /**
     * Пароль / Құпия сөз
     */
    @NotBlank(message = "Пароль не может быть пустым / Құпия сөз бос болмауы керек")
    @Size(min = 6, max = 100, message = "Пароль должен быть от 6 до 100 символов / Құпия сөз 6-дан 100-ге дейін таңба болуы керек")
    private String password;

    /**
     * Подтверждение пароля / Құпия сөзді растау
     */
    @NotBlank(message = "Подтверждение пароля не может быть пустым / Құпия сөзді растау бос болмауы керек")
    private String confirmPassword;

    /**
     * Имя / Ат
     */
    @NotBlank(message = "Имя не может быть пустым / Ат бос болмауы керек")
    @Size(min = 2, max = 50, message = "Имя должно быть от 2 до 50 символов")
    private String firstName;

    /**
     * Фамилия / Тегі
     */
    @NotBlank(message = "Фамилия не может быть пустой / Тегі бос болмауы керек")
    @Size(min = 2, max = 50, message = "Фамилия должна быть от 2 до 50 символов")
    private String lastName;

    /**
     * Предпочитаемый язык / Таңдаулы тіл
     * "ru" - русский, "kz" - казахский
     */
    @Builder.Default
    private String preferredLanguage = "ru";

    /**
     * Проверить совпадают ли пароли / Құпия сөздер сәйкес келе ме тексеру
     * 
     * @return true если пароли совпадают
     */
    public boolean isPasswordsMatch() {
        return password != null && password.equals(confirmPassword);
    }
}
