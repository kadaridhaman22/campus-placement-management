package com.dhaman.campusplacement;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

/**
 * Runs in CI against a real PostgreSQL service. Starting the Spring context
 * also runs Flyway and asks Hibernate to validate the migrated schema.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
@ActiveProfiles("prod")
@EnabledIfEnvironmentVariable(named = "RUN_POSTGRES_SMOKE", matches = "true")
class PostgresSchemaSmokeTest {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void flywayCreatesTheExpectedSchemaAndResumeTextUsesPostgresText() {
        Integer tableCount = jdbcTemplate.queryForObject("""
                SELECT COUNT(*)
                FROM information_schema.tables
                WHERE table_schema = 'public'
                  AND table_name IN ('candidates', 'career_profiles', 'jobs', 'job_applications')
                """, Integer.class);

        String resumeTextType = jdbcTemplate.queryForObject("""
                SELECT data_type
                FROM information_schema.columns
                WHERE table_schema = 'public'
                  AND table_name = 'career_profiles'
                  AND column_name = 'resume_text'
                """, String.class);

        assertThat(tableCount).isEqualTo(4);
        assertThat(resumeTextType).isEqualTo("text");
    }
}
