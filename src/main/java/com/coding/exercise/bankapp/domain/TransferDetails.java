package com.coding.exercise.bankapp.domain;

import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class TransferDetails {

	@NotNull
	private Long fromAccountNumber;
	
	@NotNull
	private Long toAccountNumber;
	
	@NotNull
	@Positive
	private Double transferAmount;
}
