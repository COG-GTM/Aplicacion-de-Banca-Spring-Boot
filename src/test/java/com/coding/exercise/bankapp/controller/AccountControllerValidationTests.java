package com.coding.exercise.bankapp.controller;

import static org.junit.Assert.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Optional;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.coding.exercise.bankapp.domain.TransferDetails;
import com.coding.exercise.bankapp.model.Account;
import com.coding.exercise.bankapp.model.Customer;
import com.coding.exercise.bankapp.repository.AccountRepository;
import com.coding.exercise.bankapp.repository.CustomerRepository;
import com.coding.exercise.bankapp.service.BankingServiceImpl;

@RunWith(SpringRunner.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class AccountControllerValidationTests {

	private static final long CUSTOMER = 7000L;
	private static final long FROM = 9000L;
	private static final long TO = 9001L;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccountRepository accountRepository;

	@Autowired
	private CustomerRepository customerRepository;

	@Autowired
	private BankingServiceImpl bankingService;

	@Before
	public void setUp() {
		customerRepository.save(Customer.builder().customerNumber(CUSTOMER).firstName("Test").status("Active").build());
		accountRepository.save(Account.builder().accountNumber(FROM).accountBalance(100.0).accountStatus("Active").build());
		accountRepository.save(Account.builder().accountNumber(TO).accountBalance(50.0).accountStatus("Active").build());
	}

	private void assertTransferRejected(String amountJson) throws Exception {
		mockMvc.perform(put("/accounts/transfer/" + CUSTOMER)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromAccountNumber\":" + FROM + ",\"toAccountNumber\":" + TO
						+ ",\"transferAmount\":" + amountJson + "}"))
				.andExpect(status().isBadRequest());
		assertBalances(100.0, 50.0);
	}

	private void assertBalances(double from, double to) {
		assertEquals(Double.valueOf(from), accountRepository.findByAccountNumber(FROM).get().getAccountBalance());
		assertEquals(Double.valueOf(to), accountRepository.findByAccountNumber(TO).get().getAccountBalance());
	}

	@Test
	public void transferWithNegativeAmountIsRejected() throws Exception {
		assertTransferRejected("-100");
	}

	@Test
	public void transferWithNaNAmountIsRejected() throws Exception {
		assertTransferRejected("\"NaN\"");
	}

	@Test
	public void transferWithInfiniteAmountIsRejected() throws Exception {
		assertTransferRejected("\"Infinity\"");
	}

	@Test
	public void transferWithZeroAmountIsRejected() throws Exception {
		assertTransferRejected("0");
	}

	@Test
	public void transferWithMissingAmountIsRejected() throws Exception {
		assertTransferRejected("null");
	}

	@Test
	public void transferToSameAccountIsRejected() throws Exception {
		mockMvc.perform(put("/accounts/transfer/" + CUSTOMER)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromAccountNumber\":" + FROM + ",\"toAccountNumber\":" + FROM + ",\"transferAmount\":10}"))
				.andExpect(status().isBadRequest());
		assertBalances(100.0, 50.0);
	}

	@Test
	public void serviceRejectsInvalidAmountsWithoutControllerValidation() {
		for (double amount : new double[] { -100, 0, Double.NaN, Double.POSITIVE_INFINITY }) {
			ResponseEntity<Object> response = bankingService.transferDetails(new TransferDetails(FROM, TO, amount), CUSTOMER);
			assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		}
		assertBalances(100.0, 50.0);
	}

	@Test
	public void validTransferMovesFunds() throws Exception {
		mockMvc.perform(put("/accounts/transfer/" + CUSTOMER)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"fromAccountNumber\":" + FROM + ",\"toAccountNumber\":" + TO + ",\"transferAmount\":40}"))
				.andExpect(status().isOk());
		assertBalances(60.0, 90.0);
	}

	@Test
	public void newAccountIgnoresClientSuppliedBalanceAndStatus() throws Exception {
		mockMvc.perform(post("/accounts/add/" + CUSTOMER)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"accountNumber\":9100,\"accountType\":\"Checking\",\"accountBalance\":1000000,"
						+ "\"accountStatus\":\"Approved\",\"bankInformation\":{\"branchName\":\"Main\",\"branchCode\":1,"
						+ "\"routingNumber\":1,\"branchAddress\":{\"address1\":\"1 Main St\",\"city\":\"Chicago\"}}}"))
				.andExpect(status().isCreated());

		Optional<Account> created = accountRepository.findByAccountNumber(9100L);
		assertEquals(true, created.isPresent());
		assertEquals(Double.valueOf(0.0), created.get().getAccountBalance());
		assertEquals("Active", created.get().getAccountStatus());
		assertEquals("Checking", created.get().getAccountType());
	}
}
