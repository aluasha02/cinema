package kz.cinema.ui;

import kz.cinema.model.Session;
import kz.cinema.service.ValidationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

/** Превращает введённый текст в числа и даты. Общий код для консоли и GUI. */
public final class Parse {

    private Parse() {
    }

    public static int integer(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new ValidationException("Нужно целое число, а введено: «" + text + "».");
        }
    }

    public static BigDecimal price(String text) {
        try {
            return new BigDecimal(text.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new ValidationException("Нужна цена, например 2500, а введено: «" + text + "».");
        }
    }

    public static LocalDateTime dateTime(String text) {
        try {
            return LocalDateTime.parse(text.trim(), Session.TIME_FORMAT);
        } catch (DateTimeParseException e) {
            throw new ValidationException("Нужны дата и время в виде 25.12.2026 18:30, а введено: «" + text + "».");
        }
    }
}
