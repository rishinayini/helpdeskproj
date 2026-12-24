package com.company.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.company.helpdesk.entity.Ticket;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.TicketStatus;
import com.company.helpdesk.enums.UserRole;
import com.company.helpdesk.repo.TicketRepository;
import com.company.helpdesk.repo.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // undoes each test's data afterwards, so your real tickets aren't touched
class TicketFilterTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired TicketRepository ticketRepository;

    private User creator;

    @BeforeEach
    void createTickets() {
        creator = new User();
        creator.setName("Filter Tester");
        creator.setEmail("filter-tester@example.com");
        creator.setRole(UserRole.EMPLOYEE);
        userRepository.save(creator);

        saveTicket("FilterTest A", TicketStatus.OPEN, TicketPriority.HIGH);
        saveTicket("FilterTest B", TicketStatus.OPEN, TicketPriority.LOW);
        saveTicket("FilterTest C", TicketStatus.CLOSED, TicketPriority.HIGH);
    }

    private void saveTicket(String title, TicketStatus status, TicketPriority priority) {
        Ticket ticket = new Ticket();
        ticket.setTitle(title);
        ticket.setStatus(status);
        ticket.setPriority(priority);
        ticket.setCreatedBy(creator);
        ticketRepository.save(ticket);
    }

    @Test
    void filtersByStatusAndPriorityTogether() throws Exception {
        mockMvc.perform(get("/api/tickets?search=filtertest&status=OPEN&priority=HIGH"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.content[0].title").value("FilterTest A"));
    }

    @Test
    void returnsTheRequestedPageInSortedOrder() throws Exception {
        // C, B, A sorted descending with 2 per page, so page 1 holds only A
        mockMvc.perform(get("/api/tickets?search=filtertest&sort=title,desc&size=2&page=1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].title").value("FilterTest A"));
    }

    @Test
    void rejectsInvalidStatus() throws Exception {
        mockMvc.perform(get("/api/tickets?status=BANANA"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsUnknownSortField() throws Exception {
        mockMvc.perform(get("/api/tickets?sort=banana"))
                .andExpect(status().isBadRequest());
    }
}
