package com.company.helpdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.helpdesk.dto.DashboardSummary;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;
import com.company.helpdesk.repo.TicketRepository;
import com.company.helpdesk.service.DashboardService;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTests {

    @Mock TicketRepository ticketRepository;        // the fake
    @InjectMocks DashboardService dashboardService; // the real service, given the fake

    @Test
    void showsZeroForValuesWithNoTickets() {
        when(ticketRepository.count()).thenReturn(3L);
        when(ticketRepository.countByStatus())
                .thenReturn(List.<Object[]>of(new Object[] { TicketStatus.OPEN, 3L }));
        when(ticketRepository.countByPriority())
                .thenReturn(List.<Object[]>of(new Object[] { TicketPriority.HIGH, 3L }));

        DashboardSummary summary = dashboardService.getSummary();

        assertEquals(3L, summary.total());
        assertEquals(3L, summary.byStatus().get(TicketStatus.OPEN));
        assertEquals(0L, summary.byStatus().get(TicketStatus.CLOSED));
        assertEquals(3L, summary.byPriority().get(TicketPriority.HIGH));
        assertEquals(0L, summary.byPriority().get(TicketPriority.LOW));
    }
}
