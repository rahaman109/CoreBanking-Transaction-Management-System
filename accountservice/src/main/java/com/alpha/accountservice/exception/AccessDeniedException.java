package com.alpha.accountservice.exception;

public class AccessDeniedException extends RuntimeException {

	public AccessDeniedException(String message)
	{
		super(message);
	}
}
