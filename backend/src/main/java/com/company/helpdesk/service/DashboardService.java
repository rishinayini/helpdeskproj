package com.company.helpdesk.service;

import java.util.EnumMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.company.helpdesk.dto.DashboardSummary;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;
import com.company.helpdesk.repo.TicketRepository;

@Service
public class DashboardService {

    private final TicketRepository ticketRepository;

    public DashboardService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
    }

    @Transactional(readOnly = true)
    public DashboardSummary getSummary() {
        // Start everything at 0, because GROUP BY skips values with no tickets
        Map<TicketStatus, Long> byStatus = new EnumMap<>(TicketStatus.class);
        for (TicketStatus status : TicketStatus.values()) {
            byStatus.put(status, 0L);
        }
        for (Object[] row : ticketRepository.countByStatus()) {
            byStatus.put((TicketStatus) row[0], (Long) row[1]);
        }

        Map<TicketPriority, Long> byPriority = new EnumMap<>(TicketPriority.class);
        for (TicketPriority priority : TicketPriority.values()) {
            byPriority.put(priority, 0L);
        }
        for (Object[] row : ticketRepository.countByPriority()) {
            byPriority.put((TicketPriority) row[0], (Long) row[1]);
        }

        return new DashboardSummary(ticketRepository.count(), byStatus, byPriority);
    }
}
