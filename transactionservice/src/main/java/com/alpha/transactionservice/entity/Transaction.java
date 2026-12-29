package com.alpha.transactionservice.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "transactions")
public class Transaction {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private int transactionId;

	@Column(unique = true, nullable = false)
	private String transactionReference;

	@Column(nullable = false)
	private int accountId;

	private Integer receiverAccountId;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionType transactionType;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private TransactionStatus transactionStatus;

	@Column(nullable = false, precision = 19, scale = 2)
	private BigDecimal amount;

	@Column(precision = 19, scale = 2)
	private BigDecimal balanceBefore;

	@Column(precision = 19, scale = 2)
	private BigDecimal balanceAfter;

	@Column(nullable = false)
	private LocalDateTime transactionDate;

	private String description;

	public Transaction() {
	}

	public Transaction(String transactionReference, int accountId, TransactionType transactionType,
			TransactionStatus transactionStatus, BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter,
			LocalDateTime transactionDate, String description, Integer receiverAccountId) {

		this.transactionReference = transactionReference;
		this.accountId = accountId;
		this.transactionType = transactionType;
		this.transactionStatus = transactionStatus;
		this.amount = amount;
		this.receiverAccountId = receiverAccountId;
		this.balanceBefore = balanceBefore;
		this.balanceAfter = balanceAfter;
		this.transactionDate = transactionDate;
		this.description = description;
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

	public int getAccountId() {
		return accountId;
	}

	public void setAccountId(int accountId) {
		this.accountId = accountId;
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

	public Integer getReceiverAccountId() {
		return receiverAccountId;
	}

	public void setReceiverAccountId(Integer receiverAccountId) {
		this.receiverAccountId = receiverAccountId;
	}
}