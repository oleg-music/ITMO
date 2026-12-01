package ru.itmo.web.service;

import ru.itmo.web.model.PointResult;
import ru.itmo.web.model.ResultsBean;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class PointService {
    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
    private static final Set<Double> RADII = Set.of(1.0, 1.5, 2.0, 2.5, 3.0);

    private final ResultsBean resultsBean;
    private final AreaChecker areaChecker;

    public PointService(ResultsBean resultsBean, AreaChecker areaChecker) {
        this.resultsBean = resultsBean;
        this.areaChecker = areaChecker;
    }

    public void checkForm(List<String> xValues, String yValue, String rValue) {
        double r = parseRadius(rValue);
        double y = parseNumber(yValue, "Y");
        if (y <= -3 || y >= 3) {
            throw new IllegalArgumentException("Y должен быть числом из интервала (-3; 3)");
        }
        if (xValues == null || xValues.isEmpty() || xValues.size() > 9) {
            throw new IllegalArgumentException("Выберите хотя бы одно допустимое значение X");
        }

        List<PointResult> newResults = new ArrayList<>();
        Set<Integer> selectedX = new HashSet<>();
        for (String xValue : xValues) {
            double x = parseNumber(xValue, "X");
            if (x < -3 || x > 5 || x != Math.rint(x) || !selectedX.add((int) x)) {
                throw new IllegalArgumentException("Недопустимое или повторяющееся значение X");
            }
            newResults.add(checkPoint(x, y, r));
        }
        // Сохраняем только после успешной проверки всех параметров.
        resultsBean.addResults(newResults);
    }

    public void checkClick(String xValue, String yValue, String rValue) {
        double r = parseRadius(rValue);
        double x = parseNumber(xValue, "X");
        double y = parseNumber(yValue, "Y");
        // Canvas 500×500, единица занимает 45 пикселей; координаты округляются до 3 знаков.
        double max = Math.round(250.0 / 45 * 1000) / 1000.0;
        if (Math.abs(x) > max || Math.abs(y) > max) {
            throw new IllegalArgumentException("Точка находится за пределами графика");
        }
        resultsBean.addResults(List.of(checkPoint(x, y, r)));
    }

    public static double parseRadius(String value) {
        double r = parseNumber(value, "R");
        if (!RADII.contains(r)) {
            throw new IllegalArgumentException("Выберите R: 1, 1.5, 2, 2.5 или 3");
        }
        return r;
    }

    private static double parseNumber(String value, String name) {
        if (value == null) {
            throw new IllegalArgumentException("Укажите " + name);
        }
        String normalized = value.trim().replace(',', '.');
        if (!normalized.matches("-?(\\d+(\\.\\d*)?|\\.\\d+)")) {
            throw new IllegalArgumentException(name + " должен быть числом");
        }
        double number = Double.parseDouble(normalized);
        if (!Double.isFinite(number)) {
            throw new IllegalArgumentException(name + " должен быть конечным числом");
        }
        return number == 0 ? 0 : number;
    }

    private PointResult checkPoint(double x, double y, double r) {
        long startTime = System.nanoTime();
        boolean hit = areaChecker.check(x, y, r);
        long executionTimeNs = System.nanoTime() - startTime;
        String timestamp = LocalDateTime.now().format(FORMATTER);
        return new PointResult(x, y, r, hit, timestamp, executionTimeNs);
    }
}
