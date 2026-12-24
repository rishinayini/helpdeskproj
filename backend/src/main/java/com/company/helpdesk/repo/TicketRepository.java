package com.company.helpdesk.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.company.helpdesk.entity.Ticket;

public interface TicketRepository extends JpaRepository<Ticket, Long>, JpaSpecificationExecutor<Ticket> {

    // Each row is [status, count]
    @Query("select t.status, count(t) from Ticket t group by t.status")
    List<Object[]> countByStatus();

    // Each row is [priority, count]
    @Query("select t.priority, count(t) from Ticket t group by t.priority")
    List<Object[]> countByPriority();
}
