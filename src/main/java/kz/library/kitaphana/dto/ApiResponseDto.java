package kz.library.kitaphana.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Стандартный DTO для ответов API / API жауаптары үшін стандартты DTO
 * 
 * Обобщенный класс для единообразных ответов от сервера
 * Серверден біркелкі жауаптар үшін жалпыланған класс
 * 
 * @param <T> тип данных в ответе
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL) // Не включать null значения в JSON
public class ApiResponseDto<T> {

    /**
     * Успешен ли запрос / Сұраныс сәтті өтті ме
     */
    @Builder.Default
    private Boolean success = true;

    /**
     * Сообщение для пользователя / Пайдаланушыға арналған хабарлама
     */
    private String message;

    /**
     * Данные ответа / Жауап деректері
     */
    private T data;

    /**
     * Список ошибок (если есть) / Қателер тізімі (бар болса)
     */
    private List<String> errors;

    /**
     * Время генерации ответа / Жауап жасалған уақыт
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Путь запроса / Сұраныс жолы
     */
    private String path;

    /**
     * Создать успешный ответ с данными
     * Деректермен сәтті жауап жасау
     * 
     * @param data данные
     * @param message сообщение
     * @param <T> тип данных
     * @return успешный ответ
     */
    public static <T> ApiResponseDto<T> success(T data, String message) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .data(data)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Создать успешный ответ только с сообщением
     * Тек хабарламамен сәтті жауап жасау
     * 
     * @param message сообщение
     * @param <T> тип данных
     * @return успешный ответ
     */
    public static <T> ApiResponseDto<T> success(String message) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Создать успешный ответ только с данными
     * Тек деректермен сәтті жауап жасау
     * 
     * @param data данные
     * @param <T> тип данных
     * @return успешный ответ
     */
    public static <T> ApiResponseDto<T> success(T data) {
        return ApiResponseDto.<T>builder()
                .success(true)
                .data(data)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Создать ответ с ошибкой
     * Қатемен жауап жасау
     * 
     * @param message сообщение об ошибке
     * @param <T> тип данных
     * @return ответ с ошибкой
     */
    public static <T> ApiResponseDto<T> error(String message) {
        return ApiResponseDto.<T>builder()
                .success(false)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Создать ответ с ошибкой и списком ошибок
     * Қате және қателер тізімімен жауап жасау
     * 
     * @param message основное сообщение
     * @param errors список ошибок
     * @param <T> тип данных
     * @return ответ с ошибкой
     */
    public static <T> ApiResponseDto<T> error(String message, List<String> errors) {
        return ApiResponseDto.<T>builder()
                .success(false)
                .message(message)
                .errors(errors)
                .timestamp(LocalDateTime.now())
                .build();
    }

    /**
     * Добавить ошибку в список / Қателер тізіміне қате қосу
     * 
     * @param error текст ошибки
     */
    public void addError(String error) {
        if (this.errors == null) {
            this.errors = new ArrayList<>();
        }
        this.errors.add(error);
    }

    /**
     * Проверить есть ли ошибки / Қателер бар ма тексеру
     * 
     * @return true если есть ошибки
     */
    public boolean hasErrors() {
        return errors != null && !errors.isEmpty();
    }
}
