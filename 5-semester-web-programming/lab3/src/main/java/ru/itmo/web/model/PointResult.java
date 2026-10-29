
package ru.itmo.web.model;

public class PointResult {
    private final double x;
    private final double y;
    private final double r;
    private final boolean hit;
    private final String timestamp;
    private final long executionTimeNs;

    public PointResult(double x, double y, double r,
                       boolean hit, String timestamp,
                       long executionTimeNs) {
        this.x = x;
        this.y = y;
        this.r = r;
        this.hit = hit;
        this.timestamp = timestamp;
        this.executionTimeNs = executionTimeNs;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getR() {
        return r;
    }

    public boolean isHit() {
        return hit;
    }

    public String getTimestamp() {
        return timestamp;
    }

    public long getExecutionTimeNs() {
        return executionTimeNs;
    }
}
