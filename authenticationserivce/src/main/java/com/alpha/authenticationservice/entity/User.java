package com.alpha.authenticationservice.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Entity
@Table(name = "users")
public class User {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int userId;
	@NotBlank
	@Size(min = 3, max = 30)
	private String username;
	@NotBlank
	@Email
	@Column(unique = true)
	private String email;
	@NotBlank
	@Column(nullable = false)
	private String password;
	@Enumerated(EnumType.STRING)
	@NotNull
	private UserRole userRole;
	@NotNull
	@Enumerated(EnumType.STRING)
	private UserStatus userStatus;
	@NotNull
	@Column(nullable = false)
	private LocalDateTime createdTime;

	public User(@NotBlank @Size(min = 3, max = 30) String username, @NotBlank @Email String email,
			@NotBlank String password, @NotNull UserRole userRole, @NotNull UserStatus userStatus,
			@NotNull LocalDateTime createdTime) {
		super();
		this.username = username;
		this.email = email;
		this.password = password;
		this.userRole = userRole;
		this.userStatus = userStatus;
		this.createdTime = createdTime;
	}

	public User() {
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
