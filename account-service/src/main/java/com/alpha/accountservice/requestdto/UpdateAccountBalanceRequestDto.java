package com.alpha.accountservice.requestdto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class UpdateAccountBalanceRequestDto {

	@Positive(message = "Account ID must be greater than zero")
	private int accountId;

	@NotNull(message = "Account balance is required")
	@DecimalMin(value = "0.00", message = "Account balance cannot be negative")
	@Digits(integer = 17, fraction = 2, message = "Account balance can have a maximum of 2 decimal places")
	private BigDecimal accountBalance;

	public UpdateAccountBalanceRequestDto(BigDecimal accountBalance, int accountId) {
		super();
		this.accountBalance = accountBalance;
		this.accountId = accountId;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public UpdateAccountBalanceRequestDto() {
		super();
	}

	public BigDecimal getAccountBalance() {
		return accountBalance;
	}

	public void setAccountBalance(BigDecimal accountBalance) {
		this.accountBalance = accountBalance;
	}

	@Override
	public String toString() {
		return "UpdateAccountBalanceRequestDto [accountBalance=" + accountBalance + "]";
	}

}
