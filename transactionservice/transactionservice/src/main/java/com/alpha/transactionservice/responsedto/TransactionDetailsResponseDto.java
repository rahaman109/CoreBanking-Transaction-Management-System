package com.alpha.transactionservice.responsedto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.alpha.transactionservice.entity.TransactionStatus;
import com.alpha.transactionservice.entity.TransactionType;

public class TransactionDetailsResponseDto {

	private int transactionId;
	private String transactionReference;
	private int senderAccountId;
	private Integer receiverAccountId;
	private TransactionType transactionType;
	private TransactionStatus transactionStatus;
	private BigDecimal amount;
	private BigDecimal balanceBefore;
	private BigDecimal balanceAfter;
	private LocalDateTime transactionDate;
	private String description;

	public TransactionDetailsResponseDto(int transactionId, String transactionReference, int senderAccountId,
			Integer receiverAccountId, TransactionType transactionType, TransactionStatus transactionStatus,
			BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter, LocalDateTime transactionDate,
			String description) {
		super();
		this.transactionId = transactionId;
		this.transactionReference = transactionReference;
		this.senderAccountId = senderAccountId;
		this.receiverAccountId = receiverAccountId;
		this.transactionType = transactionType;
		this.transactionStatus = transactionStatus;
		this.amount = amount;
		this.balanceBefore = balanceBefore;
		this.balanceAfter = balanceAfter;
		this.transactionDate = transactionDate;
		this.description = description;
	}

	public TransactionDetailsResponseDto() {
		super();
	}

	public int getTransactionId() {
		return transactionId;
	}

	public void setTransactionId(int transactionId) {
		this.transactionId = transactionId;
	}

	public String getTransactionReference() {
		return transactionReference;
	}

	public void setTransactionReference(String transactionReference) {
		this.transactionReference = transactionReference;
	}

	public int getSenderAccountId() {
		return senderAccountId;
	}

	public void setSenderAccountId(int senderAccountId) {
		this.senderAccountId = senderAccountId;
	}

	public Integer getReceiverAccountId() {
		return receiverAccountId;
	}

	public void setReceiverAccountId(Integer receiverAccountId) {
		this.receiverAccountId = receiverAccountId;
	}

	public TransactionType getTransactionType() {
		return transactionType;
	}

	public void setTransactionType(TransactionType transactionType) {
		this.transactionType = transactionType;
	}

	public TransactionStatus getTransactionStatus() {
		return transactionStatus;
	}

	public void setTransactionStatus(TransactionStatus transactionStatus) {
		this.transactionStatus = transactionStatus;
	}

	public BigDecimal getAmount() {
		return amount;
	}

	public void setAmount(BigDecimal amount) {
		this.amount = amount;
	}

	public BigDecimal getBalanceBefore() {
		return balanceBefore;
	}

	public void setBalanceBefore(BigDecimal balanceBefore) {
		this.balanceBefore = balanceBefore;
	}

	public BigDecimal getBalanceAfter() {
		return balanceAfter;
	}

	public void setBalanceAfter(BigDecimal balanceAfter) {
		this.balanceAfter = balanceAfter;
	}

	public LocalDateTime getTransactionDate() {
		return transactionDate;
	}

	public void setTransactionDate(LocalDateTime transactionDate) {
		this.transactionDate = transactionDate;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	@Override
	public String toString() {
		return "TransactionDetailsResponseDto [transactionId=" + transactionId + ", transactionReference="
				+ transactionReference + ", senderAccountId=" + senderAccountId + ", receiverAccountId="
				+ receiverAccountId + ", transactionType=" + transactionType + ", transactionStatus="
				+ transactionStatus + ", amount=" + amount + ", balanceBefore=" + balanceBefore + ", balanceAfter="
				+ balanceAfter + ", transactionDate=" + transactionDate + ", description=" + description + "]";
	}

}