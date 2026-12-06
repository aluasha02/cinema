package kz.cinema.ui.gui;

import javax.swing.JOptionPane;
import java.awt.Component;

/** Стандартные сообщения с русскими кнопками. */
final class Dialogs {

    private Dialogs() {
    }

    static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Ошибка", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Кинотеатр", JOptionPane.INFORMATION_MESSAGE);
    }

    static boolean confirmDelete(Component parent) {
        Object[] options = {"Удалить", "Отмена"};
        int answer = JOptionPane.showOptionDialog(parent, "Удалить выбранную запись?", "Удаление",
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, options, options[1]);
        return answer == 0;
    }
}
