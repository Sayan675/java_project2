package kz.library.kitaphana.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Конфигурация PasswordEncoder / PasswordEncoder конфигурациясы
 * 
 * Вынесен в отдельный класс чтобы разорвать циклическую зависимость:
 * SecurityConfig → UserService → PasswordEncoder → SecurityConfig ❌
 * 
 * Теперь:
 * UserService → PasswordEncoderConfig.passwordEncoder() ✅
 * SecurityConfig → UserService ✅
 * Нет цикла! ✅
 * 
 * BCrypt - один из самых безопасных алгоритмов шифрования паролей
 * BCrypt - құпия сөздерді шифрлаудың ең қауіпсіз алгоритмдерінің бірі
 */
@Configuration
public class PasswordEncoderConfig {

    /**
     * Bean для шифрования паролей / Құпия сөздерді шифрлау үшін Bean
     * 
     * Используем BCrypt с 12 раундами (хороший баланс безопасности и производительности)
     * BCrypt-ті 12 раундпен қолданамыз (қауіпсіздік пен өнімділіктің жақсы балансы)
     * 
     * @return BCryptPasswordEncoder
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        // 12 rounds - оптимальный уровень для современных систем
        // 12 раунд - қазіргі жүйелер үшін оңтайлы деңгей
        return new BCryptPasswordEncoder(12);
    }
}
