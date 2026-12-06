package kz.cinema.ui.console;

import kz.cinema.AppContext;
import kz.cinema.task.ReportTask;

import java.util.NoSuchElementException;

/** Запуск программы с консольным меню. */
public class ConsoleApp {

    private final AppContext app;
    private final ConsoleInput input = new ConsoleInput();
    private final MovieMenu movieMenu;
    private final HallMenu hallMenu;
    private final SessionMenu sessionMenu;
    private final TicketMenu ticketMenu;

    private ConsoleApp(AppContext app) {
        this.app = app;
        movieMenu = new MovieMenu(app.movies, input);
        hallMenu = new HallMenu(app.halls, input);
        sessionMenu = new SessionMenu(app.sessions, app.movies, app.halls, movieMenu, hallMenu, input);
        ticketMenu = new TicketMenu(app.tickets, app.sessions, sessionMenu, input);
    }

    public static void main(String[] args) {
        try {
            new ConsoleApp(new AppContext()).run();
        } catch (IllegalStateException e) {
            System.out.println(e.getMessage()); // нет файла db.properties
        } catch (NoSuchElementException e) {
            System.out.println("\nВвод закрыт, программа завершена.");
        }
    }

    private void run() {
        while (true) {
            System.out.println("\n===== КИНОТЕАТР =====");
            System.out.println("1. Фильмы");
            System.out.println("2. Залы");
            System.out.println("3. Сеансы");
            System.out.println("4. Билеты");
            System.out.println("5. Отчёт о продажах (в файл)");
            System.out.println("0. Выход");
            try {
                String choice = input.text("Выберите пункт");
                if (choice.equals("0")) {
                    System.out.println("До свидания!");
                    return;
                }
                handle(choice);
            } catch (InputCancelledException e) {
                System.out.println("Вы в главном меню, отменять нечего.");
            }
        }
    }

    private void handle(String choice) {
        switch (choice) {
            case "1" -> movieMenu.run();
            case "2" -> hallMenu.run();
            case "3" -> sessionMenu.run();
            case "4" -> ticketMenu.run();
            case "5" -> startReport();
            default -> System.out.println("Такого пункта нет.");
        }
    }

    /** Отчёт создаётся в отдельном потоке, меню при этом не ждёт. */
    private void startReport() {
        ReportTask task = new ReportTask(app.reports,
                file -> System.out.println("\n[Отчёт готов: " + file + "]"),
                error -> System.out.println("\n[Отчёт не создан. " + error + "]"));
        new Thread(task, "report-thread").start();
        System.out.println("Отчёт создаётся в фоне, можно продолжать работу.");
    }
}
