package kz.cinema.service;

/** Пользователь ввёл неподходящие данные. */
public class ValidationException extends RuntimeException {

    public ValidationException(String message) {
        super(message);
    }
}
