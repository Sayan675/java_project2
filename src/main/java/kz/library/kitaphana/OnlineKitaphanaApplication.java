package kz.library.kitaphana;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Главный класс приложения "Онлайн Кітапхана" - Электронная Библиотека
 * Бас қосымша класы "Онлайн Кітапхана" - Электрондық кітапхана
 * 
 * @SpringBootApplication - это комбинация трех аннотаций:
 *   - @Configuration: указывает, что класс содержит Spring конфигурацию
 *   - @EnableAutoConfiguration: автоматически настраивает Spring Boot
 *   - @ComponentScan: сканирует пакет на наличие компонентов Spring
 *   
 * @EnableCaching - включает поддержку кеширования (@Cacheable)
 * @EnableJpaAuditing - включает автоматическое заполнение полей @CreatedDate, @LastModifiedDate
 * 
 * @author Онлайн Кітапхана Team
 * @version 1.0.0
 * @since 2024
 */
@SpringBootApplication
@EnableCaching  // Включаем кеширование для оптимизации запросов к API
@EnableJpaAuditing  // Включаем аудит для автоматического заполнения дат создания/обновления
public class OnlineKitaphanaApplication {

    /**
     * Точка входа в приложение / Қосымшаға кіру нүктесі
     * 
     * @param args аргументы командной строки / командалық жолдың аргументтері
     */
    public static void main(String[] args) {
        // Запускаем Spring Boot приложение / Spring Boot қосымшасын іске қосамыз
        SpringApplication.run(OnlineKitaphanaApplication.class, args);
        
        System.out.println("\n" +
                "╔══════════════════════════════════════════════════════════════╗\n" +
                "║                                                              ║\n" +
                "║        🎓 ОНЛАЙН КІТАПХАНА / ONLINE LIBRARY 📚               ║\n" +
                "║                                                              ║\n" +
                "║        Электронная библиотека для чтения и скачивания книг   ║\n" +
                "║        Кітаптарды оқуға және жүктеп алуға арналған          ║\n" +
                "║        онлайн кітапхана                                      ║\n" +
                "║                                                              ║\n" +
                "║        🌐 URL: http://localhost:8080                         ║\n" +
                "║        📖 Документация: http://localhost:8080/api/docs       ║\n" +
                "║                                                              ║\n" +
                "║        ✅ Приложение успешно запущено!                       ║\n" +
                "║        ✅ Қосымша сәтті іске қосылды!                        ║\n" +
                "║                                                              ║\n" +
                "╚══════════════════════════════════════════════════════════════╝\n");
    }
}
