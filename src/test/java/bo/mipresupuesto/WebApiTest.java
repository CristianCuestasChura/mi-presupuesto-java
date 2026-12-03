package bo.mipresupuesto;

import bo.mipresupuesto.infrastructure.Main;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@SpringBootTest(classes = Main.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "app.memory=true")
class WebApiTest {
    @Autowired
    private TestRestTemplate http;

    private final ObjectMapper mapper = new ObjectMapper();

    private ResponseEntity<String> post(String path, String json) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return http.postForEntity(path, new HttpEntity<>(json, headers), String.class);
    }

    @Test
    void servesDashboardAndConfiguration() throws Exception {
        var page = http.getForEntity("/", String.class);
        Assertions.assertEquals(HttpStatus.OK, page.getStatusCode());
        Assertions.assertTrue(page.getBody().contains("MiPresupuesto"));
        Assertions.assertEquals(HttpStatus.OK, http.getForEntity("/app.js", String.class).getStatusCode());
        var response = http.getForEntity("/api/config", String.class);
        JsonNode config = mapper.readTree(response.getBody());
        Assertions.assertEquals(74, config.get("alertPercent").asInt());
        Assertions.assertEquals(200, config.get("maxExpense").asInt());
        Assertions.assertEquals(5, config.get("categories").size());
    }

    @Test
    void runsAllFourUseCasesThroughHttp() throws Exception {
        Assertions.assertEquals(HttpStatus.OK, post("/api/budgets",
                "{\"category\":\"EDUCACION\",\"amount\":100}").getStatusCode());
        var first = post("/api/expenses",
                "{\"category\":\"EDUCACION\",\"amount\":74,\"date\":\"2026-06-01\",\"description\":\"Books\"}");
        Assertions.assertEquals(HttpStatus.CREATED, first.getStatusCode());
        Assertions.assertEquals("CERCA DEL LÍMITE", mapper.readTree(first.getBody()).get("alert").asText());
        var second = post("/api/expenses",
                "{\"category\":\"EDUCACION\",\"amount\":30,\"date\":\"2026-06-02\",\"description\":\"Notes\"}");
        Assertions.assertEquals(HttpStatus.CREATED, second.getStatusCode());
        Assertions.assertEquals("EXCEDIDO", mapper.readTree(second.getBody()).get("alert").asText());
        var list = http.getForEntity("/api/expenses?month=2026-06&category=EDUCACION", String.class);
        Assertions.assertEquals(HttpStatus.OK, list.getStatusCode());
        Assertions.assertEquals(2, mapper.readTree(list.getBody()).size());
        var empty = http.getForEntity("/api/expenses?month=2026-05&category=EDUCACION", String.class);
        Assertions.assertEquals(0, mapper.readTree(empty.getBody()).size());
        var report = http.getForEntity("/api/summary?month=2026-06", String.class);
        JsonNode rows = mapper.readTree(report.getBody());
        Assertions.assertEquals(5, rows.size());
        for (JsonNode row : rows) {
            if (row.get("category").asText().equals("EDUCACION")) {
                Assertions.assertEquals(104, row.get("total").asInt());
                Assertions.assertEquals(-4, row.get("remaining").asInt());
            }
        }
        var text = http.getForEntity("/api/summary?month=2026-06&format=text", String.class);
        Assertions.assertEquals(HttpStatus.OK, text.getStatusCode());
        Assertions.assertTrue(text.getHeaders().getContentType().isCompatibleWith(MediaType.TEXT_PLAIN));
        Assertions.assertTrue(text.getBody().contains("EXCEDIDO"));
    }

    @Test
    void rejectsInvalidInputsWithClearMessages() throws Exception {
        var tooMuch = post("/api/expenses",
                "{\"category\":\"SALUD\",\"amount\":201,\"date\":\"2026-06-01\",\"description\":\"Invalid\"}");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, tooMuch.getStatusCode());
        Assertions.assertTrue(mapper.readTree(tooMuch.getBody()).get("error").asText().contains("200"));
        var future = post("/api/expenses",
                "{\"category\":\"SALUD\",\"amount\":10,\"date\":\"2999-01-01\",\"description\":\"Invalid\"}");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, future.getStatusCode());
        var category = post("/api/budgets", "{\"category\":\"INVALIDA\",\"amount\":100}");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, category.getStatusCode());
        var invalidFormat = post("/api/budgets?format=xml", "{\"category\":\"SALUD\",\"amount\":100}");
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, invalidFormat.getStatusCode());
        var badMonth = http.getForEntity("/api/summary?month=bad", String.class);
        Assertions.assertEquals(HttpStatus.BAD_REQUEST, badMonth.getStatusCode());
    }
}
