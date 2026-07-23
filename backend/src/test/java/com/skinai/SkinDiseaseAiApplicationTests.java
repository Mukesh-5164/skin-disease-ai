package com.skinai;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Basic context-load smoke test.
 * Uses a test profile so the DB connection is not required during CI/unit builds.
 * To run a full integration test (with DB), remove @ActiveProfiles or add
 * a src/test/resources/application-test.properties that overrides the datasource.
 */
@SpringBootTest
@ActiveProfiles("test")
class SkinDiseaseAiApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring ApplicationContext starts without errors.
    }

}
