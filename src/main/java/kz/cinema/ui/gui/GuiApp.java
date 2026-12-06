package kz.cinema.ui.gui;

import kz.cinema.AppContext;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.plaf.nimbus.NimbusLookAndFeel;

/** Запуск программы с графическим интерфейсом. */
public class GuiApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(new NimbusLookAndFeel());
            } catch (Exception e) {
                System.err.println("Останется стандартное оформление: " + e.getMessage());
            }
            try {
                createWindow(new AppContext()).setVisible(true);
            } catch (IllegalStateException e) {
                Dialogs.error(null, e.getMessage()); // нет файла db.properties
            }
        });
    }

    private static JFrame createWindow(AppContext app) {
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Билеты", new TicketPanel(app.tickets, app.sessions, app.notifier));
        tabs.addTab("Сеансы", new SessionPanel(app.sessions, app.movies, app.halls, app.notifier));
        tabs.addTab("Фильмы", new MoviePanel(app.movies, app.notifier));
        tabs.addTab("Залы", new HallPanel(app.halls, app.notifier));
        tabs.addTab("Отчёт", new ReportPanel(app.reports, app.notifier));

        JFrame frame = new JFrame("Кинотеатр");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setContentPane(tabs);
        frame.setSize(1050, 620);
        frame.setLocationRelativeTo(null);
        return frame;
    }
}
