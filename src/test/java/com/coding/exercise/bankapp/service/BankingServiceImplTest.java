package com.coding.exercise.bankapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.util.ReflectionTestUtils;

import com.coding.exercise.bankapp.model.Customer;
import com.coding.exercise.bankapp.model.CustomerAccountXRef;
import com.coding.exercise.bankapp.repository.CustomerAccountXRefRepository;
import com.coding.exercise.bankapp.repository.CustomerRepository;

class BankingServiceImplTest {

	private CustomerRepository customerRepository;
	private CustomerAccountXRefRepository custAccXRefRepository;
	private BankingServiceImpl bankingService;

	@BeforeEach
	void setUp() {
		customerRepository = mock(CustomerRepository.class);
		custAccXRefRepository = mock(CustomerAccountXRefRepository.class);
		bankingService = new BankingServiceImpl(customerRepository);
		ReflectionTestUtils.setField(bankingService, "custAccXRefRepository", custAccXRefRepository);
	}

	@Test
	void deleteCustomerRemovesOnlyThatCustomersAccountLinks() {
		Customer customer = new Customer();
		List<CustomerAccountXRef> links = List.of(new CustomerAccountXRef());
		when(customerRepository.findByCustomerNumber(1000L)).thenReturn(Optional.of(customer));
		when(custAccXRefRepository.findByCustomerNumber(1000L)).thenReturn(links);

		ResponseEntity<Object> response = bankingService.deleteCustomer(1000L);

		assertEquals(HttpStatus.OK, response.getStatusCode());
		verify(custAccXRefRepository).deleteAll(links);
		verify(customerRepository).delete(customer);
	}

	@Test
	void deleteMissingCustomerRemovesNothing() {
		when(customerRepository.findByCustomerNumber(1000L)).thenReturn(Optional.empty());

		ResponseEntity<Object> response = bankingService.deleteCustomer(1000L);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
		verify(custAccXRefRepository, never()).deleteAll(any());
		verify(customerRepository, never()).delete(any());
	}
}
