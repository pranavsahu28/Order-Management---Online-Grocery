package com.example.grocery;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GroceryApiIntegrationTest {
    @Autowired MockMvc mvc;
    @Autowired ObjectMapper mapper;

    @Test
    void customerCrudAndNotFound() throws Exception {
        String body = "{\"name\":\"Asha\",\"email\":\"asha@example.com\",\"address\":\"Pune\",\"phone\":\"9999999999\"}";
        String response = mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.name").value("Asha"))
                .andReturn().getResponse().getContentAsString();
        long id = mapper.readTree(response).get("id").asLong();
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isOk()).andExpect(jsonPath("$.email").value("asha@example.com"));
        mvc.perform(delete("/api/customers/{id}", id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/customers/{id}", id)).andExpect(status().isNotFound());
    }

    @Test
    void createsOrderAndCalculatesTotal() throws Exception {
        long customerId = idFrom(post("/api/customers"), """
                {"name":"Ravi","email":"ravi@example.com","address":"Delhi","phone":"8888888888"}
                """);
        long riceId = idFrom(post("/api/grocery-items"), """
                {"name":"Rice","category":"Grains","price":80.50,"quantity":20}
                """);
        long milkId = idFrom(post("/api/grocery-items"), """
                {"name":"Milk","category":"Dairy","price":40.00,"quantity":10}
                """);
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerId":%d,"groceryItemIds":[%d,%d]}
                """.formatted(customerId, riceId, milkId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.items", hasSize(2)))
                .andExpect(jsonPath("$.totalPrice").value(120.5));
    }

    @Test
    void rejectsInvalidInputAndMissingRelationships() throws Exception {
        mvc.perform(post("/api/customers").contentType(MediaType.APPLICATION_JSON).content("""
                {"name":"","email":"not-email","address":"","phone":""}
                """))
                .andExpect(status().isBadRequest()).andExpect(jsonPath("$.validationErrors.email").exists());
        mvc.perform(post("/api/orders").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerId":99999,"groceryItemIds":[99999]}
                """))
                .andExpect(status().isNotFound());
    }

    private long idFrom(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request, String body) throws Exception {
        String response = mvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
        JsonNode json = mapper.readTree(response);
        return json.get("id").asLong();
    }
}
