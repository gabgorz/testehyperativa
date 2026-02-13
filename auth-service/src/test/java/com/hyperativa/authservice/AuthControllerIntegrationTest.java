package com.hyperativa.authservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyperativa.authservice.dto.TokenResponse;
import com.hyperativa.authservice.dto.UserDTO;
import com.hyperativa.authservice.dto.UserResponse;
import com.hyperativa.authservice.entity.User;
import com.hyperativa.authservice.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@EntityScan(basePackages = "com.hyperativa.authservice.entity")
@EnableJpaRepositories(basePackages = "com.hyperativa.authservice.repository")
@ActiveProfiles("test")
public class AuthControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Test
    public void testCreateUser() throws Exception {
        UserDTO userDto = new UserDTO("username2", "password");
        String contentAsString = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();

        UserResponse userResponse = objectMapper.readValue(contentAsString, UserResponse.class);

        Optional<User> user = userRepository.findByUsername(userResponse.username());

        assertThat(user).isPresent();
        assertThat(user.get().getUsername()).isEqualTo(userDto.username());

    }

    @Test
    public void testLogin() throws Exception {
        UserDTO userDto = new UserDTO("username1", "password");

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk());

        String contentAsString = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();

        TokenResponse token = objectMapper.readValue(contentAsString, TokenResponse.class);

        assertThat(token).isNotNull();
        assertThat(token.token()).isNotNull();
    }

}
