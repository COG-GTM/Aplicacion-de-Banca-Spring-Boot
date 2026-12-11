package com.coding.exercise.bankapp;

import static org.junit.Assert.assertTrue;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.SecurityProperties;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.junit4.SpringRunner;

@RunWith(SpringRunner.class)
@SpringBootTest
public class BankingApplicationTests {

	@Autowired
	private SecurityProperties securityProperties;

	@Test
	public void contextLoads() {
	}

	@Test
	public void noDefaultApiPasswordIsConfigured() {
		assertTrue(securityProperties.getUser().isPasswordGenerated());
	}

}
