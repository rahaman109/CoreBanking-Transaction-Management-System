package com.alpha.transactionservice.responsedto;

import java.math.BigDecimal;

public class AccountResponseDto {

	private int accountId;
	private int customerId;
	private String accountNumber;
	private String accountStatus;
	private BigDecimal accountBalance;

	public AccountResponseDto() {
	}

	public AccountResponseDto(int accountId, int customerId, String accountNumber, String accountStatus,
			BigDecimal accountBalance) {

		this.accountId = accountId;
		this.customerId = customerId;
		this.accountNumber = accountNumber;
		this.accountStatus = accountStatus;
		this.accountBalance = accountBalance;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public String getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(String accountStatus) {
		this.accountStatus = accountStatus;
	}

	public BigDecimal getAccountBalance() {
		return accountBalance;
	}

	public void setAccountBalance(BigDecimal accountBalance) {
		this.accountBalance = accountBalance;
	}
}