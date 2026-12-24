package com.company.helpdesk;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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

import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.UserRole;
import com.company.helpdesk.repo.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional   // undoes each test's data afterwards
class UserApiTests {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;

    private User existing;

    @BeforeEach
    void createUser() {
        existing = new User();
        existing.setName("Existing User");
        existing.setEmail("existing-test@example.com");
        existing.setRole(UserRole.EMPLOYEE);
        userRepository.save(existing);
    }

    // Sends POST /api/users with this JSON body
    private ResultActions postUser(String json) throws Exception {
        return mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void createsUser() throws Exception {
        postUser("""
                { "name": "New User", "email": "new-test@example.com", "role": "EMPLOYEE" }
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.email").value("new-test@example.com"));
    }

    @Test
    void getsExistingUser() throws Exception {
        mockMvc.perform(get("/api/users/" + existing.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Existing User"));
    }

    @Test
    void returns404ForMissingUser() throws Exception {
        mockMvc.perform(get("/api/users/999999"))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsInvalidEmail() throws Exception {
        postUser("""
                { "name": "Bad Email", "email": "not-an-email", "role": "EMPLOYEE" }
                """)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.email").exists());
    }

    @Test
    void rejectsMissingFields() throws Exception {
        postUser("{}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.role").exists());
    }

    @Test
    void rejectsDuplicateEmail() throws Exception {
        postUser("""
                { "name": "Copycat", "email": "existing-test@example.com", "role": "EMPLOYEE" }
                """)
                .andExpect(status().isConflict());
    }
}
