package kz.library.kitaphana.service;

import kz.library.kitaphana.dto.UserDto;
import kz.library.kitaphana.dto.UserRegistrationDto;
import kz.library.kitaphana.entity.User;
import kz.library.kitaphana.entity.UserRole;
import kz.library.kitaphana.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Сервис для работы с пользователями / Пайдаланушылармен жұмыс жасайтын қызмет
 * 
 * Содержит бизнес-логику для регистрации, аутентификации и управления пользователями
 * Тіркеу, аутентификация және пайдаланушыларды басқару үшін бизнес-логиканы қамтиды
 * 
 * Реализует UserDetailsService для интеграции со Spring Security
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class UserService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Загрузка пользователя по email для Spring Security
     * Spring Security үшін email бойынша пайдаланушыны жүктеу
     * 
     * @param email электронная почта пользователя
     * @return UserDetails объект для Spring Security
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        log.debug("🔍 Загрузка пользователя по email: {}", email);
        
        return userRepository.findByEmail(email)
                .orElseThrow(() -> {
                    log.error("❌ Пользователь не найден: {}", email);
                    return new UsernameNotFoundException(
                        "Пользователь не найден / Пайдаланушы табылмады: " + email
                    );
                });
    }

    /**
     * Регистрация нового пользователя / Жаңа пайдаланушыны тіркеу
     * 
     * @param registrationDto данные регистрации
     * @return созданный пользователь
     * @throws IllegalArgumentException если email уже используется или пароли не совпадают
     */
    public User registerUser(UserRegistrationDto registrationDto) {
        log.info("📝 Регистрация нового пользователя: {}", registrationDto.getEmail());

        // Проверка: совпадают ли пароли
        if (!registrationDto.isPasswordsMatch()) {
            log.error("❌ Пароли не совпадают");
            throw new IllegalArgumentException(
                "Пароли не совпадают / Құпия сөздер сәйкес келмейді"
            );
        }

        // Проверка: существует ли уже пользователь с таким email
        if (userRepository.existsByEmail(registrationDto.getEmail())) {
            log.error("❌ Email уже используется: {}", registrationDto.getEmail());
            throw new IllegalArgumentException(
                "Пользователь с таким email уже существует / Бұл email бар пайдаланушы бұрыннан тіркелген"
            );
        }

        // Создаем нового пользователя
        User user = User.builder()
                .email(registrationDto.getEmail())
                .password(passwordEncoder.encode(registrationDto.getPassword())) // Шифруем пароль
                .firstName(registrationDto.getFirstName())
                .lastName(registrationDto.getLastName())
                .role(UserRole.USER) // По умолчанию роль USER
                .preferredLanguage(registrationDto.getPreferredLanguage())
                .enabled(true)
                .accountNonLocked(true)
                .build();

        User savedUser = userRepository.save(user);
        log.info("✅ Пользователь успешно зарегистрирован: {} (ID: {})", 
                savedUser.getEmail(), savedUser.getId());

        return savedUser;
    }

    /**
     * Найти пользователя по ID / ID бойынша пайдаланушыны табу
     * 
     * @param id идентификатор пользователя
     * @return пользователь
     * @throws IllegalArgumentException если пользователь не найден
     */
    public User getUserById(Long id) {
        log.debug("🔍 Поиск пользователя по ID: {}", id);
        
        return userRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("❌ Пользователь не найден с ID: {}", id);
                    return new IllegalArgumentException(
                        "Пользователь не найден / Пайдаланушы табылмады: " + id
                    );
                });
    }

    /**
     * Найти пользователя по email / Email бойынша пайдаланушыны табу
     * 
     * @param email электронная почта
     * @return Optional с пользователем
     */
    public Optional<User> getUserByEmail(String email) {
        log.debug("🔍 Поиск пользователя по email: {}", email);
        return userRepository.findByEmail(email);
    }

    /**
     * Получить всех пользователей / Барлық пайдаланушыларды алу
     * 
     * @return список всех пользователей
     */
    public List<User> getAllUsers() {
        log.debug("📋 Получение списка всех пользователей");
        return userRepository.findAll();
    }

    /**
     * Получить пользователей по роли / Рөл бойынша пайдаланушыларды алу
     * 
     * @param role роль пользователя
     * @return список пользователей
     */
    public List<User> getUsersByRole(UserRole role) {
        log.debug("📋 Получение пользователей с ролью: {}", role);
        return userRepository.findByRole(role);
    }

    /**
     * Обновить профиль пользователя / Пайдаланушы профилін жаңарту
     * 
     * @param userId ID пользователя
     * @param firstName новое имя
     * @param lastName новая фамилия
     * @param preferredLanguage предпочитаемый язык
     * @return обновленный пользователь
     */
    public User updateProfile(Long userId, String firstName, String lastName, String preferredLanguage) {
        log.info("✏️ Обновление профиля пользователя: {}", userId);

        User user = getUserById(userId);
        
        if (firstName != null && !firstName.isEmpty()) {
            user.setFirstName(firstName);
        }
        if (lastName != null && !lastName.isEmpty()) {
            user.setLastName(lastName);
        }
        if (preferredLanguage != null) {
            user.setPreferredLanguage(preferredLanguage);
        }

        User updatedUser = userRepository.save(user);
        log.info("✅ Профиль обновлен: {}", updatedUser.getEmail());

        return updatedUser;
    }

    /**
     * Изменить пароль пользователя / Пайдаланушы құпия сөзін өзгерту
     * 
     * @param userId ID пользователя
     * @param oldPassword старый пароль
     * @param newPassword новый пароль
     * @throws IllegalArgumentException если старый пароль неверный
     */
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        log.info("🔑 Изменение пароля для пользователя: {}", userId);

        User user = getUserById(userId);

        // Проверяем старый пароль
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            log.error("❌ Неверный старый пароль для пользователя: {}", userId);
            throw new IllegalArgumentException(
                "Неверный старый пароль / Ескі құпия сөз дұрыс емес"
            );
        }

        // Устанавливаем новый пароль
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        log.info("✅ Пароль успешно изменен для пользователя: {}", userId);
    }

    /**
     * Заблокировать пользователя / Пайдаланушыны бұғаттау
     * 
     * @param userId ID пользователя
     */
    public void lockUser(Long userId) {
        log.info("🔒 Блокировка пользователя: {}", userId);

        User user = getUserById(userId);
        user.setAccountNonLocked(false);
        userRepository.save(user);

        log.info("✅ Пользователь заблокирован: {}", userId);
    }

    /**
     * Разблокировать пользователя / Пайдаланушы бұғатын ашу
     * 
     * @param userId ID пользователя
     */
    public void unlockUser(Long userId) {
        log.info("🔓 Разблокировка пользователя: {}", userId);

        User user = getUserById(userId);
        user.setAccountNonLocked(true);
        userRepository.save(user);

        log.info("✅ Пользователь разблокирован: {}", userId);
    }

    /**
     * Деактивировать аккаунт / Аккаунтты өшіру
     * 
     * @param userId ID пользователя
     */
    public void deactivateUser(Long userId) {
        log.info("⛔ Деактивация пользователя: {}", userId);

        User user = getUserById(userId);
        user.setEnabled(false);
        userRepository.save(user);

        log.info("✅ Пользователь деактивирован: {}", userId);
    }

    /**
     * Активировать аккаунт / Аккаунтты қосу
     * 
     * @param userId ID пользователя
     */
    public void activateUser(Long userId) {
        log.info("✅ Активация пользователя: {}", userId);

        User user = getUserById(userId);
        user.setEnabled(true);
        userRepository.save(user);

        log.info("✅ Пользователь активирован: {}", userId);
    }

    /**
     * Изменить роль пользователя / Пайдаланушы рөлін өзгерту
     * 
     * @param userId ID пользователя
     * @param newRole новая роль
     */
    public void changeUserRole(Long userId, UserRole newRole) {
        log.info("👑 Изменение роли пользователя {} на {}", userId, newRole);

        User user = getUserById(userId);
        user.setRole(newRole);
        userRepository.save(user);

        log.info("✅ Роль изменена: {}", newRole);
    }

    /**
     * Удалить пользователя / Пайдаланушыны жою
     * 
     * @param userId ID пользователя
     */
    public void deleteUser(Long userId) {
        log.info("🗑️ Удаление пользователя: {}", userId);

        User user = getUserById(userId);
        userRepository.delete(user);

        log.info("✅ Пользователь удален: {}", userId);
    }

    /**
     * Поиск пользователей / Пайдаланушыларды іздеу
     * 
     * @param searchTerm поисковый запрос
     * @return список найденных пользователей
     */
    public List<User> searchUsers(String searchTerm) {
        log.debug("🔍 Поиск пользователей: {}", searchTerm);
        return userRepository.searchUsers(searchTerm);
    }

    /**
     * Получить количество пользователей / Пайдаланушылар санын алу
     * 
     * @return общее количество пользователей
     */
    public long getTotalUsersCount() {
        return userRepository.count();
    }

    /**
     * Получить количество активных пользователей / Белсенді пайдаланушылар санын алу
     * 
     * @return количество активных пользователей
     */
    public long getActiveUsersCount() {
        return userRepository.findByEnabled(true).size();
    }

    /**
     * Конвертировать User в UserDto / User-ді UserDto-ға түрлендіру
     * 
     * @param user пользователь
     * @return DTO пользователя
     */
    public UserDto convertToDto(User user) {
        return UserDto.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .fullName(user.getFullName())
                .role(user.getRole())
                .preferredLanguage(user.getPreferredLanguage())
                .enabled(user.getEnabled())
                .createdAt(user.getCreatedAt())
                .booksCount((long) user.getLibrary().size())
                .isAdmin(user.isAdmin())
                .build();
    }
}
