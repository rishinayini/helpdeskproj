package com.company.helpdesk.dto;

import com.company.helpdesk.enums.TicketStatus;

import jakarta.validation.constraints.NotNull;

public record StatusRequest(@NotNull(message = "Status is required") TicketStatus status) {}