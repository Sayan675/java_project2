package kz.library.kitaphana.external;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kz.library.kitaphana.dto.BookDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * Сервис для работы с Open Library API / Open Library API-мен жұмыс жасайтын қызмет
 * 
 * Open Library - это открытая библиотека с миллионами книг
 * Open Library - миллиондаған кітаптары бар ашық кітапхана
 * 
 * API документация: https://openlibrary.org/developers/api
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OpenLibraryService {

    private final WebClient.Builder webClientBuilder;
    private final ObjectMapper objectMapper;

    /**
     * URL базового API Open Library из конфигурации
     * Конфигурациядан Open Library негізгі API URL-і
     */
    @Value("${app.openlibrary.api.url:https://openlibrary.org}")
    private String openLibraryBaseUrl;

    @Value("${app.openlibrary.search.url:https://openlibrary.org/search.json}")
    private String searchUrl;

    @Value("${app.openlibrary.covers.url:https://covers.openlibrary.org/b}")
    private String coversUrl;

    @Value("${app.api.timeout:30}")
    private int apiTimeout;

    /**
     * Поиск книг в Open Library / Open Library-де кітаптарды іздеу
     * 
     * @param query поисковый запрос
     * @param limit максимальное количество результатов
     * @return список найденных книг
     */
    @Cacheable(value = "books", key = "#query + '_' + #limit")
    public List<BookDto> searchBooks(String query, int limit) {
        log.info("🔍 Поиск книг в Open Library: query='{}', limit={}", query, limit);

        try {
            WebClient webClient = webClientBuilder.build();

            // Формируем URL для поиска
            String url = String.format("%s?q=%s&limit=%d&fields=key,title,author_name,first_publish_year,isbn,cover_i,number_of_pages_median,language,publisher",
                    searchUrl, query.replace(" ", "+"), limit);

            log.debug("📡 Запрос к API: {}", url);

            // Выполняем HTTP GET запрос
            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiTimeout))
                    .block();

            // Парсим JSON ответ
            return parseSearchResponse(response);

        } catch (Exception e) {
            log.error("❌ Ошибка при поиске книг в Open Library: {}", e.getMessage(), e);
            return new ArrayList<>();
        }
    }

    /**
     * Получить детальную информацию о книге по её ID
     * ID бойынша кітап туралы толық ақпаратты алу
     * 
     * @param workId ID книги (например, "OL45804W")
     * @return детальная информация о книге
     */
    @Cacheable(value = "books", key = "#workId")
    public BookDto getBookDetails(String workId) {
        log.info("📖 Получение деталей книги: workId={}", workId);

        try {
            WebClient webClient = webClientBuilder.build();

            // Формируем URL для получения деталей
            String url = String.format("%s/works/%s.json", openLibraryBaseUrl, workId.replace("/works/", ""));

            log.debug("📡 Запрос деталей: {}", url);

            String response = webClient.get()
                    .uri(url)
                    .retrieve()
                    .bodyToMono(String.class)
                    .timeout(Duration.ofSeconds(apiTimeout))
                    .onErrorResume(e -> {
                        log.error("❌ Ошибка при получении деталей книги: {}", e.getMessage());
                        return Mono.empty();
                    })
                    .block();

            return parseBookDetails(response);

        } catch (Exception e) {
            log.error("❌ Ошибка при получении деталей книги: {}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * Получить URL обложки книги / Кітап мұқабасының URL-ін алу
     * 
     * @param coverId ID обложки
     * @param size размер: S (маленькая), M (средняя), L (большая)
     * @return URL обложки
     */
    public String getCoverUrl(Long coverId, String size) {
        if (coverId == null) {
            return null;
        }
        // Пример: https://covers.openlibrary.org/b/id/8739161-M.jpg
        return String.format("%s/id/%d-%s.jpg", coversUrl, coverId, size.toUpperCase());
    }

    /**
     * Получить URL обложки по ISBN / ISBN бойынша мұқаба URL-ін алу
     * 
     * @param isbn ISBN номер книги
     * @param size размер обложки
     * @return URL обложки
     */
    public String getCoverUrlByIsbn(String isbn, String size) {
        if (isbn == null || isbn.isEmpty()) {
            return null;
        }
        // Пример: https://covers.openlibrary.org/b/isbn/9780385472579-M.jpg
        return String.format("%s/isbn/%s-%s.jpg", coversUrl, isbn, size.toUpperCase());
    }

    /**
     * Парсинг JSON ответа поиска / Іздеу JSON жауабын талдау
     * 
     * @param jsonResponse JSON строка ответа
     * @return список книг
     */
    private List<BookDto> parseSearchResponse(String jsonResponse) {
        List<BookDto> books = new ArrayList<>();

        try {
            JsonNode root = objectMapper.readTree(jsonResponse);
            JsonNode docs = root.get("docs");

            if (docs == null || !docs.isArray()) {
                log.warn("⚠️ Нет результатов поиска");
                return books;
            }

            log.info("✅ Найдено книг: {}", docs.size());

            // Парсим каждую книгу
            for (JsonNode doc : docs) {
                try {
                    BookDto book = BookDto.builder()
                            .openLibraryId(getTextValue(doc, "key"))
                            .title(getTextValue(doc, "title"))
                            .author(getAuthorNames(doc))
                            .publishYear(getIntValue(doc, "first_publish_year"))
                            .isbn(getFirstIsbn(doc))
                            .pageCount(getIntValue(doc, "number_of_pages_median"))
                            .language(getFirstLanguage(doc))
                            .publisher(getFirstPublisher(doc))
                            .build();

                    // Добавляем URL обложки если есть
                    if (doc.has("cover_i")) {
                        Long coverId = doc.get("cover_i").asLong();
                        book.setCoverUrl(getCoverUrl(coverId, "M"));
                    }

                    // Формируем URL для чтения онлайн
                    if (book.getOpenLibraryId() != null) {
                        book.setReadOnlineUrl(openLibraryBaseUrl + book.getOpenLibraryId());
                    }

                    books.add(book);

                } catch (Exception e) {
                    log.error("❌ Ошибка при парсинге книги: {}", e.getMessage());
                }
            }

        } catch (Exception e) {
            log.error("❌ Ошибка при парсинге ответа поиска: {}", e.getMessage(), e);
        }

        return books;
    }

    /**
     * Парсинг деталей книги / Кітап деректерін талдау
     * 
     * @param jsonResponse JSON строка с деталями
     * @return информация о книге
     */
    private BookDto parseBookDetails(String jsonResponse) {
        try {
            JsonNode root = objectMapper.readTree(jsonResponse);

            BookDto book = BookDto.builder()
                    .openLibraryId(getTextValue(root, "key"))
                    .title(getTextValue(root, "title"))
                    .build();

            // Описание книги
            if (root.has("description")) {
                JsonNode desc = root.get("description");
                if (desc.isObject() && desc.has("value")) {
                    book.setDescription(desc.get("value").asText());
                } else if (desc.isTextual()) {
                    book.setDescription(desc.asText());
                }
            }

            // Авторы
            if (root.has("authors")) {
                StringBuilder authors = new StringBuilder();
                JsonNode authorsNode = root.get("authors");
                for (JsonNode author : authorsNode) {
                    if (author.has("author") && author.get("author").has("key")) {
                        // Здесь можно сделать дополнительный запрос для получения имени автора
                        // Пока просто берем ключ
                        if (authors.length() > 0) authors.append(", ");
                        String authorKey = author.get("author").get("key").asText();
                        authors.append(authorKey.substring(authorKey.lastIndexOf('/') + 1));
                    }
                }
                if (authors.length() > 0) {
                    book.setAuthor(authors.toString());
                }
            }

            // URL для чтения
            if (book.getOpenLibraryId() != null) {
                book.setReadOnlineUrl(openLibraryBaseUrl + book.getOpenLibraryId());
            }

            log.info("✅ Детали книги успешно получены: {}", book.getTitle());
            return book;

        } catch (Exception e) {
            log.error("❌ Ошибка при парсинге деталей книги: {}", e.getMessage(), e);
            return null;
        }
    }

    // ========== ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ ДЛЯ ПАРСИНГА / ТАЛДАУ ҮШІН КӨМЕКШІ ӘДІСТЕР ==========

    private String getTextValue(JsonNode node, String fieldName) {
        return node.has(fieldName) ? node.get(fieldName).asText() : null;
    }

    private Integer getIntValue(JsonNode node, String fieldName) {
        return node.has(fieldName) ? node.get(fieldName).asInt() : null;
    }

    private String getAuthorNames(JsonNode node) {
        if (!node.has("author_name")) {
            return "Unknown Author / Белгісіз автор";
        }

        JsonNode authors = node.get("author_name");
        if (authors.isArray() && authors.size() > 0) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(authors.size(), 3); i++) {
                if (i > 0) sb.append(", ");
                sb.append(authors.get(i).asText());
            }
            if (authors.size() > 3) {
                sb.append(" и др.");
            }
            return sb.toString();
        }

        return "Unknown Author / Белгісіз автор";
    }

    private String getFirstIsbn(JsonNode node) {
        if (!node.has("isbn")) {
            return null;
        }
        JsonNode isbn = node.get("isbn");
        return isbn.isArray() && isbn.size() > 0 ? isbn.get(0).asText() : null;
    }

    private String getFirstLanguage(JsonNode node) {
        if (!node.has("language")) {
            return "en";
        }
        JsonNode lang = node.get("language");
        return lang.isArray() && lang.size() > 0 ? lang.get(0).asText() : "en";
    }

    private String getFirstPublisher(JsonNode node) {
        if (!node.has("publisher")) {
            return null;
        }
        JsonNode pub = node.get("publisher");
        return pub.isArray() && pub.size() > 0 ? pub.get(0).asText() : null;
    }
}
