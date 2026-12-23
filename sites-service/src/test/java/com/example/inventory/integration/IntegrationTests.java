package com.example.inventory.integration;


import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;


@SpringBootTest
@AutoConfigureMockMvc
public class IntegrationTests {

    @Autowired
    private MockMvc mockMvc;


    @Test
    void shouldCompleteSiteCrudFlow() throws Exception {

        // POST
        MvcResult result = mockMvc.perform(
                        post("/api/v1/sites")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                        {
                                                            "siteCode": "TEST-SITE-001",
                                                            "name": "Integration Test Site",
                                                            "address": "Test Address",
                                                            "city": "Sofia",
                                                            "countryCode": "BG",
                                                            "latitude": 42.6977,
                                                            "longitude": 23.3219,
                                                            "status": "ACTIVE"
                                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.siteCode").value("TEST-SITE-001"))
                .andExpect(jsonPath("$.name").value("Integration Test Site"))
                .andExpect(jsonPath("$.city").value("Sofia"))
                .andExpect(jsonPath("$.countryCode").value("BG"))
                .andExpect(jsonPath("$.status").value("ACTIVE"))
                .andReturn();

        String response = result.getResponse().getContentAsString();

        JsonNode json = new ObjectMapper().readTree(response);

        Long siteId = json.get("id").asLong();


        // GET
        mockMvc.perform(get("/api/v1/sites/{id}", siteId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(siteId))
                .andExpect(jsonPath("$.siteCode").value("TEST-SITE-001"))
                .andExpect(jsonPath("$.name").value("Integration Test Site"))
                .andExpect(jsonPath("$.city").value("Sofia"))
                .andExpect(jsonPath("$.countryCode").value("BG"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));


        // PUT
        mockMvc.perform(put("/api/v1/sites/{id}", siteId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                           {
                                                                               "siteCode": "TEST-SITE-001",
                                                                               "name": "Updated Integration Test Site",
                                                                               "address": "Updated Test Address",
                                                                               "city": "Plovdiv",
                                                                               "countryCode": "BG",
                                                                               "latitude": 42.1354,
                                                                               "longitude": 24.7453,
                                                                               "status": "ACTIVE"
                                                                           }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(siteId))
                .andExpect(jsonPath("$.siteCode").value("TEST-SITE-001"))
                .andExpect(jsonPath("$.name").value("Updated Integration Test Site"))
                .andExpect(jsonPath("$.address").value("Updated Test Address"))
                .andExpect(jsonPath("$.city").value("Plovdiv"))
                .andExpect(jsonPath("$.countryCode").value("BG"))
                .andExpect(jsonPath("$.latitude").value(42.1354))
                .andExpect(jsonPath("$.longitude").value(24.7453))
                .andExpect(jsonPath("$.status").value("ACTIVE"));


        // PATCH
        mockMvc.perform(
                        patch("/api/v1/sites/{id}", siteId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                                      {
                                                        "name": "Patched Integration Test Site"
                                                      }
                                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(siteId))
                .andExpect(jsonPath("$.siteCode").value("TEST-SITE-001"))
                .andExpect(jsonPath("$.name").value("Patched Integration Test Site"))
                .andExpect(jsonPath("$.address").value("Updated Test Address"))
                .andExpect(jsonPath("$.city").value("Plovdiv"))
                .andExpect(jsonPath("$.countryCode").value("BG"))
                .andExpect(jsonPath("$.latitude").value(42.1354))
                .andExpect(jsonPath("$.longitude").value(24.7453))
                .andExpect(jsonPath("$.status").value("ACTIVE"));


        // DELETE
        mockMvc.perform(
                        delete("/api/v1/sites/{id}", siteId))
                .andExpect(status().isNoContent());


        // GET (should be Not Found)
        mockMvc.perform(
                        get("/api/v1/sites/{id}", siteId))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));


    }


}
