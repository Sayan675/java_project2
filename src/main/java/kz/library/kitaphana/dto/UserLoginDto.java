package kz.library.kitaphana.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO для входа пользователя в систему / Жүйеге кіру үшін DTO
 * 
 * Используется для аутентификации пользователя
 * Пайдаланушыны аутентификациялау үшін қолданылады
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserLoginDto {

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
    private String password;

    /**
     * Запомнить меня / Мені есте сақта
     */
    @Builder.Default
    private Boolean rememberMe = false;
}
