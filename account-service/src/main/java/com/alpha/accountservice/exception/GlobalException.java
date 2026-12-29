package com.alpha.accountservice.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.accountservice.responsedto.ResponseStructure;

@RestControllerAdvice
public class GlobalException {

	@ExceptionHandler(AccountNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccountNotFoundException(AccountNotFoundException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.NOT_FOUND.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AccountBalanceException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccountBalanceException(AccountBalanceException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.CONFLICT.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);

	}

	@ExceptionHandler(AccountStatusException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccountStatusException(AccountStatusException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.CONFLICT.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ResponseStructure<String>> handleValidationException(MethodArgumentNotValidException ex) {

		String errorMessage = ex.getBindingResult().getFieldErrors().stream()
				.map(error -> error.getField() + ": " + error.getDefaultMessage()).collect(Collectors.joining(", "));

		ResponseStructure<String> responseStructure = new ResponseStructure<>(HttpStatus.BAD_REQUEST.value(),
				errorMessage, null);

		return new ResponseEntity<>(responseStructure, HttpStatus.BAD_REQUEST);
	}

	
	@ExceptionHandler(AccessDeniedException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccessDeniedException(AccessDeniedException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.FORBIDDEN.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.FORBIDDEN);
	}
}
