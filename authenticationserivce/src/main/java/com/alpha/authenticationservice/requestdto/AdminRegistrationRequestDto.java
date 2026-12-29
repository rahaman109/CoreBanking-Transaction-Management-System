package com.alpha.authenticationservice.requestdto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AdminRegistrationRequestDto {

	@NotBlank
	private String username;
	@Email
	@NotBlank
	private String email;
	@NotBlank
	private String password;

	public AdminRegistrationRequestDto(@NotBlank String username, @Email @NotBlank String email,
			@NotBlank String password) {
		super();
		this.username = username;
		this.email = email;
		this.password = password;
	}

	public AdminRegistrationRequestDto() {
		super();
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
