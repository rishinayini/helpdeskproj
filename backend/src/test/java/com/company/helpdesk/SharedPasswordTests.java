package com.company.helpdesk;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.forwardedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "app.password=test-only-password")
@AutoConfigureMockMvc
class SharedPasswordTests {

    @Autowired MockMvc mockMvc;

    @Test
    void blocksRequestsWithoutThePassword() throws Exception {
        mockMvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/tickets/5")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/swagger-ui.html")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/users").with(httpBasic("helpdesk", "wrong"))).andExpect(status().isUnauthorized());
    }

    @Test
    void allowsRequestsWithThePassword() throws Exception {
        mockMvc.perform(get("/api/users").with(httpBasic("helpdesk", "test-only-password")))
                .andExpect(status().isOk());
        mockMvc.perform(get("/tickets/5").with(httpBasic("helpdesk", "test-only-password")))
                .andExpect(forwardedUrl("/index.html"));
    }

    @Test
    void healthCheckStaysOpen() throws Exception {
        mockMvc.perform(get("/api/hello")).andExpect(status().isOk());
    }
}
