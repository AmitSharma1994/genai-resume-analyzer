package dev.lab;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.context.ActiveProfiles;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class ComparisonTest {
    @Autowired MockMvc api;

    @Test void gapsUseUniqueJobSkills() throws Exception {
        api.perform(post("/compare").contentType("application/json").content("""
            {"resume":"Java and Kafka","jobDescription":"Java Java AWS Kafka"}
            """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.coveragePercent").value(67))
            .andExpect(jsonPath("$.missing[0]").value("AWS"))
            .andExpect(jsonPath("$.questions.length()").value(1));
    }

    @Test void unknownSkillsHaveNoPercentage() throws Exception {
        api.perform(post("/compare").contentType("application/json").content("""
            {"resume":"Java","jobDescription":"TypeScript"}
            """))
            .andExpect(status().isOk()).andExpect(jsonPath("$.coveragePercent").isEmpty());
    }

    @Test void missingJobRejected() throws Exception {
        api.perform(post("/compare").contentType("application/json").content("""
            {"resume":"AWS"}
            """)).andExpect(status().isBadRequest());
    }
}
