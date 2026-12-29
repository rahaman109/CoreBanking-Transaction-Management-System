package com.alpha.accountservice.responsedto;

import java.math.BigDecimal;

import com.alpha.accountservice.entity.AccountStatus;
import com.alpha.accountservice.entity.AccountType;

public class BlockedAccountResponseDto {

	private int customerId;
	private int accountId;
	private String accountNumber;
	private AccountType accountType;
	private AccountStatus accountStatus;
	private BigDecimal accountBalance;

	public BlockedAccountResponseDto(int customerId, int accountId, String accountNumber, AccountType accountType,
			AccountStatus accountStatus, BigDecimal accountBalance) {
		super();
		this.customerId = customerId;
		this.accountId = accountId;
		this.accountNumber = accountNumber;
		this.accountType = accountType;
		this.accountStatus = accountStatus;
		this.accountBalance = accountBalance;
	}

	public BlockedAccountResponseDto() {
		super();
	}

	public int getCustomerId() {
		return customerId;
	}

	public void setCustomerId(int customerId) {
		this.customerId = customerId;
	}

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
	}

	public String getAccountNumber() {
		return accountNumber;
	}

	public void setAccountNumber(String accountNumber) {
		this.accountNumber = accountNumber;
	}

	public AccountType getAccountType() {
		return accountType;
	}

	public void setAccountType(AccountType accountType) {
		this.accountType = accountType;
	}

	public AccountStatus getAccountStatus() {
		return accountStatus;
	}

	public void setAccountStatus(AccountStatus accountStatus) {
		this.accountStatus = accountStatus;
	}

	public BigDecimal getAccountBalanace() {
		return accountBalance;
	}

	public void setAccountBalanace(BigDecimal accountBalanace) {
		this.accountBalance = accountBalanace;
	}

	@Override
	public String toString() {
		return "BlockedAccountResponseDto [customerId=" + customerId + ", accountId=" + accountId + ", accountNumber="
				+ accountNumber + ", accountType=" + accountType + ", accountStatus=" + accountStatus
				+ ", accountBalance=" + accountBalance + "]";
	}

}
