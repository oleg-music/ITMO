package ru.itmo.web;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.FileSystemResourceLoader;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.mock.web.MockServletContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.support.AnnotationConfigWebApplicationContext;
import ru.itmo.web.config.WebConfig;
import ru.itmo.web.model.ResultsBean;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PageControllerTest {
    private AnnotationConfigWebApplicationContext context;
    private MockServletContext servletContext;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        servletContext = new MockServletContext("src/main/webapp", new FileSystemResourceLoader());
        context = new AnnotationConfigWebApplicationContext();
        context.setServletContext(servletContext);
        context.register(WebConfig.class);
        context.refresh();
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @AfterEach
    void tearDown() {
        context.close();
    }

    @Test
    void rendersBothThymeleafPagesAndKeepsStateAcrossSessions() throws Exception {
        MockHttpSession first = new MockHttpSession(servletContext);
        MockHttpSession second = new MockHttpSession(servletContext);
        mvc.perform(get("/").session(first))
                .andExpect(status().isOk())
                .andExpect(view().name("statistics"))
                .andExpect(model().attribute("total", 0))
                .andExpect(content().string(containsString("Общая статистика")));
        mvc.perform(get("/points").session(first))
                .andExpect(status().isOk())
                .andExpect(view().name("points"))
                .andExpect(content().string(containsString("61388")));
        mvc.perform(post("/points").session(first).param("x", "0", "5").param("y", "1").param("r", "2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/points?r=2"));
        mvc.perform(post("/points/click").session(second).param("x", "-0.5").param("y", "-0.5").param("r", "2"))
                .andExpect(status().is3xxRedirection());
        mvc.perform(get("/").session(second))
                .andExpect(model().attribute("total", 3))
                .andExpect(model().attribute("hits", 2))
                .andExpect(model().attribute("misses", 1));
        mvc.perform(get("/points").session(second).param("r", "2"))
                .andExpect(status().isOk())
                .andExpect(model().attribute("selectedR", "2"))
                .andExpect(content().string(containsString("data-hit=\"true\"")))
                .andExpect(content().string(containsString("Промах")));
        org.junit.jupiter.api.Assertions.assertSame(context.getBean(ResultsBean.class), servletContext.getAttribute("resultsBean"));
        mvc.perform(post("/clear").session(second))
                .andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/"));
        mvc.perform(get("/").session(first)).andExpect(model().attribute("total", 0));
        mvc.perform(get("/points").session(first))
                .andExpect(content().string(containsString("Нет проверенных точек")));
    }

    @Test
    void invalidRequestDoesNotChangeState() throws Exception {
        mvc.perform(post("/points").param("x", "0").param("y", "3").param("r", "2"))
                .andExpect(status().isBadRequest()).andExpect(view().name("points"));
        mvc.perform(post("/points/click").param("x", "NaN").param("y", "0").param("r", "2"))
                .andExpect(status().isBadRequest());
        mvc.perform(get("/")).andExpect(model().attribute("total", 0));
        mvc.perform(get("/clear")).andExpect(status().isMethodNotAllowed());
    }
}
