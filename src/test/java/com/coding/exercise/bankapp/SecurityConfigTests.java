package com.coding.exercise.bankapp;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.ApplicationContext;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = {
		"spring.security.user.password=test-password",
		"spring.datasource.generate-unique-name=true" })
public class SecurityConfigTests {

	@Autowired
	private TestRestTemplate restTemplate;

	@Autowired
	private ApplicationContext applicationContext;

	@Test
	public void apiRejectsAnonymousRequests() {
		assertEquals(HttpStatus.UNAUTHORIZED, restTemplate.getForEntity("/customers/all", String.class).getStatusCode());
		assertEquals(HttpStatus.UNAUTHORIZED, restTemplate.getForEntity("/accounts/3000", String.class).getStatusCode());
	}

	@Test
	public void apiRejectsWrongPassword() {
		assertEquals(HttpStatus.UNAUTHORIZED, restTemplate.withBasicAuth("bankapp", "changeit")
				.getForEntity("/customers/all", String.class).getStatusCode());
	}

	@Test
	public void apiAcceptsHttpBasicCredentials() {
		assertEquals(HttpStatus.OK, restTemplate.withBasicAuth("bankapp", "test-password")
				.getForEntity("/customers/all", String.class).getStatusCode());
	}

	@Test
	public void formPostCannotBeTunneledToDelete() {
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("_method", "DELETE");
		assertEquals(HttpStatus.METHOD_NOT_ALLOWED, restTemplate.withBasicAuth("bankapp", "test-password")
				.postForEntity("/customers/1001", form, String.class).getStatusCode());
	}

	@Test
	public void h2ConsoleIsDisabledAndNotPublic() {
		assertFalse(applicationContext.containsBean("h2Console"));
		assertEquals(HttpStatus.UNAUTHORIZED, restTemplate.getForEntity("/h2-console/", String.class).getStatusCode());
	}
}
