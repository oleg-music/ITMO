package ru.itmo.web.controller;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

import ru.itmo.web.service.AreaChecker;

import ru.itmo.web.model.PointResult;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import jakarta.servlet.http.HttpSession;
import ru.itmo.web.model.ResultsBean;

import java.io.PrintWriter;

@WebServlet("/check")
public class AreaCheckServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String xParam = request.getParameter("x");
        String yParam = request.getParameter("y");
        String rParam = request.getParameter("r");

        double x, y, r;

        try {
            x = Double.parseDouble(xParam);
            y = Double.parseDouble(yParam);
            r = Double.parseDouble(rParam);
        } catch (NumberFormatException | NullPointerException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Некорректный формат X, Y или R"
            );
            return;
        }


        boolean validX = Double.isFinite(x)
                && x > -5 && x < 5;

        boolean validY = Double.isFinite(y)
                && y >= -2 && y <= 2
                && y * 2 == Math.rint(y * 2);

        boolean validR = Double.isFinite(r)
                && r >= 1 && r <= 5
                && r == Math.rint(r);

        if (!validX || !validY || !validR) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Недопустимые значения X, Y или R"
            );
            return;
        }

        long startTime = System.nanoTime();

        AreaChecker checker = new AreaChecker();
        boolean hit = checker.check(x, y, r);

        long executionTimeNs = System.nanoTime() - startTime;

        String timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss")
        );

        PointResult result = new PointResult(
                x, y, r, hit, timestamp, executionTimeNs
        );

        HttpSession session = request.getSession();

        ResultsBean resultsBean =
                (ResultsBean) session.getAttribute("resultsBean");

        if (resultsBean == null) {
            resultsBean = new ResultsBean();
            session.setAttribute("resultsBean", resultsBean);
        }

        resultsBean.addResult(result);


        response.setContentType("text/html; charset=UTF-8");

        PrintWriter out = response.getWriter();

        out.println("<!DOCTYPE html>");
        out.println("<html lang=\"ru\">");
        out.println("<head><meta charset=\"UTF-8\"><title>Результат проверки</title></head>");
        out.println("<body>");

        out.println("<h1>Результат проверки</h1>");

        out.println("<table border=\"1\">");
        out.println("<tr><th>Параметр</th><th>Значение</th></tr>");
        out.println("<tr><td>X</td><td>" + x + "</td></tr>");
        out.println("<tr><td>Y</td><td>" + y + "</td></tr>");
        out.println("<tr><td>R</td><td>" + r + "</td></tr>");
        out.println("</table>");

        out.println("<p>Результат: "
                + (hit ? "Попадание" : "Промах") + "</p>");

        out.println("<a href=\"" + request.getContextPath()
                + "/\">Новая проверка</a>");

        out.println("</body>");
        out.println("</html>");
    }
}
