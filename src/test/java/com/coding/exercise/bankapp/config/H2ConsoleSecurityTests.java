package com.coding.exercise.bankapp.config;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

class H2ConsoleSecurityTests {

    @Nested
    @SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
    class DefaultProfile {

        @Autowired
        private TestRestTemplate restTemplate;

        @Autowired
        private ApplicationContext context;

        @Test
        void h2ConsoleIsDisabled() {
            assertThat(context.containsBean("h2Console")).isFalse();
        }

        @Test
        void anonymousCannotReachH2Console() {
            ResponseEntity<String> response = restTemplate.getForEntity("/h2-console/", String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

            ResponseEntity<String> authenticated = restTemplate.withBasicAuth("bankapp", "changeit")
                    .getForEntity("/h2-console/", String.class);
            assertThat(authenticated.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        }
    }

    @Nested
    @SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT)
    @ActiveProfiles("local")
    class LocalProfile {

        @Autowired
        private TestRestTemplate restTemplate;

        @Test
        void anonymousIsRejected() {
            ResponseEntity<String> response = restTemplate.getForEntity("/h2-console/", String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
            assertThat(response.getBody()).doesNotContain("H2 Console");
        }

        @Test
        void authenticatedUserGetsConsoleWithSameOriginFraming() {
            ResponseEntity<String> response = restTemplate.withBasicAuth("bankapp", "changeit")
                    .getForEntity("/h2-console/", String.class);
            assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(response.getHeaders().getFirst("X-Frame-Options")).isEqualTo("SAMEORIGIN");
        }
    }
}
