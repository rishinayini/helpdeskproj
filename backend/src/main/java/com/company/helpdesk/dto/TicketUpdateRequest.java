package com.company.helpdesk.dto;

 import com.company.helpdesk.enums.TicketPriority;

  import jakarta.validation.constraints.NotBlank;
  import jakarta.validation.constraints.NotNull;
  import jakarta.validation.constraints.Size;

  public record TicketUpdateRequest(
          @NotBlank(message = "Title is required") @Size(max = 200) String title,
          String description,
          @NotNull(message = "Priority is required") TicketPriority priority
  ) {}
