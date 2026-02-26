package kz.library.kitaphana.config;

import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.TimeUnit;

/**
 * Конфигурация кеширования / Кэштеу конфигурациясы
 * 
 * Настраивает Caffeine Cache для оптимизации производительности
 * Өнімділікті оңтайландыру үшін Caffeine Cache баптайды
 * 
 * Кеширование используется для:
 * - Результатов поиска книг в Open Library
 * - Списка категорий
 * - Популярных книг
 * 
 * Кэштеу мыналар үшін қолданылады:
 * - Open Library-де кітаптарды іздеу нәтижелері
 * - Санаттар тізімі
 * - Танымал кітаптар
 */
@Configuration
@EnableCaching
public class CacheConfig {

    /**
     * Настройка Cache Manager / Cache Manager баптау
     * 
     * Создает и конфигурирует менеджер кеша с Caffeine
     * Caffeine-мен кэш менеджерін жасайды және баптайды
     * 
     * @return CacheManager
     */
    @Bean
    public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager(
            "books",           // Кеш для книг / Кітаптар үшін кэш
            "categories",      // Кеш для категорий / Санаттар үшін кэш
            "userLibrary"      // Кеш для библиотек пользователей / Пайдаланушы кітапханалары үшін кэш
        );
        
        cacheManager.setCaffeine(caffeineCacheBuilder());
        
        return cacheManager;
    }

    /**
     * Конфигурация Caffeine Cache Builder / Caffeine Cache Builder конфигурациясы
     * 
     * Настройки кеша:
     * - Максимальный размер: 1000 элементов
     * - Время жизни после записи: 1 час
     * - Время жизни после последнего обращения: 30 минут
     * - Запись статистики использования кеша
     * 
     * @return Caffeine builder
     */
    private Caffeine<Object, Object> caffeineCacheBuilder() {
        return Caffeine.newBuilder()
                // Максимальное количество элементов в кеше / Кэштегі максималды элементтер саны
                .maximumSize(1000)
                
                // Время жизни после записи / Жазғаннан кейін өмір сүру уақыты
                .expireAfterWrite(1, TimeUnit.HOURS)
                
                // Время жизни после последнего обращения / Соңғы қатынаудан кейін өмір сүру уақыты
                .expireAfterAccess(30, TimeUnit.MINUTES)
                
                // Включить статистику кеша / Кэш статистикасын қосу
                .recordStats()
                
                // Начальная емкость / Бастапқы сыйымдылық
                .initialCapacity(100);
    }
}
