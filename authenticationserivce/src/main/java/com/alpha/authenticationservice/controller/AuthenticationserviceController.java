package com.alpha.authenticationservice.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.authenticationservice.requestdto.AdminRegistrationRequestDto;
import com.alpha.authenticationservice.requestdto.LoginRequestDto;
import com.alpha.authenticationservice.requestdto.RegistrationRequestDto;
import com.alpha.authenticationservice.responsedto.AdminRegistrationResponseDto;
import com.alpha.authenticationservice.responsedto.LoginResponseDto;
import com.alpha.authenticationservice.responsedto.RegistrationResponseDto;
import com.alpha.authenticationservice.responsedto.ResponseStructure;
import com.alpha.authenticationservice.service.Authenticationservice;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/authentication")
public class AuthenticationserviceController {

	// Constructor DI
	private final Authenticationservice authenticationservice;
	
	public AuthenticationserviceController(Authenticationservice authenticationservice)
	{
		this.authenticationservice = authenticationservice;
	}
	
	
	// User Registration
	@PostMapping("/userregistration")
	public ResponseStructure<RegistrationResponseDto> userRegistration(@Valid @RequestBody RegistrationRequestDto registrationRequestDto)
	{
		return authenticationservice.userRegistration(registrationRequestDto);
	}
	
	// user login API
	@PostMapping("/userlogin")
	public ResponseStructure<LoginResponseDto> userLogin(@Valid @RequestBody LoginRequestDto loginRequestDto)
	{
		return authenticationservice.userLogin(loginRequestDto);
	}
	
	// ADMIN registration API
	@PostMapping("/adminregistration")
	public ResponseStructure<AdminRegistrationResponseDto> adminRegistration(@Valid @RequestBody AdminRegistrationRequestDto adminRegistrationRequestDto)
	{
		return authenticationservice.adminRegistration(adminRegistrationRequestDto);
	}
}
