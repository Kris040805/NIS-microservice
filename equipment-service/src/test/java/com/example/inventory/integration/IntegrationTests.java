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
    void shouldCompleteNetworkInventoryLifecycle() throws Exception {

        // Site is owned by Sites Service, so Equipment only stores its id
        Long siteId = 999L;

        // ROUTER
        MvcResult routerResult = mockMvc.perform(
                        post("/api/v1/routers")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "siteId": %d,
                                            "hostname": "lifecycle-router-01",
                                            "vendor": "Cisco",
                                            "model": "ASR1000",
                                            "serialNumber": "LIFECYCLE-RTR-001",
                                            "managementIp": "192.168.1.10",
                                            "softwareVersion": "17.1",
                                            "status": "IN_SERVICE"
                                        }
                                        """.formatted(siteId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.siteId").value(siteId))
                .andExpect(jsonPath("$.hostname").value("lifecycle-router-01"))
                .andExpect(jsonPath("$.serialNumber").value("LIFECYCLE-RTR-001"))
                .andExpect(jsonPath("$.status").value("IN_SERVICE"))
                .andReturn();

        JsonNode routerJson = new ObjectMapper()
                .readTree(routerResult.getResponse().getContentAsString());

        Long routerId = routerJson.get("id").asLong();


        // SHELF
        MvcResult shelfResult = mockMvc.perform(
                        post("/api/v1/shelves")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "routerId": %d,
                                            "shelfNumber": 1,
                                            "shelfType": "STANDARD",
                                            "serialNumber": "LIFECYCLE-SHELF-001",
                                            "totalSlots": 4,
                                            "status": "IN_SERVICE"
                                        }
                                        """.formatted(routerId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.routerId").value(routerId))
                .andExpect(jsonPath("$.shelfNumber").value(1))
                .andExpect(jsonPath("$.serialNumber").value("LIFECYCLE-SHELF-001"))
                .andExpect(jsonPath("$.totalSlots").value(4))
                .andExpect(jsonPath("$.status").value("IN_SERVICE"))
                .andReturn();

        JsonNode shelfJson = new ObjectMapper()
                .readTree(shelfResult.getResponse().getContentAsString());

        Long shelfId = shelfJson.get("id").asLong();


        // SLOT
        MvcResult slotResult = mockMvc.perform(
                        post("/api/v1/slots")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "shelfId": %d,
                                            "slotNumber": 1,
                                            "slotType": "LINE",
                                            "status": "EMPTY"
                                        }
                                        """.formatted(shelfId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.shelfId").value(shelfId))
                .andExpect(jsonPath("$.slotNumber").value(1))
                .andExpect(jsonPath("$.slotType").value("LINE"))
                .andExpect(jsonPath("$.status").value("EMPTY"))
                .andReturn();

        JsonNode slotJson = new ObjectMapper()
                .readTree(slotResult.getResponse().getContentAsString());

        Long slotId = slotJson.get("id").asLong();


        // INSTALL CARD
        MvcResult cardResult = mockMvc.perform(
                        post("/api/v1/slots/{id}/card", slotId)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {
                                            "partNumber": "PN-LIFECYCLE-001",
                                            "serialNumber": "LIFECYCLE-CARD-001",
                                            "cardType": "LINE_CARD",
                                            "portCount": 24,
                                            "hardwareRevision": "REV-A"
                                        }
                                        """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.partNumber").value("PN-LIFECYCLE-001"))
                .andExpect(jsonPath("$.serialNumber").value("LIFECYCLE-CARD-001"))
                .andExpect(jsonPath("$.cardType").value("LINE_CARD"))
                .andExpect(jsonPath("$.portCount").value(24))
                .andExpect(jsonPath("$.hardwareRevision").value("REV-A"))
                .andExpect(jsonPath("$.status").value("INSTALLED"))
                .andReturn();

        JsonNode cardJson = new ObjectMapper()
                .readTree(cardResult.getResponse().getContentAsString());

        Long cardId = cardJson.get("id").asLong();


        // TREE
        mockMvc.perform(
                        get("/api/v1/routers/{id}/tree", routerId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(routerId))
                .andExpect(jsonPath("$.hostname").value("lifecycle-router-01"))
                .andExpect(jsonPath("$.shelves[0].id").value(shelfId))
                .andExpect(jsonPath("$.shelves[0].shelfNumber").value(1))
                .andExpect(jsonPath("$.shelves[0].slots[0].id").value(slotId))
                .andExpect(jsonPath("$.shelves[0].slots[0].slotNumber").value(1))
                .andExpect(jsonPath("$.shelves[0].slots[0].card.id").value(cardId))
                .andExpect(jsonPath("$.shelves[0].slots[0].card.serialNumber")
                        .value("LIFECYCLE-CARD-001"))
                .andExpect(jsonPath("$.shelves[0].slots[0].card.status")
                        .value("INSTALLED"));


        // REMOVE CARD
        mockMvc.perform(
                        delete("/api/v1/slots/{id}/card", slotId))
                .andExpect(status().isNoContent());

        // VERIFY CARD REMOVED
        mockMvc.perform(
                        get("/api/v1/slots/{id}/card", slotId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

        // VERIFY SLOT IS EMPTY
        mockMvc.perform(
                        get("/api/v1/slots/{id}", slotId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(slotId))
                .andExpect(jsonPath("$.status").value("EMPTY"));

        // ROUTERS BY SITE
        mockMvc.perform(
                        get("/api/v1/routers")
                                .param("siteId", siteId.toString())
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.items[0].id").value(routerId));

        mockMvc.perform(
                        get("/api/v1/sites/{id}/routers", siteId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(routerId));

        // DELETE ALL EQUIPMENT OF THE SITE
        mockMvc.perform(
                        delete("/api/v1/routers")
                                .param("siteId", siteId.toString()))
                .andExpect(status().isNoContent());

        // VERIFY ROUTER DELETED
        mockMvc.perform(
                        get("/api/v1/routers/{id}", routerId)
                                .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound());

    }


}
