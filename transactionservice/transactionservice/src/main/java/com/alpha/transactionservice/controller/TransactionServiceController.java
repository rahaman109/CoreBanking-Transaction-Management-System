package com.alpha.transactionservice.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.transactionservice.entity.TransactionStatus;
import com.alpha.transactionservice.entity.TransactionType;
import com.alpha.transactionservice.requestdto.DepositRequestDto;
import com.alpha.transactionservice.requestdto.TransferRequestDto;
import com.alpha.transactionservice.requestdto.WithdrawalRequestDto;
import com.alpha.transactionservice.responsedto.ResponseStructure;
import com.alpha.transactionservice.responsedto.TransactionDetailsResponseDto;
import com.alpha.transactionservice.service.TransactionService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/transaction")
public class TransactionServiceController {

	// Constructor DI
	private final TransactionService transactionService;

	public TransactionServiceController(TransactionService transactionService) {
		this.transactionService = transactionService;
	}

	// deposit money
	@PostMapping("/deposit")
	public ResponseStructure<TransactionDetailsResponseDto> depositMoney(
			@Valid @RequestBody DepositRequestDto depositRequestDto, @RequestHeader("User-Role") String userRole,
			@RequestHeader("User-Id") int authUserId) {
		return transactionService.depositMoney(depositRequestDto, authUserId, userRole);
	}

	// withdrawal money
	@PostMapping("/withdrawal")
	public ResponseStructure<TransactionDetailsResponseDto> withdrawMoney(
			@Valid @RequestBody WithdrawalRequestDto withdrawalRequestDto, @RequestHeader("User-Role") String userRole,
			@RequestHeader("User-Id") int authUserId) {
		return transactionService.withdrawalAmount(withdrawalRequestDto, authUserId, userRole);
	}

	// transfer money
	@PostMapping("/transfer")
	public ResponseStructure<TransactionDetailsResponseDto> transferMoney(
			@Valid @RequestBody TransferRequestDto transferRequestDto, @RequestHeader("User-Role") String userRole,
			@RequestHeader("User-Id") int authUserId) {

		return transactionService.transferMoney(transferRequestDto, userRole, authUserId);
	}

	// get transaction by id
	@GetMapping("/gettransactionid")
	public ResponseStructure<TransactionDetailsResponseDto> getTransactionBasedOnId(@RequestParam int transactionId,
			@RequestHeader("User-Role") String userRole, @RequestHeader("User-Id") int authUserId) {
		return transactionService.getTransactionBasedOnId(transactionId, userRole, authUserId);
	}

	// get all transactions by account id
	@GetMapping("/getalltransactionsbyaccountid")
	public ResponseStructure<List<TransactionDetailsResponseDto>> getAllTransactionsByAccountId(
			@RequestParam int accountId, @RequestHeader("User-role") String userRole,
			@RequestHeader("User-Id") int authUserId) {

		return transactionService.getAllTransactionsByAccountId(accountId, userRole, authUserId);
	}

	// get all transactions
	@GetMapping("/getalltransactions")
	public ResponseStructure<List<TransactionDetailsResponseDto>> getalltransactions(
			@RequestHeader("User-Role") String userRole) {
		return transactionService.getAllTransactions(userRole);
	}

	// get transactions by transactionStatus
	@GetMapping("/gettransactionbystatus")
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionsByStatus(
			@RequestParam TransactionStatus transactionStatus, @RequestParam int accountId,
			@RequestHeader("User-Role") String userRole, @RequestHeader("User-Id") int authUserId) {

		return transactionService.getTransactionsByStatus(transactionStatus, accountId, userRole, authUserId);
	}

	// get transactions by transactionType
	@GetMapping("/gettransactionbytype")
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionsByType(
			@RequestParam TransactionType transactionType, @RequestParam int accountId,
			@RequestHeader("User-Role") String userRole, @RequestHeader("User-Id") int authUserId) {
		return transactionService.getTransactionByType(transactionType, accountId, userRole, authUserId);
	}

	// get transactions by transactionDates
	@GetMapping("/getTransactionsByTransactionDate")
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionsByTransactionDate(
			@RequestHeader("User-Role") String userRole, @RequestHeader("User-Id") int authUserId,
			@RequestParam LocalDate fromDate, @RequestParam LocalDate toDate) {

		return transactionService.getTransactionsByTransactionDate(userRole, authUserId, fromDate, toDate);
	}
}
