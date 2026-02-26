package kz.library.kitaphana.exception;

import kz.library.kitaphana.dto.ApiResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.util.ArrayList;
import java.util.List;

/**
 * Глобальный обработчик исключений / Жалпы қателерді өңдеуші
 * 
 * Централизованная обработка всех исключений в приложении
 * Қосымшадағы барлық қателерді орталықтандырылған өңдеу
 * 
 * @RestControllerAdvice - применяется ко всем REST контроллерам
 */
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * Обработка ошибок валидации / Тексеру қателерін өңдеу
     * 
     * Возникает когда @Valid аннотация находит ошибки в DTO
     * @Valid аннотациясы DTO-да қателер тапқанда пайда болады
     * 
     * @param ex исключение валидации
     * @param request веб-запрос
     * @return ответ с деталями ошибок валидации
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleValidationExceptions(
            MethodArgumentNotValidException ex,
            WebRequest request) {
        
        log.warn("⚠️ Ошибка валидации: {}", ex.getMessage());

        List<String> errors = new ArrayList<>();
        
        // Собираем все ошибки валидации
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.add(String.format("%s: %s", fieldName, errorMessage));
        });

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Ошибка валидации данных / Деректерді тексеруде қате",
            errors
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Обработка IllegalArgumentException / IllegalArgumentException өңдеу
     * 
     * Используется для бизнес-логических ошибок (например, "книга уже в библиотеке")
     * Бизнес-логикалық қателер үшін қолданылады
     * 
     * @param ex исключение
     * @param request веб-запрос
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleIllegalArgumentException(
            IllegalArgumentException ex,
            WebRequest request) {
        
        log.warn("⚠️ Некорректный аргумент: {}", ex.getMessage());

        ApiResponseDto<Void> response = ApiResponseDto.error(ex.getMessage());
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.badRequest().body(response);
    }

    /**
     * Обработка IllegalStateException / IllegalStateException өңдеу
     * 
     * Возникает когда операция невозможна в текущем состоянии
     * Ағымдағы күйде операция мүмкін болмаған кезде пайда болады
     * 
     * @param ex исключение
     * @param request веб-запрос
     * @return ответ с описанием ошибки
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleIllegalStateException(
            IllegalStateException ex,
            WebRequest request) {
        
        log.warn("⚠️ Некорректное состояние: {}", ex.getMessage());

        ApiResponseDto<Void> response = ApiResponseDto.error(ex.getMessage());
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
    }

    /**
     * Обработка ошибок аутентификации / Аутентификация қателерін өңдеу
     * 
     * Возникает при неверных учетных данных
     * Қате есептік деректерде пайда болады
     * 
     * @param ex исключение аутентификации
     * @param request веб-запрос
     * @return ответ с ошибкой 401 Unauthorized
     */
    @ExceptionHandler({AuthenticationException.class, BadCredentialsException.class})
    public ResponseEntity<ApiResponseDto<Void>> handleAuthenticationException(
            Exception ex,
            WebRequest request) {
        
        log.error("🔒 Ошибка аутентификации: {}", ex.getMessage());

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Неверные учетные данные / Есептік деректер дұрыс емес"
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }

    /**
     * Обработка ошибок доступа / Қатынау қателерін өңдеу
     * 
     * Возникает когда пользователь пытается получить доступ к запрещенному ресурсу
     * Пайдаланушы тыйым салынған ресурсқа кіруге тырысқанда пайда болады
     * 
     * @param ex исключение доступа
     * @param request веб-запрос
     * @return ответ с ошибкой 403 Forbidden
     */
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleAccessDeniedException(
            AccessDeniedException ex,
            WebRequest request) {
        
        log.error("🚫 Доступ запрещен: {}", ex.getMessage());

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Доступ запрещен. Недостаточно прав. / Қатынау тыйым салынған. Құқықтар жеткіліксіз."
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    /**
     * Обработка NullPointerException / NullPointerException өңдеу
     * 
     * Возникает при попытке обращения к null объекту
     * Null объектіге жүгінуге тырысқанда пайда болады
     * 
     * @param ex исключение
     * @param request веб-запрос
     * @return ответ с ошибкой 500
     */
    @ExceptionHandler(NullPointerException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleNullPointerException(
            NullPointerException ex,
            WebRequest request) {
        
        log.error("❌ NullPointerException: {}", ex.getMessage(), ex);

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Внутренняя ошибка сервера. Объект не найден. / Сервердің ішкі қатесі. Объект табылмады."
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Обработка всех остальных исключений / Қалған барлық қателерді өңдеу
     * 
     * Catch-all для непредвиденных ошибок
     * Күтпеген қателер үшін жалпы өңдеуші
     * 
     * @param ex исключение
     * @param request веб-запрос
     * @return ответ с общей ошибкой
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponseDto<Void>> handleGlobalException(
            Exception ex,
            WebRequest request) {
        
        log.error("❌ Непредвиденная ошибка: {}", ex.getMessage(), ex);

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Произошла непредвиденная ошибка. Пожалуйста, попробуйте позже. / " +
            "Күтпеген қате болды. Кейінірек қайталап көріңіз."
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    /**
     * Обработка RuntimeException / RuntimeException өңдеу
     * 
     * @param ex исключение
     * @param request веб-запрос
     * @return ответ с ошибкой
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponseDto<Void>> handleRuntimeException(
            RuntimeException ex,
            WebRequest request) {
        
        log.error("❌ Runtime ошибка: {}", ex.getMessage(), ex);

        ApiResponseDto<Void> response = ApiResponseDto.error(
            "Ошибка выполнения операции: " + ex.getMessage() + 
            " / Операцияны орындауда қате"
        );
        response.setPath(request.getDescription(false).replace("uri=", ""));

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}
