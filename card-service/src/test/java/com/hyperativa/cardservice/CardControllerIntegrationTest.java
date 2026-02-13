package com.hyperativa.cardservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hyperativa.cardservice.dto.CardDTO;
import com.hyperativa.cardservice.dto.CardResponse;
import com.hyperativa.cardservice.dto.UploadResponse;
import com.hyperativa.cardservice.repository.BatchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Paths;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@EntityScan(basePackages = "com.hyperativa.cardservice.entity")
@EnableJpaRepositories(basePackages = "com.hyperativa.cardservice.repository")
@ActiveProfiles("test")
public class CardControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private BatchRepository batchRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    @Transactional
    void testUploadBatch() throws Exception {
        byte[] content = Files.readAllBytes(Paths.get("src/test/resources/batch-test.txt"));
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "batch-test.txt",
                MediaType.TEXT_PLAIN_VALUE,
                content
        );

        String responseJson = mockMvc.perform(multipart("/cards/upload")
                        .file(file))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ObjectMapper mapper = new ObjectMapper();
        UploadResponse result = mapper.readValue(responseJson, UploadResponse.class);

        assertThat(result.batchNumber()).isNotBlank();
        assertThat(result.totalCards()).isGreaterThan(0);
        assertThat(result.successfulCards()).isGreaterThan(0);

        assertThat(batchRepository.findById(result.id()).isPresent()).isEqualTo(true);
        assertThat(batchRepository.findById(result.id()).get().getCards().size()).isEqualTo(result.successfulCards());

        result.failedCardIdentifiers().forEach(System.out::println);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void testSingleCard() throws Exception {

        CardDTO cardDTO = new CardDTO("123456789123456");

        mockMvc.perform(post("/cards")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void testDuplicatedSingleCard() throws Exception {

        CardDTO cardDTO = new CardDTO("723456789123456");

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isOk());

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void testCheckCard() throws Exception {

        CardDTO cardDTO = new CardDTO("223456789123456");

        mockMvc.perform(post("/cards")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cardDTO)))
                .andExpect(status().isOk());

        String responseJson = mockMvc.perform(get("/cards/223456789123456")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ObjectMapper mapper = new ObjectMapper();
        CardResponse result = mapper.readValue(responseJson, CardResponse.class);

        assertThat(result).isNotNull();
        assertThat(result.exists()).isEqualTo(true);
    }

    @Test
    @WithMockUser(username = "admin", roles = {"USER"})
    void testCheckCardIsFalse() throws Exception {

        String responseJson = mockMvc.perform(get("/cards/823456789123456")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        ObjectMapper mapper = new ObjectMapper();
        CardResponse result = mapper.readValue(responseJson, CardResponse.class);

        assertThat(result).isNotNull();
        assertThat(result.exists()).isEqualTo(false);
    }
}
