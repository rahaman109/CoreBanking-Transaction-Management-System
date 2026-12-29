package com.alpha.transactionservice.exception;

import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.alpha.transactionservice.responsedto.ResponseStructure;

@RestControllerAdvice
public class GlobalException {

	@ExceptionHandler(AccountStatusException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccountNotFoundException(AccountStatusException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.CONFLICT.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(InvalidAccountException.class)
	public ResponseEntity<ResponseStructure<String>> handleInvalidAccountException(InvalidAccountException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.CONFLICT.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<ResponseStructure<String>> handleInsufficientBalanceException(
			InsufficientBalanceException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.CONFLICT.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}

	@ExceptionHandler(TransactionNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleTransactionNotFoundException(
			TransactionNotFoundException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.NOT_FOUND.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AccountNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleAccountNotFoundException(AccountNotFoundException ex) {
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(HttpStatus.NOT_FOUND.value(),
				ex.getMessage(), null);

		return new ResponseEntity<>(responseStructure, HttpStatus.NOT_FOUND);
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
	
	
	@ExceptionHandler(SameAccountTransferException.class)
	public ResponseEntity<ResponseStructure<String>> handleSameAccountTransferException(SameAccountTransferException ex)
	{
		ResponseStructure<String> responseStructure = new ResponseStructure<String>(
				HttpStatus.CONFLICT.value(),
				ex.getMessage(),
				null);
		
		return new ResponseEntity<>(responseStructure, HttpStatus.CONFLICT);
	}
}
