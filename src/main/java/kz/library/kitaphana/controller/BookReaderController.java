package kz.library.kitaphana.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Контроллер для встроенного просмотра книг / Кітаптарды ішкі қарау контроллері
 * 
 * Отображает книги из OpenLibrary в встроенном просмотрщике
 * OpenLibrary кітаптарын ішкі қарау құралында көрсетеді
 */
@Controller
@RequestMapping("/reader")
@Slf4j
public class BookReaderController {

    /**
     * Отобразить страницу чтения книги / Кітапты оқу бетін көрсету
     * 
     * GET /reader/{workId}
     * 
     * @param workId ID работы из OpenLibrary (например: OL45804W)
     * @param model модель для передачи данных в представление
     * @return имя шаблона
     */
    @GetMapping("/{workId}")
    public String readBook(@PathVariable String workId, Model model) {
        log.info("📖 Открытие книги для чтения: workId={}", workId);
        
        model.addAttribute("workId", workId);
        
        return "book-reader";
    }
}
