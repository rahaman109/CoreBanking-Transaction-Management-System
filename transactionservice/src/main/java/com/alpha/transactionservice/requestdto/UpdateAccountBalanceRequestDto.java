package com.alpha.transactionservice.requestdto;

import java.math.BigDecimal;

public class UpdateAccountBalanceRequestDto {

	private int accountId;

	private BigDecimal accountBalance;

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public BigDecimal getAccountBalance() {
		return accountBalance;
	}

	public void setAccountBalance(BigDecimal accountBalance) {
		this.accountBalance = accountBalance;
	}
}
