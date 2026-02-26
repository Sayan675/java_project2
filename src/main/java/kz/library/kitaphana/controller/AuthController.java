package kz.library.kitaphana.controller;

import jakarta.validation.Valid;
import kz.library.kitaphana.dto.ApiResponseDto;
import kz.library.kitaphana.dto.UserDto;
import kz.library.kitaphana.dto.UserLoginDto;
import kz.library.kitaphana.dto.UserRegistrationDto;
import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

/**
 * Контроллер для аутентификации и регистрации / Аутентификация және тіркеу контроллері
 * 
 * Обрабатывает запросы:
 * - Регистрация нового пользователя / Жаңа пайдаланушыны тіркеу
 * - Вход в систему / Жүйеге кіру
 * - Выход из системы / Жүйеден шығу
 * - Получение информации о текущем пользователе / Ағымдағы пайдаланушы туралы ақпарат алу
 * 
 * @RestController - указывает что это REST контроллер (автоматически конвертирует в JSON)
 * @RequestMapping - базовый путь для всех endpoints в этом контроллере
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
public class AuthController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    /**
     * Регистрация нового пользователя / Жаңа пайдаланушыны тіркеу
     * 
     * POST /api/auth/register
     * 
     * @param registrationDto данные регистрации
     * @return ответ с информацией о созданном пользователе
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponseDto<UserDto>> register(
            @Valid @RequestBody UserRegistrationDto registrationDto) {
        
        log.info("📝 Запрос на регистрацию: {}", registrationDto.getEmail());

        try {
            // Регистрируем пользователя
            User user = userService.registerUser(registrationDto);

            // Конвертируем в DTO
            UserDto userDto = userService.convertToDto(user);

            // Возвращаем успешный ответ
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ApiResponseDto.success(
                        userDto,
                        "Регистрация прошла успешно! Добро пожаловать! / Тіркелу сәтті өтті! Қош келдіңіз!"
                    ));

        } catch (IllegalArgumentException e) {
            log.error("❌ Ошибка регистрации: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Вход в систему / Жүйеге кіру
     * 
     * POST /api/auth/login
     * 
     * @param loginDto данные для входа
     * @return ответ с информацией о пользователе
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponseDto<UserDto>> login(
            @Valid @RequestBody UserLoginDto loginDto) {
        
        log.info("🔑 Попытка входа: {}", loginDto.getEmail());

        try {
            // Аутентификация пользователя
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    loginDto.getEmail(),
                    loginDto.getPassword()
                )
            );

            // Устанавливаем аутентификацию в контекст безопасности
            SecurityContextHolder.getContext().setAuthentication(authentication);

            // Получаем пользователя
            User user = userService.getUserByEmail(loginDto.getEmail())
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            // Конвертируем в DTO
            UserDto userDto = userService.convertToDto(user);

            log.info("✅ Пользователь вошел: {}", user.getEmail());

            return ResponseEntity.ok(ApiResponseDto.success(
                userDto,
                "Вход выполнен успешно! / Кіру сәтті орындалды!"
            ));

        } catch (Exception e) {
            log.error("❌ Ошибка входа: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDto.error(
                        "Неверный email или пароль / Email немесе құпия сөз дұрыс емес"
                    ));
        }
    }

    /**
     * Получить информацию о текущем пользователе / Ағымдағы пайдаланушы туралы ақпарат алу
     * 
     * GET /api/auth/me
     * 
     * @param authentication объект аутентификации Spring Security
     * @return информация о текущем пользователе
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponseDto<UserDto>> getCurrentUser(Authentication authentication) {
        
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(ApiResponseDto.error(
                        "Пользователь не авторизован / Пайдаланушы авторизацияланбаған"
                    ));
        }

        try {
            String email = authentication.getName();
            User user = userService.getUserByEmail(email)
                    .orElseThrow(() -> new IllegalArgumentException("Пользователь не найден"));

            UserDto userDto = userService.convertToDto(user);

            return ResponseEntity.ok(ApiResponseDto.success(userDto));

        } catch (Exception e) {
            log.error("❌ Ошибка получения текущего пользователя: {}", e.getMessage());
            return ResponseEntity.badRequest()
                    .body(ApiResponseDto.error(e.getMessage()));
        }
    }

    /**
     * Выход из системы / Жүйеден шығу
     * 
     * POST /api/auth/logout
     * 
     * Примечание: Spring Security автоматически обрабатывает выход,
     * этот endpoint для дополнительной логики если нужно
     * 
     * @return ответ об успешном выходе
     */
    @PostMapping("/logout")
    public ResponseEntity<ApiResponseDto<Void>> logout() {
        log.info("👋 Выход пользователя из системы");

        SecurityContextHolder.clearContext();

        return ResponseEntity.ok(ApiResponseDto.success(
            "Вы успешно вышли из системы / Сіз жүйеден сәтті шықтыңыз"
        ));
    }

    /**
     * Проверить доступность email / Email қолжетімділігін тексеру
     * 
     * GET /api/auth/check-email?email=example@mail.com
     * 
     * @param email email для проверки
     * @return true если email доступен
     */
    @GetMapping("/check-email")
    public ResponseEntity<ApiResponseDto<Boolean>> checkEmailAvailability(
            @RequestParam String email) {
        
        log.debug("🔍 Проверка доступности email: {}", email);

        boolean available = !userService.getUserByEmail(email).isPresent();

        return ResponseEntity.ok(ApiResponseDto.success(
            available,
            available 
                ? "Email доступен / Email қолжетімді" 
                : "Email уже используется / Email пайдаланылған"
        ));
    }
}
