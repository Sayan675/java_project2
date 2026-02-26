package kz.library.kitaphana.entity;

/**
 * Перечисление статусов чтения книги / Кітапты оқу мәртебелерінің санақ түрі
 * 
 * Определяет в каком состоянии находится книга в библиотеке пользователя
 * Пайдаланушы кітапханасында кітаптың қандай күйде екенін анықтайды
 */
public enum ReadingStatus {
    
    /**
     * Хочу прочитать / Оқығым келеді
     * Книга добавлена в библиотеку, но чтение еще не начато
     */
    WANT_TO_READ("Хочу прочитать", "Оқығым келеді", "📚"),
    
    /**
     * Читаю сейчас / Қазір оқып жатырмын
     * Книга в процессе чтения
     */
    READING("Читаю", "Оқып жатырмын", "📖"),
    
    /**
     * Прочитано / Оқып бітірдім
     * Книга полностью прочитана
     */
    FINISHED("Прочитано", "Оқылды", "✅"),
    
    /**
     * Не дочитал / Оқып бітірмедім
     * Чтение было начато, но не завершено
     */
    ABANDONED("Не дочитал", "Оқып бітірмедім", "⏸️");

    private final String displayNameRu;
    private final String displayNameKz;
    private final String emoji;

    /**
     * Конструктор для создания статуса с названиями на двух языках и эмодзи
     * 
     * @param displayNameRu название на русском
     * @param displayNameKz название на казахском
     * @param emoji эмодзи для визуального представления
     */
    ReadingStatus(String displayNameRu, String displayNameKz, String emoji) {
        this.displayNameRu = displayNameRu;
        this.displayNameKz = displayNameKz;
        this.emoji = emoji;
    }

    /**
     * Получить название статуса на русском / Орыс тілінде мәртебе атауын алу
     */
    public String getDisplayNameRu() {
        return displayNameRu;
    }

    /**
     * Получить название статуса на казахском / Қазақ тілінде мәртебе атауын алу
     */
    public String getDisplayNameKz() {
        return displayNameKz;
    }

    /**
     * Получить эмодзи статуса / Мәртебенің эмодзисін алу
     */
    public String getEmoji() {
        return emoji;
    }

    /**
     * Получить название статуса на выбранном языке
     * 
     * @param language код языка ("ru" или "kz")
     * @return название статуса
     */
    public String getDisplayName(String language) {
        return "kz".equalsIgnoreCase(language) ? displayNameKz : displayNameRu;
    }

    /**
     * Получить полное представление с эмодзи
     * 
     * @param language код языка
     * @return строка с эмодзи и названием
     */
    public String getFullDisplay(String language) {
        return emoji + " " + getDisplayName(language);
    }
}
