package kz.cinema.ui.console;

import kz.cinema.dao.DataAccessException;
import kz.cinema.service.CrudService;
import kz.cinema.service.ValidationException;
import kz.cinema.ui.Parse;

import java.util.List;

/**
 * Подменю одной таблицы. После каждой операции, даже с ошибкой, снова показывается меню.
 * Наследники описывают только вид строки и вопросы для ввода.
 */
abstract class CrudMenu<T> {

    protected final ConsoleInput input;
    private final String title;
    private final CrudService<T> service;

    protected CrudMenu(String title, CrudService<T> service, ConsoleInput input) {
        this.title = title;
        this.service = service;
        this.input = input;
    }

    protected abstract String header();

    protected abstract String row(T entity);

    /** Спрашивает данные новой записи. */
    protected abstract T readNew();

    /** Спрашивает новые значения для существующей записи. */
    protected abstract T readChanged(T old);

    void run() {
        while (true) {
            System.out.println("\n--- " + title + " ---");
            System.out.println("1. Показать все");
            System.out.println("2. Найти");
            System.out.println("3. Добавить");
            System.out.println("4. Изменить");
            System.out.println("5. Удалить");
            System.out.println("0. Назад");
            try {
                String choice = input.text("Выберите пункт");
                if (choice.equals("0")) {
                    return;
                }
                handle(choice);
            } catch (ValidationException | DataAccessException e) {
                System.out.println("Ошибка. " + e.getMessage());
            } catch (InputCancelledException e) {
                System.out.println("Операция отменена.");
            }
        }
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> print("");
            case "2" -> print(input.text("Что искать"));
            case "3" -> {
                System.out.println("Введите «-», чтобы отменить.");
                int id = service.add(readNew());
                System.out.println("Добавлено: " + row(service.getById(id)));
            }
            case "4" -> {
                int id = input.value("ID записи", Parse::integer);
                T old = service.getById(id);
                System.out.println("Нажмите Enter, чтобы оставить старое значение, или введите «-», чтобы отменить.");
                service.update(readChanged(old));
                System.out.println("Сохранено: " + row(service.getById(id)));
            }
            case "5" -> delete();
            default -> System.out.println("Такого пункта нет.");
        }
    }

    private void delete() {
        int id = input.value("ID записи", Parse::integer);
        System.out.println(row(service.getById(id)));
        if (input.text("Удалить? (да/нет)").equalsIgnoreCase("да")) {
            service.delete(id);
            System.out.println("Запись удалена.");
        } else {
            System.out.println("Удаление отменено.");
        }
    }

    protected void print(String searchText) {
        List<T> found = service.find(searchText);
        if (found.isEmpty()) {
            System.out.println("Ничего не найдено.");
            return;
        }
        System.out.println(header());
        for (T entity : found) {
            System.out.println(row(entity));
        }
    }
}
