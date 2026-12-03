
package com.annu.personal_finance_assistant.integration;

import com.annu.personal_finance_assistant.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/personal_finance_test_db"
})
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    private static final String EMAIL = "test@example.com";
    private static final String PASSWORD = "TestPassword123";

    private static final String REGISTER_REQUEST = """
            {
                "fullName": "Test User",
                "email": "test@example.com",
                "password": "TestPassword123"
            }
            """;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    private void registerUser() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_REQUEST))
                .andExpect(status().isOk());
    }

    private String loginAndGetToken() throws Exception {
        return mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "TestPassword123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    @Test
    void shouldRegisterUserSuccessfully() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_REQUEST))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.fullName").value("Test User"))
                .andExpect(jsonPath("$.password").doesNotExist());

        assertTrue(userRepository.existsByEmail(EMAIL));
    }

    @Test
    void shouldStoreEncodedPassword() throws Exception {
        registerUser();

        var user = userRepository.findByEmail(EMAIL)
                .orElseThrow();

        assertNotEquals(PASSWORD, user.getPassword());
        assertTrue(passwordEncoder.matches(
                PASSWORD, user.getPassword()));
    }

    @Test
    void shouldRejectDuplicateEmail() throws Exception {
        registerUser();

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(REGISTER_REQUEST))
                .andExpect(status().isBadRequest());

        assertEquals(1L, userRepository.count());
    }

    @Test
    void shouldRejectInvalidEmail() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Test User",
                                    "email": "invalid-email",
                                    "password": "TestPassword123"
                                }
                                """))
                .andExpect(status().isBadRequest());

        assertEquals(0L, userRepository.count());
    }

    @Test
    void shouldRejectShortPassword() throws Exception {
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "fullName": "Test User",
                                    "email": "test@example.com",
                                    "password": "123"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldLoginSuccessfully() throws Exception {
        registerUser();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "TestPassword123"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.password").doesNotExist());
    }

    @Test
    void shouldRejectIncorrectPassword() throws Exception {
        registerUser();

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "test@example.com",
                                    "password": "WrongPassword"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectUnknownUser() throws Exception {
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                    "email": "unknown@example.com",
                                    "password": "TestPassword123"
                                }
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldAccessProtectedEndpointWithValidToken()
            throws Exception {

        registerUser();

        String response = loginAndGetToken();

        String token = com.jayway.jsonpath.JsonPath
                .read(response, "$.accessToken");

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.message")
                        .value("Authenticated successfully"));
    }

    @Test
    void shouldRejectRequestWithoutToken() throws Exception {
        mockMvc.perform(get("/api/users/me"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldRejectTamperedToken() throws Exception {
        registerUser();

        String response = loginAndGetToken();

        String token = com.jayway.jsonpath.JsonPath
                .read(response, "$.accessToken");

        String[] parts = token.split("\\.");

        String signature = parts[2];

        String modifiedSignature =
                (signature.charAt(0) == 'A' ? "B" : "A")
                        + signature.substring(1);

        String tamperedToken =
                parts[0] + "." + parts[1] + "." + modifiedSignature;

        mockMvc.perform(get("/api/users/me")
                        .header("Authorization",
                                "Bearer " + tamperedToken))
                .andExpect(status().isUnauthorized());
    }
}
