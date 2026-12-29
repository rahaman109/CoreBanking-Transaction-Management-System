package com.alpha.authenticationservice.exception;

public class IncorrectPasswordException extends RuntimeException {

	public IncorrectPasswordException(String message)
	{
		super(message);
	}
}
