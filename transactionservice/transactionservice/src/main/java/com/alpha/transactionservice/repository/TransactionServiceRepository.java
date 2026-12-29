package com.alpha.transactionservice.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.alpha.transactionservice.entity.Transaction;
import com.alpha.transactionservice.entity.TransactionStatus;
import com.alpha.transactionservice.entity.TransactionType;

@Repository
public interface TransactionServiceRepository extends JpaRepository<Transaction, Integer> {

	// Get transactions by account ID
	List<Transaction> findByAccountId(int accountId);

	// Get transactions by transaction type
	List<Transaction> findByTransactionType(TransactionType transactionType);

	// Get transactions by transaction status
	List<Transaction> findByTransactionStatus(TransactionStatus transactionStatus);

	// Get transactions between dates
	List<Transaction> findByTransactionDateBetween(LocalDateTime fromDateTime, LocalDateTime toDateTime);

	// Get transaction by reference number
	Transaction findByTransactionReference(String transactionReference);

	// Get transactions by status and account ID
	List<Transaction> findByTransactionStatusAndAccountIdOrTransactionStatusAndReceiverAccountId(
			TransactionStatus senderStatus, int accountId, TransactionStatus receiverStatus, int receiverAccountId);

	// Get transactions by type and account ID
	List<Transaction> findByTransactionTypeAndAccountIdOrTransactionTypeAndReceiverAccountId(TransactionType type1,
			int senderAccountId, TransactionType type2, int receiverAccountId);

	// Get transactions by account ID and date range
	List<Transaction> findByAccountIdAndTransactionDateBetweenOrReceiverAccountIdAndTransactionDateBetween(
			int senderAccountId, LocalDateTime startDate1, LocalDateTime endDate1, int receiverAccountId,
			LocalDateTime startDate2, LocalDateTime endDate2);

	// Get customer transactions by account IDs and date range
	@Query("""
            SELECT t FROM Transaction t
            WHERE (t.accountId IN :accountIds OR t.receiverAccountId IN :accountIds)
            AND t.transactionDate BETWEEN :fromDateTime AND :toDateTime
            """)
    List<Transaction> findCustomerTransactions(
            @Param("accountIds") List<Integer> accountIds,
            @Param("fromDateTime") LocalDateTime fromDateTime,
            @Param("toDateTime") LocalDateTime toDateTime);

}