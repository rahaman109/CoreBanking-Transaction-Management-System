package com.alpha.authenticationservice.requestdto;

import jakarta.persistence.Column;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegistrationRequestDto {

	@NotBlank
	@Size(min = 3, max = 30)
	private String username;
	@Email
	@Column(unique = true)
	@NotBlank
	private String email;
	@NotBlank
	@Size(min = 8)
	private String password;

	public RegistrationRequestDto(@NotBlank @Size(min = 3, max = 30) String username, @Email @NotBlank String email,
			@NotBlank @Size(min = 8) String password) {
		super();
		this.username = username;
		this.email = email;
		this.password = password;
	}
	
	
	public RegistrationRequestDto() {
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

	@Override
	public String toString() {
		return "RegistrationRequestDto [username=" + username + ", email=" + email + ", password=" + password + "]";
	}

}
