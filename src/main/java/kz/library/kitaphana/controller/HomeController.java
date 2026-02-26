package kz.library.kitaphana.controller;

import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.entity.UserLibrary;
import kz.library.kitaphana.service.UserLibraryService;
import kz.library.kitaphana.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

/**
 * Контроллер для главной страницы / Басты бет контроллері
 * 
 * Обрабатывает запросы на главную страницу и передает информацию о пользователе
 */
@Controller
@Slf4j
@RequiredArgsConstructor
public class HomeController {

    private final UserLibraryService userLibraryService;
    private final UserService userService;

    /**
     * Получить текущего пользователя с полным ID из базы данных
     * 
     * @return User с полными данными или null
     */
    private User getCurrentUserFromDatabase() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication != null && authentication.isAuthenticated() 
                && !"anonymousUser".equals(authentication.getPrincipal())) {
            User sessionUser = (User) authentication.getPrincipal();
            return userService.getUserByEmail(sessionUser.getEmail()).orElse(null);
        }
        return null;
    }

    /**
     * Главная страница / Басты бет
     * 
     * @param model модель для передачи данных в шаблон
     * @return имя шаблона
     */
    @GetMapping("/")
    public String home(Model model) {
        log.info("📄 Запрос главной страницы");
        
        User user = getCurrentUserFromDatabase();
        
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("isAuthenticated", true);
            log.info("✅ Пользователь авторизован: {}", user.getEmail());
        } else {
            model.addAttribute("isAuthenticated", false);
            log.info("❌ Пользователь не авторизован");
        }
        
        return "index";
    }
    
    /**
     * Страница входа / Кіру беті
     * 
     * @return имя шаблона
     */
    @GetMapping("/login")
    public String login() {
        log.info("📄 Запрос страницы входа");
        return "login";
    }
    
    /**
     * Страница регистрации / Тіркелу беті
     * 
     * @return имя шаблона
     */
    @GetMapping("/register")
    public String register() {
        log.info("📄 Запрос страницы регистрации");
        return "register";
    }
    
    /**
     * Страница профиля / Профиль беті
     * 
     * @param model модель для передачи данных
     * @return имя шаблона
     */
    @GetMapping("/profile")
    public String profile(Model model) {
        log.info("📄 Запрос страницы профиля");
        
        User user = getCurrentUserFromDatabase();
        
        if (user != null) {
            model.addAttribute("user", user);
            
            // Загружаем избранные книги
            try {
                List<UserLibrary> favoriteBooks = userLibraryService.getFavoriteBooks(user.getId());
                model.addAttribute("favoriteBooks", favoriteBooks);
                log.info("✅ Профиль пользователя: {}, избранных книг: {}", user.getEmail(), favoriteBooks.size());
            } catch (Exception e) {
                log.error("❌ Ошибка загрузки избранных книг: {}", e.getMessage());
                model.addAttribute("favoriteBooks", List.of());
            }
            
            return "profile";
        } else {
            log.warn("⚠️ Попытка доступа к профилю без авторизации");
            return "redirect:/login";
        }
    }
    
    /**
     * Страница книг / Кітаптар беті
     * 
     * @param model модель для передачи данных
     * @return имя шаблона
     */
    @GetMapping("/books")
    public String books(Model model) {
        log.info("📄 Запрос страницы книг");
        
        User user = getCurrentUserFromDatabase();
        
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("isAuthenticated", true);
            log.info("✅ Пользователь авторизован: {}", user.getEmail());
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        
        return "books";
    }
    
    /**
     * Страница деталей книги / Кітап туралы толық ақпарат
     * 
     * @param model модель для передачи данных
     * @return имя шаблона
     */
    @GetMapping("/book-details")
    public String bookDetails(Model model) {
        log.info("📄 Запрос страницы деталей книги");
        
        User user = getCurrentUserFromDatabase();
        
        if (user != null) {
            model.addAttribute("user", user);
            model.addAttribute("isAuthenticated", true);
            log.info("✅ Пользователь авторизован: {}", user.getEmail());
        } else {
            model.addAttribute("isAuthenticated", false);
        }
        
        return "book-details";
    }
}
