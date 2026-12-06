package kz.cinema.ui.gui;

import kz.cinema.dao.DataAccessException;
import kz.cinema.service.ValidationException;

import javax.swing.SwingUtilities;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Запросы к базе выполняются в отдельном потоке, чтобы окно не зависало.
 * Результат возвращается в поток Swing: только он может менять элементы окна.
 */
final class Background {

    private Background() {
    }

    static <V> void run(Supplier<V> work, Consumer<V> onSuccess, Consumer<String> onError) {
        Runnable task = () -> {
            try {
                V result = work.get();
                SwingUtilities.invokeLater(() -> onSuccess.accept(result));
            } catch (ValidationException | DataAccessException e) {
                SwingUtilities.invokeLater(() -> onError.accept(e.getMessage()));
            }
        };
        new Thread(task, "db-thread").start();
    }
}
