package com.annu.personal_finance_assistant;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:postgresql://localhost:5432/personal_finance_test_db"
})
class PersonalFinanceAssistantApplicationTests {

    @Test
    void contextLoads() {
    }
}