package kz.library.kitaphana.entity;

/**
 * Перечисление ролей пользователей / Пайдаланушы рөлдерінің санақ түрі
 * 
 * Enum определяет возможные роли в системе:
 * - USER: обычный пользователь (может читать книги, добавлять в библиотеку)
 * - ADMIN: администратор (полный доступ ко всем функциям)
 */
public enum UserRole {
    
    /**
     * Обычный пользователь / Қарапайым пайдаланушы
     * Может:
     * - Искать и просматривать книги
     * - Добавлять книги в личную библиотеку
     * - Читать книги онлайн
     * - Скачивать книги
     * - Добавлять в избранное
     */
    USER("Пользователь", "Қолданушы"),
    
    /**
     * Администратор / Әкімші
     * Может все что и USER, плюс:
     * - Управлять пользователями
     * - Добавлять/удалять книги
     * - Управлять категориями
     * - Просматривать статистику
     */
    ADMIN("Администратор", "Әкімші");

    private final String displayNameRu;
    private final String displayNameKz;

    /**
     * Конструктор для создания роли с названиями на двух языках
     * 
     * @param displayNameRu название на русском
     * @param displayNameKz название на казахском
     */
    UserRole(String displayNameRu, String displayNameKz) {
        this.displayNameRu = displayNameRu;
        this.displayNameKz = displayNameKz;
    }

    /**
     * Получить название роли на русском / Орыс тілінде рөл атауын алу
     */
    public String getDisplayNameRu() {
        return displayNameRu;
    }

    /**
     * Получить название роли на казахском / Қазақ тілінде рөл атауын алу
     */
    public String getDisplayNameKz() {
        return displayNameKz;
    }

    /**
     * Получить название роли на выбранном языке
     * 
     * @param language код языка ("ru" или "kz")
     * @return название роли
     */
    public String getDisplayName(String language) {
        return "kz".equalsIgnoreCase(language) ? displayNameKz : displayNameRu;
    }
}
