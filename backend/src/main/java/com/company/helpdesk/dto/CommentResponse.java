package com.company.helpdesk.dto;

import java.time.LocalDateTime;

import com.company.helpdesk.entity.TicketComment;

// What the API sends back for a comment (never the entity itself)
public record CommentResponse(
        Long id,
        Long ticketId,
        Long userId,
        String userName,
        String comment,
        LocalDateTime createdAt
) {
    public static CommentResponse from(TicketComment c) {
        return new CommentResponse(
                c.getId(),
                c.getTicket().getId(),
                c.getUser().getId(),
                c.getUser().getName(),
                c.getComment(),
                c.getCreatedAt());
    }
}
