package com.alpha.authenticationservice.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.authenticationservice.responsedto.ResponseStructure;

@RestControllerAdvice
public class GlobalException {

	@ExceptionHandler(EmailAlreadyExistsException.class)
	public ResponseEntity<ResponseStructure<String>> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(UserNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleUserNotFoundException(UserNotFoundException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.NOT_FOUND.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
	}
	
	@ExceptionHandler(UserActiveStatusException.class)
	public ResponseEntity<ResponseStructure<String>> handleUserActiveStatusException(UserActiveStatusException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(IncorrectPasswordException.class)
	public ResponseEntity<ResponseStructure<String>> handleIncorrectPasswordException(IncorrectPasswordException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}
	
	@ExceptionHandler(AdminAlreadyExistException.class)
	public ResponseEntity<ResponseStructure<String>> handleAdminAlreadyExistException(AdminAlreadyExistException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}
}
