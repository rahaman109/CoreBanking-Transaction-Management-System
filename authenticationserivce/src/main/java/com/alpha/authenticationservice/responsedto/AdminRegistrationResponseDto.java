package com.alpha.authenticationservice.responsedto;

import java.time.LocalDateTime;

import com.alpha.authenticationservice.entity.UserRole;
import com.alpha.authenticationservice.entity.UserStatus;

public class AdminRegistrationResponseDto {

	private int adminId;
	private String username;
	private String email;
	private UserRole userRole;
	private UserStatus userStatus;
	private LocalDateTime createdTime;

	public AdminRegistrationResponseDto(int adminId, String username, String email, UserRole userRole,
			UserStatus userStatus, LocalDateTime createdTime) {
		super();
		this.adminId = adminId;
		this.username = username;
		this.email = email;
		this.userRole = userRole;
		this.userStatus = userStatus;
		this.createdTime = createdTime;
	}

	public AdminRegistrationResponseDto() {
		super();
	}

	public int getAdminId() {
		return adminId;
	}

	public void setAdminId(int adminId) {
		this.adminId = adminId;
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

	public UserRole getUserRole() {
		return userRole;
	}

	public void setUserRole(UserRole userRole) {
		this.userRole = userRole;
	}

	public UserStatus getUserStatus() {
		return userStatus;
	}

	public void setUserStatus(UserStatus userStatus) {
		this.userStatus = userStatus;
	}

	public LocalDateTime getCreatedTime() {
		return createdTime;
	}

	public void setCreatedTime(LocalDateTime createdTime) {
		this.createdTime = createdTime;
	}

}
