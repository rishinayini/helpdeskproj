package com.company.helpdesk.dto;

import jakarta.validation.constraints.NotNull;

public record AssignRequest(@NotNull(message = "assignedTo (agent id) is required") Long assignedTo) {}
