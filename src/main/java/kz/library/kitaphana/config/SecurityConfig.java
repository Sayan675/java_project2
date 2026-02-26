package kz.library.kitaphana.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Конфигурация Spring Security / Spring Security конфигурациясы
 * 
 * Настраивает безопасность приложения:
 * - Аутентификацию и авторизацию пользователей
 * - Защиту endpoints
 * - Шифрование паролей
 * 
 * Қосымша қауіпсіздігін баптайды:
 * - Пайдаланушыларды аутентификациялау және авторизациялау
 * - Endpoints қорғау
 * - Құпия сөздерді шифрлау
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity(securedEnabled = true, jsr250Enabled = true)
public class SecurityConfig {

    // Не нужны зависимости! Spring Security автоматически найдет:
    // - UserDetailsService bean (UserService)
    // - PasswordEncoder bean (PasswordEncoderConfig)
    // Циклическая зависимость полностью устранена! ✅

    /**
     * Настройка цепочки фильтров безопасности / Қауіпсіздік сүзгілері тізбегін баптау
     * 
     * Это основная конфигурация Spring Security
     * Бұл Spring Security-дің негізгі конфигурациясы
     * 
     * @param http HttpSecurity объект для конфигурации
     * @return сконфигурированная цепочка фильтров
     * @throws Exception если произошла ошибка конфигурации
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Отключаем CSRF для упрощения (в продакшене нужно включить!)
            // CSRF-ті өшіреміз жеңілдету үшін (продакшенде қосу керек!)
            .csrf(AbstractHttpConfigurer::disable)
            
            // Настройка правил доступа к URL / URL-ге қатынас ережелерін баптау
            .authorizeHttpRequests(auth -> auth
                // === ПУБЛИЧНЫЕ СТРАНИЦЫ / АШЫҚ БЕТТЕР ===
                // Доступны всем без авторизации / Барлығына авторизациясыз қолжетімді
                .requestMatchers(
                    "/",                        // Главная страница / Басты бет
                    "/home",                    // Главная / Басты
                    "/about",                   // О нас / Біз туралы
                    "/contact",                 // Контакты / Байланыс
                    "/login",                   // Страница входа / Кіру беті
                    "/register",                // Страница регистрации / Тіркелу беті
                    "/api/auth/register",       // Регистрация API / Тіркелу API
                    "/api/auth/login",          // Вход API / Кіру API
                    "/api/books/search/**",     // Поиск книг / Кітаптарды іздеу
                    "/api/books/details/**",    // Детали книги / Кітап деректері
                    "/api/books/popular",       // Популярные книги / Танымал кітаптар
                    "/api/books/recent",        // Новые книги / Жаңа кітаптар
                    "/api/books/statistics",    // Статистика / Статистика
                    "/api/categories/**",       // Категории / Санаттар
                    "/css/**",                  // CSS файлы
                    "/js/**",                   // JavaScript файлы
                    "/images/**",               // Изображения / Суреттер
                    "/favicon.ico",             // Иконка сайта
                    "/error",                   // Страница ошибки / Қате беті
                    "/access-denied",           // Доступ запрещен / Қатынау тыйым салынған
                    "/api/public/**"            // Публичный API
                ).permitAll()
                
                // === СТРАНИЦЫ ДЛЯ АУТЕНТИФИЦИРОВАННЫХ ПОЛЬЗОВАТЕЛЕЙ / АУТЕНТИФИКАЦИЯЛАНҒАН ПАЙДАЛАНУШЫЛАР ҮШІН ===
                // Требуется авторизация / Авторизация қажет
                .requestMatchers(
                    "/api/user/**",             // Профиль пользователя / Пайдаланушы профилі
                    "/api/library/**",          // Личная библиотека / Жеке кітапхана
                    "/api/reading/**",          // История чтения / Оқу тарихы
                    "/profile",                 // Страница профиля / Профиль беті
                    "/library",                 // Библиотека / Кітапхана
                    "/favorites"                // Избранное / Таңдаулы
                ).authenticated()
                
                // === СТРАНИЦЫ ТОЛЬКО ДЛЯ АДМИНИСТРАТОРОВ / ТЕК ӘКІМШІЛЕР ҮШІН ===
                // Требуется роль ADMIN / ADMIN рөлі қажет
                .requestMatchers(
                    "/api/admin/**",            // Админ панель / Әкімші панелі
                    "/admin/**"                 // Административные страницы / Әкімшілік беттер
                ).hasRole("ADMIN")
                
                // Все остальные запросы требуют аутентификации
                // Қалған барлық сұраныстар аутентификацияны талап етеді
                .anyRequest().authenticated()
            )
            
            // Настройка формы входа / Кіру формасын баптау
            .formLogin(form -> form
                .loginPage("/login")                    // Страница входа / Кіру беті
                .loginProcessingUrl("/login")           // URL обработки входа (POST /login) / Кіруді өңдеу URL-і
                .defaultSuccessUrl("/", true)           // Куда перенаправить после успешного входа
                .failureUrl("/login?error=true")        // Куда перенаправить при ошибке
                .usernameParameter("username")          // Имя параметра для username (email)
                .passwordParameter("password")          // Имя параметра для пароля
                .permitAll()                            // Страница входа доступна всем
            )
            
            // Настройка выхода / Шығуды баптау
            .logout(logout -> logout
                .logoutUrl("/logout")                   // URL для выхода / Шығу URL-і
                .logoutSuccessUrl("/?logout=true")      // Куда перенаправить после выхода
                .invalidateHttpSession(true)            // Удалить сессию / Сессияны жою
                .deleteCookies("JSESSIONID")            // Удалить cookies
                .permitAll()
            )
            
            // Настройка "Запомнить меня" / "Есте сақтау" баптау
            .rememberMe(remember -> remember
                .key("OnlineKitaphanaRememberMeKey2024") // Секретный ключ / Құпия кілт
                .tokenValiditySeconds(7 * 24 * 60 * 60)  // 7 дней / 7 күн
                .rememberMeParameter("rememberMe")       // Имя параметра
            )
            
            // Настройка обработки исключений / Қателерді өңдеуді баптау
            .exceptionHandling(exception -> exception
                .accessDeniedPage("/access-denied")     // Страница "Доступ запрещен"
            )
            
            // Настройка управления сессиями / Сессияларды басқаруды баптау
            .sessionManagement(session -> session
                .maximumSessions(1)                     // Максимум 1 сессия на пользователя
                .maxSessionsPreventsLogin(false)        // Новая сессия вытесняет старую
            );

        return http.build();
    }

    /**
     * Authentication Manager - менеджер аутентификации
     * Аутентификация менеджері
     * 
     * Управляет процессом аутентификации
     * Аутентификация процесін басқарады
     * 
     * @param config конфигурация аутентификации
     * @return AuthenticationManager
     * @throws Exception если произошла ошибка
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
