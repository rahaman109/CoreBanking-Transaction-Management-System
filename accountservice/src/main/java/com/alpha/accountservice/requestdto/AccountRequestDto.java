package com.alpha.accountservice.requestdto;

import com.alpha.accountservice.entity.AccountType;
import jakarta.validation.constraints.NotNull;

public class AccountRequestDto {

	@NotNull
	private AccountType accountType;
	private String accountNickname;

	public AccountRequestDto() {
		super();
	}

	public AccountRequestDto(AccountType accountType, String accountNickname) {
		super();
		this.accountType = accountType;
		this.accountNickname = accountNickname;
	}

	public String getAccountNickname() {
		return accountNickname;
	}

	public void setAccountNickname(String accountNickname) {
		this.accountNickname = accountNickname;
	}

	public AccountType getAccountType() {
		return accountType;
	}

	public void setAccountType(AccountType accountType) {
		this.accountType = accountType;
	}

	@Override
	public String toString() {
		return "AccountRequestDto [accountType=" + accountType + "]";
	}
}