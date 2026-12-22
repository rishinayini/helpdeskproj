package com.company.helpdesk;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.company.helpdesk.dto.CommentRequest;
import com.company.helpdesk.dto.TicketResponse;
import com.company.helpdesk.entity.Ticket;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.TicketStatus;
import com.company.helpdesk.exception.BusinessRuleException;
import com.company.helpdesk.repo.CommentRepository;
import com.company.helpdesk.repo.TicketRepository;
import com.company.helpdesk.service.TicketService;
import com.company.helpdesk.service.UserService;

@ExtendWith(MockitoExtension.class)
class TicketServiceTests {

    @Mock TicketRepository ticketRepository;     // fakes
    @Mock CommentRepository commentRepository;
    @Mock UserService userService;
    @InjectMocks TicketService ticketService;    // the real service, given the fakes

    private Ticket ticket;

    @BeforeEach
    void setUp() {
        ticket = new Ticket();
        ticket.setCreatedBy(new User());
        // Whenever the service looks up ticket 1, hand it our ticket
        when(ticketRepository.findById(1L)).thenReturn(Optional.of(ticket));
    }

    @Test
    void movesAssignedTicketToInProgress() {
        ticket.setStatus(TicketStatus.OPEN);
        ticket.setAssignedTo(new User());
        when(ticketRepository.saveAndFlush(ticket)).thenReturn(ticket);

        TicketResponse response = ticketService.changeStatus(1L, TicketStatus.IN_PROGRESS);

        assertEquals(TicketStatus.IN_PROGRESS, response.status());
    }

    @Test
    void cannotStartUnassignedTicket() {
        ticket.setStatus(TicketStatus.OPEN);

        assertThrows(BusinessRuleException.class,
                () -> ticketService.changeStatus(1L, TicketStatus.IN_PROGRESS));
    }

    @Test
    void cannotSkipAStatus() {
        ticket.setStatus(TicketStatus.OPEN);

        assertThrows(BusinessRuleException.class,
                () -> ticketService.changeStatus(1L, TicketStatus.CLOSED));
        verify(ticketRepository, never()).saveAndFlush(any());   // nothing was saved
    }

    @Test
    void cannotMoveStatusBackwards() {
        ticket.setStatus(TicketStatus.RESOLVED);

        assertThrows(BusinessRuleException.class,
                () -> ticketService.changeStatus(1L, TicketStatus.OPEN));
    }

    @Test
    void cannotCommentOnClosedTicket() {
        ticket.setStatus(TicketStatus.CLOSED);

        assertThrows(BusinessRuleException.class,
                () -> ticketService.addComment(1L, new CommentRequest(2L, "Hello")));
        verify(commentRepository, never()).save(any());
    }
}
