package ru.itmo.web.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class ResultsBean {
    private final List<PointResult> results = new ArrayList<>();
    private String lastClearedAt = "Очистка ещё не выполнялась";

    public synchronized List<PointResult> getResults() {
        return new ArrayList<>(results);
    }

    public synchronized void addResults(List<PointResult> newResults) {
        results.addAll(newResults);
    }

    public synchronized Statistics getStatistics() {
        int hits = 0;
        for (PointResult result : results) {
            if (result.isHit()) {
                hits++;
            }
        }
        return new Statistics(results.size(), hits, results.size() - hits, lastClearedAt);
    }

    public synchronized void clear() {
        results.clear();
        lastClearedAt = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss"));
    }

    public record Statistics(int total, int hits, int misses, String lastClearedAt) { }
}
