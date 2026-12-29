package com.alpha.authenticationservice.service;

import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.alpha.authenticationservice.entity.User;
import com.alpha.authenticationservice.entity.UserRole;
import com.alpha.authenticationservice.entity.UserStatus;
import com.alpha.authenticationservice.exception.AdminAlreadyExistException;
import com.alpha.authenticationservice.exception.EmailAlreadyExistsException;
import com.alpha.authenticationservice.exception.IncorrectPasswordException;
import com.alpha.authenticationservice.exception.UserActiveStatusException;
import com.alpha.authenticationservice.exception.UserNotFoundException;
import com.alpha.authenticationservice.repository.AuthenticationserviceRepository;
import com.alpha.authenticationservice.requestdto.AdminRegistrationRequestDto;
import com.alpha.authenticationservice.requestdto.LoginRequestDto;
import com.alpha.authenticationservice.requestdto.RegistrationRequestDto;
import com.alpha.authenticationservice.responsedto.AdminRegistrationResponseDto;
import com.alpha.authenticationservice.responsedto.LoginResponseDto;
import com.alpha.authenticationservice.responsedto.RegistrationResponseDto;
import com.alpha.authenticationservice.responsedto.ResponseStructure;
import com.alpha.authenticationservice.util.JwtUtil;

import jakarta.validation.Valid;

@Service
public class Authenticationservice {

	// Constructor DI
	private final AuthenticationserviceRepository authenticationserviceRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtUtil jwtUtil;

	public Authenticationservice(AuthenticationserviceRepository authenticationserviceRepository,
			PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
		this.authenticationserviceRepository = authenticationserviceRepository;
		this.passwordEncoder = passwordEncoder;
		this.jwtUtil = jwtUtil;
	}

	// User Registration
	public ResponseStructure<RegistrationResponseDto> userRegistration(RegistrationRequestDto registrationRequestDto) {

		boolean userEmail = authenticationserviceRepository.existsByEmail(registrationRequestDto.getEmail());

		if (userEmail) {
			throw new EmailAlreadyExistsException("Email already registered");
		}

		String encodePassword = passwordEncoder.encode(registrationRequestDto.getPassword());

		User user = new User();

		user.setUsername(registrationRequestDto.getUsername());
		user.setEmail(registrationRequestDto.getEmail());
		user.setPassword(encodePassword);
		user.setUserRole(UserRole.CUSTOMER);
		user.setUserStatus(UserStatus.ACTIVE);
		user.setCreatedTime(LocalDateTime.now());

		User saveUser = authenticationserviceRepository.save(user);

		RegistrationResponseDto responseDto = new RegistrationResponseDto();

		responseDto.setId(saveUser.getUserId());
		responseDto.setUsername(saveUser.getUsername());
		responseDto.setEmail(saveUser.getEmail());
		responseDto.setUserRole(saveUser.getUserRole());
		responseDto.setUserStatus(saveUser.getUserStatus());
		responseDto.setCreatedTime(saveUser.getCreatedTime());

		return new ResponseStructure<>(HttpStatus.CREATED.value(), "User Registered Successfully", responseDto);

	}

	// user login API
	public ResponseStructure<LoginResponseDto> userLogin(@Valid LoginRequestDto loginRequestDto) {

		User user = authenticationserviceRepository.findByEmail(loginRequestDto.getEmail())
				.orElseThrow(() -> new UserNotFoundException("User Not Found"));

		if (!user.getUserStatus().equals(UserStatus.ACTIVE)) {
			throw new UserActiveStatusException("User must be in ACTIVE");
		}

		// user password and actual password comparing for validation
		boolean passwordMatch = passwordEncoder.matches(loginRequestDto.getPassword(), user.getPassword());

		if (!passwordMatch) {
			throw new IncorrectPasswordException("Incorrect Password");
		}

		LoginResponseDto responseDto = new LoginResponseDto();

		// JWT token I get from jwtUtil.class
		String token = jwtUtil.generateToken(user.getUserId(), user.getEmail(), user.getUserRole().name());

		responseDto.setUserId(user.getUserId());
		responseDto.setUsername(user.getUsername());
		responseDto.setUserRole(user.getUserRole());
		responseDto.setUserStatus(user.getUserStatus());
		responseDto.setToken(token);
		
		return new ResponseStructure<>(
				HttpStatus.OK.value(),
				"Login Successfull",
				responseDto);
	}

	// ADMIN registration API
	public ResponseStructure<AdminRegistrationResponseDto> adminRegistration(@Valid AdminRegistrationRequestDto adminRegistrationRequestDto) {
		
		boolean adminEmail = authenticationserviceRepository.existsByEmail(adminRegistrationRequestDto.getEmail());
		
		if(adminEmail)
		{
			throw new AdminAlreadyExistException("Admin Already exists");
		}
		
		String passwordEncode = passwordEncoder.encode(adminRegistrationRequestDto.getPassword());
		
		User admin = new User();
		
		admin.setUsername(adminRegistrationRequestDto.getUsername());
		admin.setEmail(adminRegistrationRequestDto.getEmail());
		admin.setPassword(passwordEncode);
		admin.setCreatedTime(LocalDateTime.now());
		admin.setUserRole(UserRole.ADMIN);
		admin.setUserStatus(UserStatus.ACTIVE);
		
		User saveAdmin = authenticationserviceRepository.save(admin);
		
		AdminRegistrationResponseDto responseDto = new AdminRegistrationResponseDto();
		
		responseDto.setAdminId(saveAdmin.getUserId());
		responseDto.setUsername(saveAdmin.getUsername());
		responseDto.setEmail(saveAdmin.getEmail());
		responseDto.setUserRole(saveAdmin.getUserRole());
		responseDto.setUserStatus(saveAdmin.getUserStatus());
		responseDto.setCreatedTime(saveAdmin.getCreatedTime());
		
		return new ResponseStructure<>(
				HttpStatus.CREATED.value(),
				"Admin Registered Successfully",
				responseDto);
	}
}
