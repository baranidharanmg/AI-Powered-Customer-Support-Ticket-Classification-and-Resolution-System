package com.smartsupport.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.smartsupport.dto.TicketRequest;
import com.smartsupport.dto.TicketUpdateRequest;
import com.smartsupport.entity.Ticket;
import com.smartsupport.repository.TicketRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TicketControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private TicketRepository ticketRepository;

    @BeforeEach
    void cleanDatabase() {
        ticketRepository.deleteAll();
    }

    @Test
    void shouldCreateRetrieveUpdateSearchAndDeleteTicket() throws Exception {
        TicketRequest request = new TicketRequest(
                "Rohan Verma",
                "rohan@example.com",
                "Application crash and system crash",
                "The software throws an exception whenever I open reports."
        );

        MvcResult createResult = mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.category", is("Technical")))
                .andExpect(jsonPath("$.department", is("Technical Support")))
                .andExpect(jsonPath("$.priority", is("Critical")))
                .andExpect(jsonPath("$.status", is("Open")))
                .andReturn();

        Ticket created = objectMapper.readValue(createResult.getResponse().getContentAsString(), Ticket.class);

        mockMvc.perform(get("/api/tickets/{id}", created.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ticketId", is(created.getTicketId())))
                .andExpect(jsonPath("$.customerName", is("Rohan Verma")));

        TicketUpdateRequest updateRequest = new TicketUpdateRequest("Resolved");
        mockMvc.perform(put("/api/tickets/{id}", created.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("Resolved")));

        mockMvc.perform(get("/api/tickets/search").param("keyword", "Rohan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(get("/api/tickets/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalTickets", is(1)))
                .andExpect(jsonPath("$.resolvedTickets", is(1)));

        mockMvc.perform(delete("/api/tickets/{id}", created.getId()))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/tickets/{id}", created.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void shouldReturnBadRequestForInvalidTicketInput() throws Exception {
        TicketRequest invalidRequest = new TicketRequest("", "not-an-email", "ab", "123");

        mockMvc.perform(post("/api/tickets")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.customerName").exists())
                .andExpect(jsonPath("$.fieldErrors.customerEmail").exists());
    }

    @Test
    void shouldReturnNotFoundForMissingTicket() throws Exception {
        mockMvc.perform(get("/api/tickets/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status", is(404)));
    }
}
