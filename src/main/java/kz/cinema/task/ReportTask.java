package kz.cinema.task;

import kz.cinema.model.MovieStats;
import kz.cinema.service.ReportService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Многопоточность: отчёт собирается и пишется в файл в отдельном потоке,
 * поэтому меню и окно программы в это время продолжают работать.
 */
public class ReportTask implements Runnable {

    private static final Path FOLDER = Path.of("reports");

    private final ReportService reportService;
    private final Consumer<Path> onSuccess;
    private final Consumer<String> onError;

    public ReportTask(ReportService reportService, Consumer<Path> onSuccess, Consumer<String> onError) {
        this.reportService = reportService;
        this.onSuccess = onSuccess;
        this.onError = onError;
    }

    @Override
    public void run() {
        Path file;
        try {
            file = writeReport(reportService.salesByMovie());
        } catch (IOException e) {
            onError.accept("Не удалось записать отчёт: " + e.getMessage());
            return;
        } catch (RuntimeException e) {
            onError.accept(e.getMessage());
            return;
        }
        onSuccess.accept(file);
    }

    private static Path writeReport(List<MovieStats> stats) throws IOException {
        LocalDateTime now = LocalDateTime.now();
        List<String> lines = new ArrayList<>();
        lines.add("Отчёт о продажах от " + now.format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")));
        lines.add("");

        int tickets = 0;
        BigDecimal revenue = BigDecimal.ZERO;
        for (MovieStats row : stats) {
            lines.add(row.movieTitle() + ": билетов " + row.ticketsSold() + ", сумма " + row.revenue() + " тг");
            tickets += row.ticketsSold();
            revenue = revenue.add(row.revenue());
        }
        lines.add("");
        lines.add("Итого: билетов " + tickets + ", сумма " + revenue + " тг");

        Files.createDirectories(FOLDER);
        Path file = FOLDER.resolve("report_" + now.format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt");
        return Files.write(file, lines).toAbsolutePath();
    }
}
