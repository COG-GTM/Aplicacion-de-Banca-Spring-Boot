package com.coding.exercise.bankapp.domain;

import javax.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Fields a caller may set when opening an account. Balance, status and
 * creation time are assigned by the server.
 */
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class NewAccountRequest {

	@NotNull
	private Long accountNumber;

	private String accountType;

	@NotNull
	private BankInformation bankInformation;
}
