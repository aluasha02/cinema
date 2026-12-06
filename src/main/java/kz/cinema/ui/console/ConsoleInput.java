package kz.cinema.ui.console;

import kz.cinema.service.ValidationException;

import java.util.Scanner;
import java.util.function.Function;

/** Чтение данных с клавиатуры. При ошибке ввода вопрос повторяется, «-» отменяет операцию. */
class ConsoleInput {

    private final Scanner scanner = new Scanner(System.in);

    String text(String question) {
        System.out.print(question + ": ");
        String answer = scanner.nextLine().trim();
        if (answer.equals("-")) {
            throw new InputCancelledException();
        }
        return answer;
    }

    /** Спрашивает, пока parser не примет введённый текст. */
    <V> V value(String question, Function<String, V> parser) {
        while (true) {
            try {
                return parser.apply(text(question));
            } catch (ValidationException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    /** То же при изменении записи: пустой ввод оставляет старое значение. */
    <V> V valueOr(String question, V oldValue, String oldText, Function<String, V> parser) {
        return value(question + " [" + oldText + "]",
                text -> text.isEmpty() ? oldValue : parser.apply(text));
    }
}
