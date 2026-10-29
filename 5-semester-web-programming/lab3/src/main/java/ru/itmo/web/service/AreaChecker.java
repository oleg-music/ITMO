
package ru.itmo.web.service;

public class AreaChecker {

    public boolean check(double x, double y, double r) {

        boolean rectangle = x >= 0 && x <= r / 2
                && y >= 0 && y <= r;

        boolean circle = x <= 0 && y <= 0
                && x * x + y * y <= r * r / 4;

        boolean triangle = x >= 0 && y <= 0
                && x - y <= r / 2;

        return rectangle || circle || triangle;
    }
}
