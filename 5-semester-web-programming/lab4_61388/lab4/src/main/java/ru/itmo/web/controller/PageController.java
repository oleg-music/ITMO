package ru.itmo.web.controller;

import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.itmo.web.model.ResultsBean;
import ru.itmo.web.service.PointService;

import java.util.List;

@Controller // restcontroller
public class PageController {
    private final ResultsBean resultsBean;
    private final PointService pointService;

    public PageController(ResultsBean resultsBean, PointService pointService) {
        this.resultsBean = resultsBean;
        this.pointService = pointService;
    }

    @GetMapping("/")
    public String statistics(Model model) {
        ResultsBean.Statistics statistics = resultsBean.getStatistics();
        model.addAttribute("total", statistics.total());
        model.addAttribute("hits", statistics.hits());
        model.addAttribute("misses", statistics.misses());
        model.addAttribute("lastClearedAt", statistics.lastClearedAt());
        return "statistics";
    }

    @GetMapping("/points")
    public String points(@RequestParam(name = "r", required = false) String r, Model model) {
        return renderPoints(model, r);
    }

    @PostMapping("/points")
    public String checkForm(@RequestParam(name = "x", required = false) List<String> x,
                            @RequestParam(name = "y", required = false) String y,
                            @RequestParam(name = "r", required = false) String r,
                            Model model, HttpServletResponse response,
                            RedirectAttributes redirectAttributes) {
        try {
            pointService.checkForm(x, y, r);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", e.getMessage());
            return renderPoints(model, r);
        }
        return redirectToPoints(r, redirectAttributes);
    }

    @PostMapping("/points/click")
    public String checkClick(@RequestParam(name = "x", required = false) String x,
                             @RequestParam(name = "y", required = false) String y,
                             @RequestParam(name = "r", required = false) String r,
                             Model model, HttpServletResponse response,
                             RedirectAttributes redirectAttributes) {
        try {
            pointService.checkClick(x, y, r);
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            model.addAttribute("error", e.getMessage());
            return renderPoints(model, r);
        }
        return redirectToPoints(r, redirectAttributes);
    }

    @PostMapping("/clear")
    public String clear() {
        resultsBean.clear();
        return "redirect:/";
    }

    private String renderPoints(Model model, String r) {
        model.addAttribute("results", resultsBean.getResults());
        model.addAttribute("xOptions", List.of(-3, -2, -1, 0, 1, 2, 3, 4, 5));
        model.addAttribute("rOptions", List.of("1", "1.5", "2", "2.5", "3"));
        String selectedR = "";
        try {
            selectedR = formatRadius(PointService.parseRadius(r));
        } catch (IllegalArgumentException ignored) {
            // Некорректный R из адресной строки не выбираем.
        }
        model.addAttribute("selectedR", selectedR);
        return "points";
    }

    private String redirectToPoints(String r, RedirectAttributes redirectAttributes) {
        redirectAttributes.addAttribute("r", formatRadius(PointService.parseRadius(r)));
        return "redirect:/points";
    }

    private String formatRadius(double r) {
        return r == (int) r ? Integer.toString((int) r) : Double.toString(r);
    }
}
