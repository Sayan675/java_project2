package kz.library.kitaphana.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Веб-конфигурация приложения / Қосымшаның веб-конфигурациясы
 * 
 * Настраивает:
 * - CORS (Cross-Origin Resource Sharing)
 * - Обработку статических ресурсов
 * - View controllers для простых страниц
 * - WebClient для HTTP запросов
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    /**
     * Настройка CORS / CORS баптау
     * 
     * Разрешает запросы с других доменов (для фронтенда на другом порту)
     * Басқа доменнен сұраныстарға рұқсат береді
     * 
     * @param registry реестр CORS
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")  // Применяется ко всем API endpoints
                .allowedOrigins(
                    "http://localhost:3000",    // React dev server
                    "http://localhost:4200",    // Angular dev server
                    "http://localhost:8080"     // Тот же сервер
                )
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);  // Кеширование preflight запросов на 1 час
    }

    /**
     * Настройка статических ресурсов / Статикалық ресурстарды баптау
     * 
     * Определяет где искать CSS, JS, изображения и другие статические файлы
     * CSS, JS, суреттер және басқа статикалық файлдарды қайдан іздеу керектігін анықтайды
     * 
     * @param registry реестр обработчиков ресурсов
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // CSS файлы / CSS файлдары
        registry.addResourceHandler("/css/**")
                .addResourceLocations("classpath:/static/css/")
                .setCachePeriod(3600);  // Кеширование на 1 час

        // JavaScript файлы / JavaScript файлдары
        registry.addResourceHandler("/js/**")
                .addResourceLocations("classpath:/static/js/")
                .setCachePeriod(3600);

        // Изображения / Суреттер
        registry.addResourceHandler("/images/**")
                .addResourceLocations("classpath:/static/images/")
                .setCachePeriod(86400);  // Кеширование на 1 день

        // Favicon
        registry.addResourceHandler("/favicon.ico")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(86400);

        // Все остальные статические ресурсы
        registry.addResourceHandler("/static/**")
                .addResourceLocations("classpath:/static/")
                .setCachePeriod(3600);
    }

    /**
     * Настройка простых view controllers / Қарапайым view контроллерлерін баптау
     * 
     * Для страниц которым не нужна специальная логика
     * Арнайы логика қажет емес беттер үшін
     * 
     * @param registry реестр view controllers
     */
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // Главная страница / Басты бет
        registry.addViewController("/").setViewName("index");
        
        // Страница входа / Кіру беті
        registry.addViewController("/login").setViewName("login");
        
        // Страница регистрации / Тіркелу беті
        registry.addViewController("/register").setViewName("register");
        
        // Страница "Доступ запрещен" / "Қатынау тыйым салынған" беті
        registry.addViewController("/access-denied").setViewName("access-denied");
        
        // Страница ошибки / Қате беті
        registry.addViewController("/error").setViewName("error");
    }

    /**
     * WebClient bean для HTTP запросов / HTTP сұраныстар үшін WebClient bean
     * 
     * Используется для запросов к внешним API (Open Library)
     * Сыртқы API-ге сұраныстар үшін қолданылады (Open Library)
     * 
     * @return WebClient.Builder
     */
    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .codecs(configurer -> configurer
                    .defaultCodecs()
                    .maxInMemorySize(16 * 1024 * 1024)  // 16MB buffer для больших ответов
                );
    }
}
