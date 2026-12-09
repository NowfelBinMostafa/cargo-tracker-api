package com.nowfel.cargotracker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "app.sample-data=false")
@AutoConfigureMockMvc
class ShipmentApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ObjectMapper json;

    private String createShipment(String origin, String destination) throws Exception {
        String body = """
                {"origin":"%s","destination":"%s","weightKg":500,"shipper":"Test Shipper"}
                """.formatted(origin, destination);
        String response = mvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(response);
        return node.get("trackingNumber").asText();
    }

    private void moveTo(String tn, String status, String location) throws Exception {
        mvc.perform(patch("/api/shipments/{tn}/status", tn)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"%s\",\"location\":\"%s\"}".formatted(status, location)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(status));
    }

    @Test
    void createAndFetchShipment() throws Exception {
        String tn = createShipment("yyz", "yvr");

        mvc.perform(get("/api/shipments/{tn}", tn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.origin").value("YYZ"))
                .andExpect(jsonPath("$.destination").value("YVR"))
                .andExpect(jsonPath("$.status").value("BOOKED"))
                .andExpect(jsonPath("$.allowedNextStatuses", containsInAnyOrder("RECEIVED", "CANCELLED")));
    }

    @Test
    void fullJourneyRecordsEveryEvent() throws Exception {
        String tn = createShipment("YHM", "YYC");
        moveTo(tn, "RECEIVED", "YHM");
        moveTo(tn, "LOADED", "YHM");
        moveTo(tn, "IN_TRANSIT", "YHM");
        moveTo(tn, "ARRIVED", "YYC");
        moveTo(tn, "DELIVERED", "YYC");

        mvc.perform(get("/api/shipments/{tn}/events", tn))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(6)))
                .andExpect(jsonPath("$[0].status").value("BOOKED"))
                .andExpect(jsonPath("$[5].status").value("DELIVERED"));
    }

    @Test
    void invalidTransitionReturns422() throws Exception {
        String tn = createShipment("YUL", "YHZ");

        mvc.perform(patch("/api/shipments/{tn}/status", tn)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\",\"location\":\"YHZ\"}"))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.detail", containsString("Cannot move shipment from BOOKED to DELIVERED")));
    }

    @Test
    void cannotDeliverAtWrongAirport() throws Exception {
        String tn = createShipment("YYZ", "YWG");
        moveTo(tn, "RECEIVED", "YYZ");
        moveTo(tn, "LOADED", "YYZ");
        moveTo(tn, "IN_TRANSIT", "YYZ");
        moveTo(tn, "ARRIVED", "YWG");

        mvc.perform(patch("/api/shipments/{tn}/status", tn)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DELIVERED\",\"location\":\"YEG\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void validationErrorsListTheBadFields() throws Exception {
        mvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"origin\":\"TORONTO\",\"destination\":\"YVR\",\"weightKg\":-5,\"shipper\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.origin").exists())
                .andExpect(jsonPath("$.errors.weightKg").exists())
                .andExpect(jsonPath("$.errors.shipper").exists());
    }

    @Test
    void sameOriginAndDestinationIsRejected() throws Exception {
        mvc.perform(post("/api/shipments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"origin\":\"YYZ\",\"destination\":\"yyz\",\"weightKg\":10,\"shipper\":\"X\"}"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void unknownTrackingNumberReturns404() throws Exception {
        mvc.perform(get("/api/shipments/CJ12345675"))
                .andExpect(status().isNotFound());
    }

    @Test
    void badCheckDigitReturns422() throws Exception {
        mvc.perform(get("/api/shipments/CJ12345676"))
                .andExpect(status().isUnprocessableEntity());
    }

    @Test
    void searchFiltersByStatusAndRoute() throws Exception {
        String tn = createShipment("YOW", "YQB");
        moveTo(tn, "RECEIVED", "YOW");

        mvc.perform(get("/api/shipments").param("origin", "yow").param("status", "RECEIVED"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].trackingNumber", hasItem(tn)))
                .andExpect(jsonPath("$[*].status", everyItem(is("RECEIVED"))));
    }

    @Test
    void statsReturnsCountForEveryStatus() throws Exception {
        mvc.perform(get("/api/shipments/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.BOOKED").isNumber())
                .andExpect(jsonPath("$.CANCELLED").isNumber());
    }
}
