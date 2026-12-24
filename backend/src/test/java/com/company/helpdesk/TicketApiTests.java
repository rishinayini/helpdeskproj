package com.company.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import com.company.helpdesk.entity.Ticket;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.TicketPriority;
import com.company.helpdesk.enums.UserRole;
import com.company.helpdesk.repo.TicketRepository;
import com.company.helpdesk.repo.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // undoes each test's data afterwards
class TicketApiTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired TicketRepository ticketRepository;

    private User employee;
    private User agent;
    private Ticket ticket;

    // Runs before every test: one employee, one agent, one open ticket
    @BeforeEach
    void createData() {
        employee = saveUser("Test Employee", "employee-test@example.com", UserRole.EMPLOYEE);
        agent = saveUser("Test Agent", "agent-test@example.com", UserRole.SUPPORT_AGENT);

        ticket = new Ticket();
        ticket.setTitle("Test ticket");
        ticket.setPriority(TicketPriority.HIGH);
        ticket.setCreatedBy(employee);
        ticketRepository.save(ticket);
    }

    private User saveUser(String name, String email, UserRole role) {
        User user = new User();
        user.setName(name);
        user.setEmail(email);
        user.setRole(role);
        return userRepository.save(user);
    }

    private ResultActions postJson(String url, String json) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private ResultActions patchJson(String url, String json) throws Exception {
        return mockMvc.perform(patch(url).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    // ---------- Tickets ----------

    @Test
    void createsTicketAsOpen() throws Exception {
        postJson("/api/tickets", """
                { "title": "Broken mouse", "description": "No clicks", "priority": "LOW", "createdBy": %d }
                """.formatted(employee.getId()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Broken mouse"))
                .andExpect(jsonPath("$.status").value("OPEN"));
    }

    @Test
    void getsExistingTicket() throws Exception {
        mockMvc.perform(get("/api/tickets/" + ticket.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Test ticket"))
                .andExpect(jsonPath("$.createdByName").value("Test Employee"));
    }

    @Test
    void returns404ForMissingTicket() throws Exception {
        mockMvc.perform(get("/api/tickets/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        postJson("/api/tickets", """
                { "title": " ", "priority": "LOW", "createdBy": %d }
                """.formatted(employee.getId()))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.title").exists());
    }

    @Test
    void rejectsInvalidPriority() throws Exception {
        postJson("/api/tickets", """
                { "title": "Broken mouse", "priority": "BANANA", "createdBy": %d }
                """.formatted(employee.getId()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsMissingCreator() throws Exception {
        postJson("/api/tickets", """
                { "title": "Broken mouse", "priority": "LOW", "createdBy": 999999 }
                """)
                .andExpect(status().isNotFound());
    }

    // ---------- Assignment ----------

    @Test
    void assignsSupportAgent() throws Exception {
        patchJson("/api/tickets/" + ticket.getId() + "/assign",
                "{ \"assignedTo\": " + agent.getId() + " }")
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.assignedToName").value("Test Agent"));
    }

    @Test
    void rejectsAssigningAnEmployee() throws Exception {
        patchJson("/api/tickets/" + ticket.getId() + "/assign",
                "{ \"assignedTo\": " + employee.getId() + " }")
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsAssigningMissingUser() throws Exception {
        patchJson("/api/tickets/" + ticket.getId() + "/assign", "{ \"assignedTo\": 999999 }")
                .andExpect(status().isNotFound());
    }

    // ---------- Status ----------

    @Test
    void rejectsInvalidStatus() throws Exception {
        patchJson("/api/tickets/" + ticket.getId() + "/status", "{ \"status\": \"BANANA\" }")
                .andExpect(status().isBadRequest());
    }

    // ---------- Comments ----------

    @Test
    void addsCommentAndListsIt() throws Exception {
        String url = "/api/tickets/" + ticket.getId() + "/comments";

        postJson(url, """
                { "userId": %d, "comment": "Looking into it" }
                """.formatted(agent.getId()))
                .andExpect(status().isCreated());

        mockMvc.perform(get(url))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].comment").value("Looking into it"));
    }

    @Test
    void rejectsBlankComment() throws Exception {
        postJson("/api/tickets/" + ticket.getId() + "/comments", """
                { "userId": %d, "comment": " " }
                """.formatted(agent.getId()))
                .andExpect(status().isBadRequest());
    }

    @Test
    void rejectsCommentOnMissingTicket() throws Exception {
        postJson("/api/tickets/999999/comments", """
                { "userId": %d, "comment": "Hello" }
                """.formatted(agent.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsCommentFromMissingUser() throws Exception {
        postJson("/api/tickets/" + ticket.getId() + "/comments", """
                { "userId": 999999, "comment": "Hello" }
                """)
                .andExpect(status().isNotFound());
    }
}
