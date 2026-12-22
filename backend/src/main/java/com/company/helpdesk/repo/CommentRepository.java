package com.company.helpdesk.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.helpdesk.entity.TicketComment;

public interface CommentRepository extends JpaRepository<TicketComment, Long> {
    List<TicketComment> findByTicketIdOrderByCreatedAtAsc(Long ticketId);
}
