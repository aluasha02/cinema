package kz.cinema.ui.gui;

import kz.cinema.model.MovieStats;
import kz.cinema.service.DataChangeListener;
import kz.cinema.service.DataChangeNotifier;
import kz.cinema.service.ReportService;
import kz.cinema.task.ReportTask;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.math.BigDecimal;
import java.util.List;

/** Вкладка со статистикой продаж. Обновляется сама после каждой продажи. */
class ReportPanel extends JPanel implements DataChangeListener {

    private final ReportService reports;
    private final DataTable<MovieStats> table = new DataTable<>(
            new String[]{"Фильм", "Продано билетов", "Сумма, тг"},
            s -> new Object[]{s.movieTitle(), s.ticketsSold(), s.revenue()});
    private final JLabel total = new JLabel(" ");
    private final JButton exportButton = new JButton("Сохранить в файл");
    private int lastRequest;

    ReportPanel(ReportService reports, DataChangeNotifier notifier) {
        super(new BorderLayout(8, 8));
        this.reports = reports;

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        toolbar.add(exportButton);
        exportButton.addActionListener(e -> export());

        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(toolbar, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(total, BorderLayout.SOUTH);

        notifier.subscribe(this);
        reload();
    }

    private void reload() {
        int request = ++lastRequest;
        Background.run(reports::salesByMovie, stats -> {
            if (request == lastRequest) {
                show(stats);
            }
        }, error -> total.setText("Ошибка. " + error));
    }

    private void show(List<MovieStats> stats) {
        table.setItems(stats);
        int tickets = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (MovieStats row : stats) {
            tickets += row.ticketsSold();
            revenue = revenue.add(row.revenue());
        }
        total.setText("Итого: билетов " + tickets + ", сумма " + revenue + " тг");
    }

    private void export() {
        exportButton.setEnabled(false);
        ReportTask task = new ReportTask(reports,
                file -> SwingUtilities.invokeLater(() -> {
                    exportButton.setEnabled(true);
                    Dialogs.info(this, "Отчёт сохранён:\n" + file);
                }),
                error -> SwingUtilities.invokeLater(() -> {
                    exportButton.setEnabled(true);
                    Dialogs.error(this, error);
                }));
        new Thread(task, "report-thread").start();
    }

    @Override
    public void onDataChanged() {
        SwingUtilities.invokeLater(this::reload);
    }
}
