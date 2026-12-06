package kz.cinema.service;

/** Простые проверки, общие для всех сервисов. */
final class Check {

    private Check() {
    }

    /** Проверяет, что текст заполнен и помещается в столбец. Возвращает его без крайних пробелов. */
    static String text(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Поле «" + fieldName + "» не заполнено.");
        }
        String trimmed = value.trim();
        if (trimmed.length() > maxLength) {
            throw new ValidationException("Поле «" + fieldName + "» длиннее " + maxLength + " символов.");
        }
        return trimmed;
    }

    static void range(int value, String fieldName, int min, int max) {
        if (value < min || value > max) {
            throw new ValidationException("Поле «" + fieldName + "» должно быть от " + min + " до " + max + ".");
        }
    }
}
