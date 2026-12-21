package com.coding.exercise.bankapp.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import com.coding.exercise.bankapp.service.BankingServiceImpl;

@SpringBootTest
@AutoConfigureMockMvc
class CustomerControllerSecurityTests {

	private static final String CUSTOMER_JSON = "{\"firstName\":\"Test\",\"lastName\":\"Customer\"}";

	private static final RequestPostProcessor OWNER_OF_1001 = user("1001").roles("CUSTOMER");

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private BankingServiceImpl bankingService;

	@Value("${spring.security.user.name}")
	private String adminName;

	@Value("${spring.security.user.password}")
	private String adminPassword;

	@Test
	void anonymousCallersAreRejected() throws Exception {
		mockMvc.perform(get("/customers/all")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/customers/1001")).andExpect(status().isUnauthorized());
		mockMvc.perform(put("/customers/1001").contentType(MediaType.APPLICATION_JSON).content(CUSTOMER_JSON))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(delete("/customers/1001")).andExpect(status().isUnauthorized());
		mockMvc.perform(post("/customers/add").contentType(MediaType.APPLICATION_JSON).content(CUSTOMER_JSON))
				.andExpect(status().isUnauthorized());
		mockMvc.perform(get("/accounts/3000")).andExpect(status().isUnauthorized());
	}

	@Test
	void wrongPasswordIsRejected() throws Exception {
		mockMvc.perform(get("/customers/all").with(httpBasic(adminName, adminPassword + "-wrong")))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void customerCannotListOrDeleteCustomers() throws Exception {
		mockMvc.perform(get("/customers/all").with(OWNER_OF_1001)).andExpect(status().isForbidden());
		mockMvc.perform(delete("/customers/1001").with(OWNER_OF_1001)).andExpect(status().isForbidden());
	}

	@Test
	void customerCannotReadOrUpdateAnotherCustomer() throws Exception {
		mockMvc.perform(get("/customers/1000").with(OWNER_OF_1001)).andExpect(status().isForbidden());
		mockMvc.perform(put("/customers/1000").with(OWNER_OF_1001).contentType(MediaType.APPLICATION_JSON)
				.content(CUSTOMER_JSON)).andExpect(status().isForbidden());
	}

	@Test
	void nonCustomerPrincipalNamedLikeACustomerIsRejected() throws Exception {
		mockMvc.perform(get("/customers/1001").with(user("1001").roles("USER"))).andExpect(status().isForbidden());
	}

	@Test
	void customerCanReadAndUpdateOwnRecord() throws Exception {
		mockMvc.perform(get("/customers/1001").with(OWNER_OF_1001)).andExpect(status().isOk());
		mockMvc.perform(put("/customers/1001").with(OWNER_OF_1001).contentType(MediaType.APPLICATION_JSON)
				.content(CUSTOMER_JSON)).andExpect(status().isOk());
		verify(bankingService).findByCustomerNumber(1001L);
		verify(bankingService).updateCustomer(any(), eq(1001L));
	}

	@Test
	void authenticatedCustomerCanAddCustomer() throws Exception {
		mockMvc.perform(post("/customers/add").with(OWNER_OF_1001).contentType(MediaType.APPLICATION_JSON)
				.content(CUSTOMER_JSON)).andExpect(status().isOk());
		verify(bankingService).addCustomer(any());
	}

	@Test
	void adminCanUseAllCustomerEndpoints() throws Exception {
		RequestPostProcessor admin = httpBasic(adminName, adminPassword);
		mockMvc.perform(get("/customers/all").with(admin)).andExpect(status().isOk());
		mockMvc.perform(get("/customers/1000").with(admin)).andExpect(status().isOk());
		mockMvc.perform(put("/customers/1000").with(admin).contentType(MediaType.APPLICATION_JSON)
				.content(CUSTOMER_JSON)).andExpect(status().isOk());
		mockMvc.perform(delete("/customers/1000").with(admin)).andExpect(status().isOk());
		verify(bankingService).findAll();
		verify(bankingService).findByCustomerNumber(1000L);
		verify(bankingService).updateCustomer(any(), eq(1000L));
		verify(bankingService).deleteCustomer(1000L);
	}
}
