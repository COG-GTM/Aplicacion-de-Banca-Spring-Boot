package com.coding.exercise.bankapp;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultMatcher;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StreamUtils;

import com.coding.exercise.bankapp.repository.AccountRepository;

@RunWith(SpringRunner.class)
@SpringBootTest(properties = "spring.datasource.generate-unique-name=true")
@AutoConfigureMockMvc
@Transactional
@WithMockUser
public class AccountOwnershipTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository accountRepository;

	@Before
	public void setUp() throws Exception {
		send(post("/customers/add"), "AddCustomer_1001.json", status().isCreated());
		send(post("/customers/add"), "AddCustomer_1002.json", status().isCreated());
		send(post("/accounts/add/1001"), "addAccountInformation3000_Customer1001.json", status().isCreated());
		send(post("/accounts/add/1001"), "addAccountInformation3001_Customer1001.json", status().isCreated());
		send(post("/accounts/add/1002"), "addAccountInformation4000_Customer1002.json", status().isCreated());
	}

	@Test
	public void transferFromAnotherCustomersAccountIsRejected() throws Exception {
		transfer(1002L, 3000L, 4000L, status().isForbidden());

		assertBalance(3000L, 4352d);
		assertBalance(4000L, 2500d);
	}

	@Test
	public void transferToAnotherCustomersAccountIsRejected() throws Exception {
		transfer(1001L, 3000L, 4000L, status().isForbidden());

		assertBalance(3000L, 4352d);
		assertBalance(4000L, 2500d);
	}

	@Test
	public void transferBetweenOwnAccountsSucceeds() throws Exception {
		transfer(1001L, 3000L, 3001L, status().isOk());

		assertBalance(3000L, 4252d);
		assertBalance(3001L, 6250d);
	}

	@Test
	public void negativeTransferIsRejected() throws Exception {
		mockMvc.perform(put("/accounts/transfer/1001")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromAccountNumber\":3000,\"toAccountNumber\":3001,\"transferAmount\":-100}"))
				.andExpect(status().isBadRequest());

		assertBalance(3000L, 4352d);
		assertBalance(3001L, 6150d);
	}

	@Test
	public void claimingAnExistingAccountNumberIsRejected() throws Exception {
		send(post("/accounts/add/1002"), "addAccountInformation3000_Customer1001.json", status().isConflict());

		transfer(1002L, 3000L, 4000L, status().isForbidden());
		assertBalance(3000L, 4352d);
	}

	@Test
	public void recreatedCustomerDoesNotInheritDeletedCustomersAccounts() throws Exception {
		mockMvc.perform(delete("/customers/1002")).andExpect(status().isOk());
		send(post("/customers/add"), "AddCustomer_1002.json", status().isCreated());
		send(post("/accounts/add/1002"), "addAccountInformation4001_Customer1002.json", status().isCreated());

		transfer(1002L, 4000L, 4001L, status().isForbidden());
		assertBalance(4000L, 2500d);
	}

	private void transfer(Long customerNumber, Long from, Long to, ResultMatcher expected) throws Exception {
		mockMvc.perform(put("/accounts/transfer/" + customerNumber)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromAccountNumber\":" + from + ",\"toAccountNumber\":" + to + ",\"transferAmount\":100}"))
				.andExpect(expected);
	}

	private void send(org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request,
			String jsonResource, ResultMatcher expected) throws Exception {
		String json = StreamUtils.copyToString(new ClassPathResource(jsonResource).getInputStream(), StandardCharsets.UTF_8);
		mockMvc.perform(request.contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(expected);
	}

	private void assertBalance(Long accountNumber, Double expected) {
		assertEquals(expected, accountRepository.findByAccountNumber(accountNumber).get().getAccountBalance());
	}
}
