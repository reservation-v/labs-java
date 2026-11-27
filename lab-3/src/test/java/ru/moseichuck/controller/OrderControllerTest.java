package ru.moseichuck.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
@Transactional
class OrderControllerTest {

    @Container
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:18");

    private static final String ORDER_JSON = """
            {"customerName":"Анна","amount":42.5}
            """;

    @DynamicPropertySource
    static void databaseProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void createdOrderCanBeReadUpdatedAndDeleted() throws Exception {
        int id = createOrder();
        assertTrue(id > 0);

        mockMvc.perform(get("/orders/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.customerName").value("Анна"))
                .andExpect(jsonPath("$.amount").value(42.5));

        mockMvc.perform(put("/orders/{id}", id).contentType(APPLICATION_JSON).content("""
                        {"customerName":"Ирина","amount":80.75}
                        """))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/orders").param("customerName", "Ирина"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.amount").value(80.75));

        mockMvc.perform(delete("/orders/{id}", id)).andExpect(status().isNoContent());
        mockMvc.perform(get("/orders/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void listUsesIdOrderAndNameSearchReturnsFirstMatchingOrder() throws Exception {
        int firstId = createOrder();
        int secondId = createOrder();

        mockMvc.perform(get("/orders"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(firstId))
                .andExpect(jsonPath("$[1].id").value(secondId));
        mockMvc.perform(get("/orders").param("customerName", "Анна"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(firstId));
    }

    @Test
    void emptyDatabaseReturnsEmptyList() throws Exception {
        mockMvc.perform(get("/orders")).andExpect(status().isOk()).andExpect(content().json("[]"));
    }

    @Test
    void missingOrdersReturnNotFound() throws Exception {
        mockMvc.perform(get("/orders/0")).andExpect(status().isNotFound());
        mockMvc.perform(get("/orders").param("customerName", "Анна")).andExpect(status().isNotFound());
        mockMvc.perform(put("/orders/0").contentType(APPLICATION_JSON).content(ORDER_JSON))
                .andExpect(status().isNotFound());
        mockMvc.perform(delete("/orders/0")).andExpect(status().isNotFound());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"customerName\":\"  \",\"amount\":15}",
            "{\"amount\":15}",
            "{\"customerName\":\"Анна\"}"
    })
    void invalidOrderIsRejected(String json) throws Exception {
        mockMvc.perform(post("/orders").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
        mockMvc.perform(put("/orders/1").contentType(APPLICATION_JSON).content(json))
                .andExpect(status().isBadRequest());
    }

    private int createOrder() throws Exception {
        String body = mockMvc.perform(post("/orders").contentType(APPLICATION_JSON).content(ORDER_JSON))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return Integer.parseInt(body);
    }
}
