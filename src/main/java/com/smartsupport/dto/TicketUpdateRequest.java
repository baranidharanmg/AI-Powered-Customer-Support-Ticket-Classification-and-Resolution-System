package com.smartsupport.dto;

import jakarta.validation.constraints.NotBlank;

public class TicketUpdateRequest {

    @NotBlank(message = "Ticket status is required")
    private String status;

    public TicketUpdateRequest() {
    }

    public TicketUpdateRequest(String status) {
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
