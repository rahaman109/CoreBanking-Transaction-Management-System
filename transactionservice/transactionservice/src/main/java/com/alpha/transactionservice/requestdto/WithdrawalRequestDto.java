package com.alpha.transactionservice.requestdto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class WithdrawalRequestDto {

	@Positive
	private int accountId;
    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
	private BigDecimal withdrawalAmount;
	private String description;

	public WithdrawalRequestDto(int accountId, BigDecimal withdrawalAmount, String description) {
		super();
		this.accountId = accountId;
		this.withdrawalAmount = withdrawalAmount;
		this.description = description;
	}

	public WithdrawalRequestDto() {
		super();
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public BigDecimal getWithdrawalAmount() {
		return withdrawalAmount;
	}

	public void setWithdrawalAmount(BigDecimal withdrawalAmount) {
		this.withdrawalAmount = withdrawalAmount;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

}
