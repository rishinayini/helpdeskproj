package com.company.helpdesk.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.company.helpdesk.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
