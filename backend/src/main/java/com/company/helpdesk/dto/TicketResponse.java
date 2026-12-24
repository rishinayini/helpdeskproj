package com.company.helpdesk.dto;

import java.time.LocalDateTime;

import com.company.helpdesk.entity.Ticket;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;

public record TicketResponse(
        Long id,
        String title,
        String description,
        TicketPriority priority,
        TicketStatus status,
        Long createdById,
        String createdByName,
        Long assignedToId,
        String assignedToName,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
    public static TicketResponse from(Ticket t) {
        User creator = t.getCreatedBy();
        User agent = t.getAssignedTo();               // may be null
        return new TicketResponse(
                t.getId(), t.getTitle(), t.getDescription(), t.getPriority(), t.getStatus(),
                creator.getId(), creator.getName(),
                agent == null ? null : agent.getId(),
                agent == null ? null : agent.getName(),
                t.getCreatedAt(), t.getUpdatedAt());
    }
}
