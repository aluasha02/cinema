package kz.cinema.ui.gui;

import kz.cinema.service.CrudService;
import kz.cinema.service.DataChangeListener;
import kz.cinema.service.DataChangeNotifier;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Window;
import java.util.function.Consumer;
import java.util.function.ToIntFunction;

/**
 * Вкладка одной таблицы: поиск, список и кнопки CRUD.
 * Кнопки только вызывают сервис, бизнес-логики здесь нет.
 */
abstract class CrudPanel<T> extends JPanel implements DataChangeListener {

    private final CrudService<T> service;
    private final ToIntFunction<T> idOf;
    private final DataTable<T> table;
    private final JTextField searchField = new JTextField(22);
    private final JLabel status = new JLabel(" ");
    private int lastRequest;

    protected CrudPanel(CrudService<T> service, ToIntFunction<T> idOf, DataTable<T> table,
                        String addLabel, DataChangeNotifier notifier) {
        super(new BorderLayout(8, 8));
        this.service = service;
        this.idOf = idOf;
        this.table = table;

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(createToolbar(addLabel), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);

        notifier.subscribe(this);
        reload();
    }

    /** Открывает форму. Для новой записи old = null. */
    protected abstract void openForm(T old);

    private JPanel createToolbar(String addLabel) {
        JPanel toolbar = new JPanel(new BorderLayout());

        JPanel search = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        search.add(new JLabel("Поиск:"));
        search.add(searchField);
        search.add(button("Найти", this::reload));
        search.add(button("Сбросить", () -> {
            searchField.setText("");
            reload();
        }));
        searchField.addActionListener(e -> reload()); // Enter в поле поиска

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actions.add(button(addLabel, () -> openForm(null)));
        actions.add(button("Изменить", () -> withSelected(this::openForm)));
        actions.add(button("Удалить", () -> withSelected(this::delete)));

        toolbar.add(search, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);
        return toolbar;
    }

    private static JButton button(String text, Runnable action) {
        JButton button = new JButton(text);
        button.addActionListener(e -> action.run());
        return button;
    }

    private void withSelected(Consumer<T> action) {
        T selected = table.getSelectedItem();
        if (selected == null) {
            Dialogs.info(this, "Сначала выберите строку в таблице.");
        } else {
            action.accept(selected);
        }
    }

    private void delete(T entity) {
        if (Dialogs.confirmDelete(this)) {
            Background.run(() -> {
                service.delete(idOf.applyAsInt(entity));
                return null;
            }, done -> { }, this::showError);
        }
    }

    /** Загружает список в фоне. Если запросов несколько, показывается только ответ на последний. */
    private void reload() {
        int request = ++lastRequest;
        String text = searchField.getText();
        status.setText("Загрузка...");
        Background.run(() -> service.find(text), items -> {
            if (request == lastRequest) {
                table.setItems(items);
                status.setText("Записей: " + items.size());
            }
        }, error -> {
            if (request == lastRequest) {
                status.setText("Ошибка. " + error);
            }
        });
    }

    /** Сообщение приходит из фонового потока, поэтому переходим в поток Swing. */
    @Override
    public void onDataChanged() {
        SwingUtilities.invokeLater(this::reload);
    }

    protected void showError(String message) {
        Dialogs.error(this, message);
    }

    protected Window window() {
        return SwingUtilities.getWindowAncestor(this);
    }
}
