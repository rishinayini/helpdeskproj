package com.company.helpdesk;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.sql.SQLException;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.CannotAcquireLockException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.company.helpdesk.dto.UserRequest;
import com.company.helpdesk.entity.User;
import com.company.helpdesk.enums.UserRole;
import com.company.helpdesk.repo.UserRepository;
import com.company.helpdesk.service.UserService;

@SpringBootTest
@AutoConfigureMockMvc
class DsqlRetryTests {

    @Autowired UserService userService;
    @Autowired MockMvc mockMvc;
    @MockitoBean UserRepository userRepository;

    private final UserRequest request = new UserRequest("Retry", "retry@example.com", UserRole.EMPLOYEE);

    private RuntimeException databaseError(String sqlState) {
        return new RuntimeException(new SQLException("test", sqlState));
    }

    @Test
    void triesAgainAfterAConflict() {
        when(userRepository.save(any(User.class)))
                .thenThrow(databaseError("40001"))
                .thenAnswer(call -> call.getArgument(0));

        assertThat(userService.create(request).email()).isEqualTo("retry@example.com");
        verify(userRepository, times(2)).save(any(User.class));
    }

    @Test
    void givesUpAfterFiveTries() {
        when(userRepository.save(any(User.class))).thenThrow(databaseError("40001"));

        assertThatThrownBy(() -> userService.create(request)).isInstanceOf(RuntimeException.class);
        verify(userRepository, times(5)).save(any(User.class));
    }

    @Test
    void doesNotRetryOtherErrors() {
        when(userRepository.save(any(User.class))).thenThrow(databaseError("23505"));

        assertThatThrownBy(() -> userService.create(request)).isInstanceOf(RuntimeException.class);
        verify(userRepository, times(1)).save(any(User.class));
    }

    @Test
    void returns409WhenEveryTryConflicts() throws Exception {
        when(userRepository.save(any(User.class)))
                .thenThrow(new CannotAcquireLockException("test", new SQLException("test", "40001")));

        mockMvc.perform(post("/api/users").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Retry\",\"email\":\"retry@example.com\",\"role\":\"EMPLOYEE\"}"))
                .andExpect(status().isConflict());
    }
}
