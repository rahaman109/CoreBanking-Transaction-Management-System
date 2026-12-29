package com.alpha.authenticationservice.responsedto;

import com.alpha.authenticationservice.entity.UserRole;
import com.alpha.authenticationservice.entity.UserStatus;

public class LoginResponseDto {

	private int userId;
	private String username;
	private UserStatus userStatus;
	private UserRole userRole;
	private String token;

	public LoginResponseDto(int userId, String username, UserStatus userStatus, UserRole userRole, String token) {
		super();
		this.userId = userId;
		this.username = username;
		this.userStatus = userStatus;
		this.userRole = userRole;
		this.token = token;
	}

	public LoginResponseDto() {
		super();
	}

	public int getUserId() {
		return userId;
	}

	public void setUserId(int userId) {
		this.userId = userId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public UserStatus getUserStatus() {
		return userStatus;
	}

	public void setUserStatus(UserStatus userStatus) {
		this.userStatus = userStatus;
	}

	public UserRole getUserRole() {
		return userRole;
	}

	public void setUserRole(UserRole userRole) {
		this.userRole = userRole;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

}
