package com.cloudparcel.backend;

import com.cloudparcel.backend.user.entity.Role;
import com.cloudparcel.backend.user.entity.User;
import com.cloudparcel.backend.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Testcontainers
@AutoConfigureMockMvc
@SpringBootTest(properties = "DB_PASSWORD=test")
public class UserRegistrationIntegrationTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgreSQLContainer = new PostgreSQLContainer("postgres:17");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    void contextLoads(){
    }

    @Test
    void shouldRegisterUser() throws Exception {
        String request = """
                {
                    "email": "integration@example.com",
                    "password": "Password123",
                    "firstName": "Alex",
                    "lastName": "Mydriy"
                }
                """;

        mockMvc.perform(
                post("/api/v1/users/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.email").value("integration@example.com"))
                .andExpect(jsonPath("$.role").value("CUSTOMER"))
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User user = userRepository.findByEmail("integration@example.com").orElseThrow();

        assertThat(user.getRole()).isEqualTo(Role.CUSTOMER);

        assertThat(passwordEncoder.matches("Password123" , user.getPasswordHash())).isTrue();

        assertThat(user.getPasswordHash()).isNotEqualTo("Password123");

    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {

        String request = """
                {
                    "email": "duplicate@example.com",
                    "password": "Password123",
                    "firstName": "Alex",
                    "lastName": "Mydriy"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/users/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isCreated());

        mockMvc.perform(
                        post("/api/v1/users/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isConflict());
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {

        String request = """
                {
                    "email": "invalid-email",
                    "password": "Password123",
                    "firstName": "Alex",
                    "lastName": "Mydriy"
                }
                """;

        mockMvc.perform(
                        post("/api/v1/users/register")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(request)
                )
                .andExpect(status().isBadRequest());

        assertThat(userRepository.existsByEmail("invalid-email"))
                .isFalse();
    }

}
