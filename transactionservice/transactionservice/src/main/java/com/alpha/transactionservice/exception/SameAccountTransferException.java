package com.alpha.transactionservice.exception;

public class SameAccountTransferException extends RuntimeException {

	public SameAccountTransferException(String message)
	{
		super(message);
	}
}
