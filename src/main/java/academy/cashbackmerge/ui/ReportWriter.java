package academy.cashbackmerge.ui;

import academy.cashbackmerge.simulation.SimulationReport;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ReportWriter {

    private ReportWriter() {}

    public static void write(SimulationReport report, Path outputPath) throws IOException {
        if (report == null || outputPath == null) {
            throw new IllegalArgumentException("Отчёт и путь не должны быть null");
        }

        Path parent = outputPath.toAbsolutePath().getParent();

        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(outputPath, report.toMarkdown(), StandardCharsets.UTF_8);
    }
}
