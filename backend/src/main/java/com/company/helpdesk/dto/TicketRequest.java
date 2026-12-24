package com.company.helpdesk.dto;

import com.company.helpdesk.enums.TicketPriority;

  import jakarta.validation.constraints.NotBlank;
  import jakarta.validation.constraints.NotNull;
  import jakarta.validation.constraints.Size;

  public record TicketRequest(
          @NotBlank(message = "Title is required") @Size(max = 200, message = "Title must be at most 200 characters") String title,
          String description,
          @NotNull(message = "Priority is required") TicketPriority priority,
          @NotNull(message = "createdBy (user id) is required") Long createdBy
  ) {}
