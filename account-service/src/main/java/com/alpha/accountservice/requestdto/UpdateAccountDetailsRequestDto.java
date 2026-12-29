package com.alpha.accountservice.requestdto;

public class UpdateAccountDetailsRequestDto {

	private String accountNickname;

	public UpdateAccountDetailsRequestDto(String accountNickname) {
		super();
		this.accountNickname = accountNickname;
	}

	public UpdateAccountDetailsRequestDto() {
		super();
	}

	public String getAccountNickname() {
		return accountNickname;
	}

	public void setAccountNickname(String accountNickname) {
		this.accountNickname = accountNickname;
	}

	@Override
	public String toString() {
		return "UpdateAccountDetailsRequestDto [accountNickname=" + accountNickname + "]";
	}

}
