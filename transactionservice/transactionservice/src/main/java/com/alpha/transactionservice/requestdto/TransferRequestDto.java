package com.alpha.transactionservice.requestdto;

import java.math.BigDecimal;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class TransferRequestDto {

	@Positive
	private int senderAccountId;

	@Positive
	private int receiverAccountId;

	private String description;

	@NotNull
	@Positive
	@Digits(integer = 17, fraction = 2)
	private BigDecimal transferAmount;

	public TransferRequestDto(@Positive int senderAccountId, @Positive int receiverAccountId,
			@NotNull @Positive @Digits(integer = 17, fraction = 2) BigDecimal transferAmount, String description) {
		this.senderAccountId = senderAccountId;
		this.receiverAccountId = receiverAccountId;
		this.transferAmount = transferAmount;
		this.description = description;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public TransferRequestDto() {
		super();
	}

	public int getSenderAccountId() {
		return senderAccountId;
	}

	public void setSenderAccountId(int senderAccountId) {
		this.senderAccountId = senderAccountId;
	}

	public int getReceiverAccountId() {
		return receiverAccountId;
	}

	public void setReceiverAccountId(int receiverAccountId) {
		this.receiverAccountId = receiverAccountId;
	}

	public BigDecimal getTransferAmount() {
		return transferAmount;
	}

	public void setTransferAmount(BigDecimal transferAmount) {
		this.transferAmount = transferAmount;
	}

	@Override
	public String toString() {
		return "TransferRequestDto [senderAccountId=" + senderAccountId + ", receiverAccountId=" + receiverAccountId
				+ ", transferAmount=" + transferAmount + "]";
	}

}
