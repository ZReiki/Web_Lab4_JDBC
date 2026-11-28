package ua.edu.nuos.web_lab4_jdbc.util;

public class FormUtils {
    private FormUtils() {
    }

    // порожнє необов'язкове поле зберігаємо як null, щоб не порушити unique (наприклад, номер квитка)
    public static String emptyToNull(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    // обов'язкове поле: обрізаємо пробіли, порожнє значення не пропускаємо
    public static String required(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Поле «" + fieldName + "» обов'язкове!");
        }
        return value.trim();
    }
}
