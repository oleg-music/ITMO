
package ru.itmo.web.model;

import java.util.ArrayList;
import java.util.List;

public class ResultsBean {

    private final List<PointResult> results = new ArrayList<>();

    public synchronized List<PointResult> getResults() {
        return new ArrayList<>(results);
    }

    public synchronized void addResult(PointResult result) {
        results.add(result);
    }
}
