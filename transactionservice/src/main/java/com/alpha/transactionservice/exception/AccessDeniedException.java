package com.alpha.transactionservice.exception;

public class AccessDeniedException extends RuntimeException {

	public AccessDeniedException(String message)
	{
		super(message);
	}
}
