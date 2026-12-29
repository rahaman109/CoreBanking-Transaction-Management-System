package com.alpha.transactionservice.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.alpha.transactionservice.entity.Transaction;
import com.alpha.transactionservice.entity.TransactionStatus;
import com.alpha.transactionservice.entity.TransactionType;
import com.alpha.transactionservice.exception.AccessDeniedException;
import com.alpha.transactionservice.exception.AccountStatusException;
import com.alpha.transactionservice.exception.InsufficientBalanceException;
import com.alpha.transactionservice.exception.SameAccountTransferException;
import com.alpha.transactionservice.exception.TransactionNotFoundException;
import com.alpha.transactionservice.repository.TransactionServiceRepository;
import com.alpha.transactionservice.requestdto.DepositRequestDto;
import com.alpha.transactionservice.requestdto.TransferRequestDto;
import com.alpha.transactionservice.requestdto.UpdateAccountBalanceRequestDto;
import com.alpha.transactionservice.requestdto.WithdrawalRequestDto;
import com.alpha.transactionservice.responsedto.AccountResponseDto;
import com.alpha.transactionservice.responsedto.CustomerResponseDto;
import com.alpha.transactionservice.responsedto.ResponseStructure;
import com.alpha.transactionservice.responsedto.TransactionDetailsResponseDto;

import jakarta.validation.Valid;

@Service
public class TransactionService {

	// Constructor Dependency Injection
	private final TransactionServiceRepository transactionServiceRepository;
	private final RestClient accountRestClient;
	private final RestClient customerRestClient;
	@Value("${internal.service.key}")
	private String internalServiceKey;

	public TransactionService(TransactionServiceRepository transactionServiceRepository, RestClient accountRestClient,
			RestClient customerRestClient) {

		this.transactionServiceRepository = transactionServiceRepository;
		this.accountRestClient = accountRestClient;
		this.customerRestClient = customerRestClient;
	}

	// Get Account Details from Account Service
	private ResponseStructure<AccountResponseDto> getAccountDetails(int accountId, int authUserId, String userRole) {

		try {
			return accountRestClient.get().uri("/account/getaccountbyid?accountId={accountId}", accountId)
					.header("User-Id", String.valueOf(authUserId)).header("User-Role", userRole).retrieve()
					.body(new ParameterizedTypeReference<ResponseStructure<AccountResponseDto>>() {
					});

		} catch (HttpClientErrorException.Forbidden ex) {
			throw new AccessDeniedException("You are not authorized to access this account");
		}
	}

	// Get Authenticate Customer Details from Customer service
	private ResponseStructure<CustomerResponseDto> getCustomerDetails(int authUserId) {
		return customerRestClient.get().uri("/customer/authUserId?authUserId={authUserId}", authUserId).retrieve()
				.body(new ParameterizedTypeReference<ResponseStructure<CustomerResponseDto>>() {
				});
	}

	// Get Receiver Account Details from Account Service
	private ResponseStructure<AccountResponseDto> getReceiverAccountDetails(int accountId) {

		return accountRestClient.get().uri("/account/internal/account-details?accountId={accountId}", accountId)
				.header("X-Internal-Service-Key", internalServiceKey).retrieve()
				.body(new ParameterizedTypeReference<ResponseStructure<AccountResponseDto>>() {
				});
	}

	private void updateAccountBalance(int accountId, BigDecimal newBalance) {

		UpdateAccountBalanceRequestDto requestDto = new UpdateAccountBalanceRequestDto();

		requestDto.setAccountId(accountId);
		requestDto.setAccountBalance(newBalance);

		accountRestClient.patch().uri("/account/updateaccountbalance")
				.header("X-Internal-Service-Key", internalServiceKey).body(requestDto).retrieve().toBodilessEntity();
	}

	// Deposit Money
	public ResponseStructure<TransactionDetailsResponseDto> depositMoney(@Valid DepositRequestDto depositRequestDto,
			int authUserId, String userRole) {

		if (!"CUSTOMER".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("Your not authorized to deposit money");
		}

		ResponseStructure<CustomerResponseDto> customerResponseStructure = getCustomerDetails(authUserId);

		// customer details
		CustomerResponseDto customerResponseDto = customerResponseStructure.getData();

		ResponseStructure<AccountResponseDto> accoutResponseStructure = getAccountDetails(
				depositRequestDto.getAccountId(), authUserId, userRole);
		// account details
		AccountResponseDto accountResponseDto = accoutResponseStructure.getData();

		if (customerResponseDto.getCustomerId() != accountResponseDto.getCustomerId()) {
			throw new AccessDeniedException("You are not authorized to deposit into this account");
		}

		if (!accountResponseDto.getAccountStatus().equalsIgnoreCase("ACTIVE")) {
			throw new AccountStatusException("Account status must ACTIVE");
		}

		// before bank balance
		BigDecimal beforebalance = accountResponseDto.getAccountBalance();
		// transfer amount
		BigDecimal transferAmount = depositRequestDto.getDepositAmount();

		// after bank balance
		BigDecimal afterBalance = beforebalance.add(transferAmount);

		updateAccountBalance(accountResponseDto.getAccountId(), afterBalance);

		Transaction transaction = new Transaction();

		transaction.setAccountId(accountResponseDto.getAccountId());
		transaction.setAmount(transferAmount);
		transaction.setBalanceAfter(afterBalance);
		transaction.setBalanceBefore(beforebalance);
		transaction.setDescription(depositRequestDto.getDescription());
		transaction.setTransactionReference("TXN" + UUID.randomUUID().toString().replace("-", ""));
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setTransactionStatus(TransactionStatus.SUCCESS);
		transaction.setTransactionType(TransactionType.DEPOSIT);

		Transaction saveTransaction = transactionServiceRepository.save(transaction);

		TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

		responseDto.setSenderAccountId(saveTransaction.getAccountId());
		responseDto.setAmount(saveTransaction.getAmount());
		responseDto.setBalanceAfter(saveTransaction.getBalanceAfter());
		responseDto.setBalanceBefore(saveTransaction.getBalanceBefore());
		responseDto.setDescription(saveTransaction.getDescription());
		responseDto.setTransactionDate(saveTransaction.getTransactionDate());
		responseDto.setTransactionId(saveTransaction.getTransactionId());
		responseDto.setTransactionReference(saveTransaction.getTransactionReference());
		responseDto.setTransactionStatus(saveTransaction.getTransactionStatus());
		responseDto.setTransactionType(saveTransaction.getTransactionType());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Transaction Successfully Completed!", responseDto);
	}

	// Withdrawal Amount
	public ResponseStructure<TransactionDetailsResponseDto> withdrawalAmount(
			@Valid WithdrawalRequestDto withdrawalRequestDto, int authUserId, String userRole) {

		if (!"CUSTOMER".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("You are not authorized to withdraw from this account");
		}

		ResponseStructure<CustomerResponseDto> customrResponseStructure = getCustomerDetails(authUserId);

		// get customer details
		CustomerResponseDto customerResponseDto = customrResponseStructure.getData();

		ResponseStructure<AccountResponseDto> accountResponseStructure = getAccountDetails(
				withdrawalRequestDto.getAccountId(), authUserId, userRole);

		AccountResponseDto accountResponseDto = accountResponseStructure.getData();

		if (customerResponseDto.getCustomerId() != accountResponseDto.getCustomerId()) {
			throw new AccessDeniedException("You are not authorized to withdraw from this account");
		}

		if (!accountResponseDto.getAccountStatus().equalsIgnoreCase("ACTIVE")) {
			throw new AccountStatusException("Account status must be ACTIVE");
		}

		BigDecimal balanceBefore = accountResponseDto.getAccountBalance();
		BigDecimal withdrawalAmount = withdrawalRequestDto.getWithdrawalAmount();

		// checking sufficient balance
		if (balanceBefore.compareTo(withdrawalAmount) < 0) {
			throw new InsufficientBalanceException("Insufficient funds");
		}

		BigDecimal balanceAfter = balanceBefore.subtract(withdrawalAmount);

		updateAccountBalance(accountResponseDto.getAccountId(), balanceAfter);

		Transaction transaction = new Transaction();

		transaction.setAccountId(accountResponseDto.getAccountId());
		transaction.setAmount(withdrawalAmount);
		transaction.setBalanceBefore(balanceBefore);
		transaction.setBalanceAfter(balanceAfter);
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setDescription(withdrawalRequestDto.getDescription());
		transaction.setTransactionReference("TXN" + UUID.randomUUID().toString().replace("-", ""));

		transaction.setTransactionStatus(TransactionStatus.SUCCESS);
		transaction.setTransactionType(TransactionType.WITHDRAWAL);

		// Save transaction
		Transaction saveTransaction = transactionServiceRepository.save(transaction);

		// Map entity to response DTO
		TransactionDetailsResponseDto dto = new TransactionDetailsResponseDto();

		dto.setSenderAccountId(saveTransaction.getAccountId());
		dto.setTransactionId(saveTransaction.getTransactionId());
		dto.setAmount(saveTransaction.getAmount());
		dto.setBalanceBefore(saveTransaction.getBalanceBefore());
		dto.setBalanceAfter(saveTransaction.getBalanceAfter());
		dto.setDescription(saveTransaction.getDescription());
		dto.setTransactionDate(saveTransaction.getTransactionDate());
		dto.setTransactionReference(saveTransaction.getTransactionReference());
		dto.setTransactionType(saveTransaction.getTransactionType());
		dto.setTransactionStatus(TransactionStatus.SUCCESS);

		return new ResponseStructure<>(HttpStatus.OK.value(), "Money Withdrawal Successfully", dto);
	}

	// transfer money
	public ResponseStructure<TransactionDetailsResponseDto> transferMoney(TransferRequestDto transferRequestDto,
			String userRole, int authUserId) {

		if (!"Customer".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("You are not authorized to transfer money from this account");
		}

		ResponseStructure<CustomerResponseDto> customerResponseStructure = getCustomerDetails(authUserId);

		// customer details
		CustomerResponseDto customerResponseDto = customerResponseStructure.getData();

		ResponseStructure<AccountResponseDto> accountreResponseStructure = getAccountDetails(
				transferRequestDto.getSenderAccountId(), authUserId, userRole);

		// sender account details
		AccountResponseDto senderAccountResponseDto = accountreResponseStructure.getData();

		if (customerResponseDto.getCustomerId() != senderAccountResponseDto.getCustomerId()) {
			throw new AccessDeniedException("You are not authorized to transfer money from this account");
		}

		if (!"Active".equalsIgnoreCase(senderAccountResponseDto.getAccountStatus())) {
			throw new AccountStatusException("Account status must be Active");
		}

		ResponseStructure<AccountResponseDto> receiverAccountResponseStructure = getReceiverAccountDetails(
				transferRequestDto.getReceiverAccountId());

		// receiver account details
		AccountResponseDto receiverAccountResponseDto = receiverAccountResponseStructure.getData();

		if (senderAccountResponseDto.getAccountId() == receiverAccountResponseDto.getAccountId()) {
			throw new SameAccountTransferException("Sender and receiver accounts cannot be the same");
		}

		if (!receiverAccountResponseDto.getAccountStatus().equalsIgnoreCase("ACTIVE")) {
			throw new AccountStatusException("Account status must be ACTIVE");
		}

		BigDecimal transferAmount = transferRequestDto.getTransferAmount();

		BigDecimal senderAccountBalance = senderAccountResponseDto.getAccountBalance();

		if (senderAccountBalance.compareTo(transferAmount) < 0) {
			throw new InsufficientBalanceException("Insufficient funds");
		}

		BigDecimal beforeSenderAccountBalance = senderAccountResponseDto.getAccountBalance();

		BigDecimal afterSenderAccountBalance = beforeSenderAccountBalance.subtract(transferAmount);

		updateAccountBalance(senderAccountResponseDto.getAccountId(), afterSenderAccountBalance);

		BigDecimal beforeReceiverAccountBalance = receiverAccountResponseDto.getAccountBalance();

		BigDecimal afterReceiverAccountBalance = beforeReceiverAccountBalance.add(transferAmount);

		updateAccountBalance(receiverAccountResponseDto.getAccountId(), afterReceiverAccountBalance);

		Transaction transaction = new Transaction();

		transaction.setAccountId(senderAccountResponseDto.getAccountId());
		transaction.setAmount(transferRequestDto.getTransferAmount());
		transaction.setBalanceAfter(afterSenderAccountBalance);
		transaction.setBalanceBefore(beforeSenderAccountBalance);
		transaction.setDescription(transferRequestDto.getDescription());
		transaction.setReceiverAccountId(transferRequestDto.getReceiverAccountId());
		transaction.setTransactionDate(LocalDateTime.now());
		transaction.setTransactionReference("TXN" + UUID.randomUUID().toString().replace("-", ""));
		transaction.setTransactionStatus(TransactionStatus.SUCCESS);
		transaction.setTransactionType(TransactionType.TRANSFER);

		Transaction saveTransaction = transactionServiceRepository.save(transaction);

		TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

		responseDto.setSenderAccountId(saveTransaction.getAccountId());
		responseDto.setReceiverAccountId(saveTransaction.getReceiverAccountId());
		responseDto.setAmount(saveTransaction.getAmount());
		responseDto.setBalanceAfter(saveTransaction.getBalanceAfter());
		responseDto.setBalanceBefore(saveTransaction.getBalanceBefore());
		responseDto.setDescription(saveTransaction.getDescription());
		responseDto.setTransactionDate(saveTransaction.getTransactionDate());
		responseDto.setTransactionId(saveTransaction.getTransactionId());
		responseDto.setTransactionReference(saveTransaction.getTransactionReference());
		responseDto.setTransactionStatus(saveTransaction.getTransactionStatus());
		responseDto.setTransactionType(saveTransaction.getTransactionType());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Transaction Successfully", responseDto);
	}

	// get transaction by id
	public ResponseStructure<TransactionDetailsResponseDto> getTransactionBasedOnId(int transactionId, String userRole,
			int authUserId) {

		if (!"Customer".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("Access Denied");
		}

		Transaction transaction = transactionServiceRepository.findById(transactionId)
				.orElseThrow(() -> new TransactionNotFoundException("Transaction Not Found"));

		ResponseStructure<AccountResponseDto> accountResponseStructure = getAccountDetails(transaction.getAccountId(),
				authUserId, userRole);

		AccountResponseDto accountResponseDto = accountResponseStructure.getData();

		ResponseStructure<CustomerResponseDto> customerResponseStructure = getCustomerDetails(authUserId);

		CustomerResponseDto customerResponseDto = customerResponseStructure.getData();

		if (customerResponseDto.getCustomerId() != accountResponseDto.getCustomerId()) {
			throw new AccessDeniedException("Your not authorized user");
		}

		TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

		responseDto.setAmount(transaction.getAmount());
		responseDto.setBalanceAfter(transaction.getBalanceAfter());
		responseDto.setBalanceBefore(transaction.getBalanceBefore());
		responseDto.setDescription(transaction.getDescription());
		responseDto.setTransactionReference(transaction.getTransactionReference());
		responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
		responseDto.setSenderAccountId(transaction.getAccountId());
		responseDto.setTransactionDate(transaction.getTransactionDate());
		responseDto.setTransactionId(transaction.getTransactionId());
		responseDto.setTransactionStatus(transaction.getTransactionStatus());
		responseDto.setTransactionType(transaction.getTransactionType());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Transaction Details", responseDto);

	}

	// get all transactions by account id
	public ResponseStructure<List<TransactionDetailsResponseDto>> getAllTransactionsByAccountId(int accountId,
			String userRole, int authUserId) {

		if (!"Customer".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("Access Denied");
		}

		ResponseStructure<CustomerResponseDto> customerResponseStructure = getCustomerDetails(authUserId);
		CustomerResponseDto customerResponseDto = customerResponseStructure.getData();
		ResponseStructure<AccountResponseDto> accountResponseStructure = getAccountDetails(accountId, authUserId,
				userRole);
		AccountResponseDto accountResponseDto = accountResponseStructure.getData();

		if (customerResponseDto.getCustomerId() != accountResponseDto.getCustomerId()) {
			throw new AccessDeniedException("Your are not authorized user");
		}

		List<Transaction> transactions = transactionServiceRepository.findByAccountId(accountId);

		List<TransactionDetailsResponseDto> responseDtos = new ArrayList<TransactionDetailsResponseDto>();

		for (Transaction transaction : transactions) {

			TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

			responseDto.setAmount(transaction.getAmount());
			responseDto.setBalanceAfter(transaction.getBalanceAfter());
			responseDto.setBalanceBefore(transaction.getBalanceBefore());
			responseDto.setDescription(transaction.getDescription());
			responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
			responseDto.setSenderAccountId(transaction.getAccountId());
			responseDto.setTransactionDate(transaction.getTransactionDate());
			responseDto.setTransactionId(transaction.getTransactionId());
			responseDto.setTransactionReference(transaction.getTransactionReference());
			responseDto.setTransactionStatus(transaction.getTransactionStatus());
			responseDto.setTransactionType(transaction.getTransactionType());

			responseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "All Transaction Details", responseDtos);
	}

	// get all transactions
	public ResponseStructure<List<TransactionDetailsResponseDto>> getAllTransactions(String userRole) {

		if (!"Admin".equalsIgnoreCase(userRole)) {
			throw new AccessDeniedException("Your not authorized to get all transactions");
		}

		List<Transaction> transactions = transactionServiceRepository.findAll();
		List<TransactionDetailsResponseDto> responseDtos = new ArrayList<TransactionDetailsResponseDto>();

		for (Transaction transaction : transactions) {

			TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

			responseDto.setAmount(transaction.getAmount());
			responseDto.setBalanceAfter(transaction.getBalanceAfter());
			responseDto.setBalanceBefore(transaction.getBalanceBefore());
			responseDto.setDescription(transaction.getDescription());
			responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
			responseDto.setSenderAccountId(transaction.getAccountId());
			responseDto.setTransactionDate(transaction.getTransactionDate());
			responseDto.setTransactionId(transaction.getTransactionId());
			responseDto.setTransactionReference(transaction.getTransactionReference());
			responseDto.setTransactionStatus(transaction.getTransactionStatus());
			responseDto.setTransactionType(transaction.getTransactionType());

			responseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here All Transaction Details", responseDtos);
	}

	// Get all transactions by status
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionsByStatus(
			TransactionStatus transactionStatus, int accountId, String userRole, int authUserId) {

		List<Transaction> transactions;

		if ("ADMIN".equalsIgnoreCase(userRole)) {

			transactions = transactionServiceRepository.findByTransactionStatus(transactionStatus);

		} else if ("CUSTOMER".equalsIgnoreCase(userRole)) {

			ResponseStructure<CustomerResponseDto> customerResponse = getCustomerDetails(authUserId);

			CustomerResponseDto customer = customerResponse.getData();

			if (customer == null) {
				throw new AccessDeniedException("Customer not found");
			}

			int customerId = customer.getCustomerId();

			ResponseStructure<List<AccountResponseDto>> accountResponse = accountRestClient.get()
					.uri("/account/getaccountsbycustomerid?customerId={customerId}", customerId)
					.header("X-Internal-Service-Key", internalServiceKey).header("User-Id", String.valueOf(authUserId))
					.header("User-Role", userRole).retrieve()
					.body(new ParameterizedTypeReference<ResponseStructure<List<AccountResponseDto>>>() {
					});

			if (accountResponse == null || accountResponse.getData() == null) {
				throw new AccessDeniedException("Unable to retrieve customer accounts");
			}

			boolean accountExists = accountResponse.getData().stream()
					.anyMatch(account -> account.getAccountId() == accountId);

			if (!accountExists) {
				throw new AccessDeniedException("You are not authorized to access this account's transactions");
			}

			transactions = transactionServiceRepository
					.findByTransactionStatusAndAccountIdOrTransactionStatusAndReceiverAccountId(transactionStatus,
							accountId, transactionStatus, accountId);

		} else {
			throw new AccessDeniedException("Access Denied");
		}

		List<TransactionDetailsResponseDto> responseDtos = new ArrayList<>();

		for (Transaction transaction : transactions) {

			TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

			responseDto.setAmount(transaction.getAmount());
			responseDto.setBalanceAfter(transaction.getBalanceAfter());
			responseDto.setBalanceBefore(transaction.getBalanceBefore());
			responseDto.setDescription(transaction.getDescription());
			responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
			responseDto.setSenderAccountId(transaction.getAccountId());
			responseDto.setTransactionDate(transaction.getTransactionDate());
			responseDto.setTransactionId(transaction.getTransactionId());
			responseDto.setTransactionReference(transaction.getTransactionReference());
			responseDto.setTransactionStatus(transaction.getTransactionStatus());
			responseDto.setTransactionType(transaction.getTransactionType());

			responseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Transactions retrieved successfully", responseDtos);
	}

	// get transactions by transactionType
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionByType(TransactionType transactionType,
			int accountId, String userRole, int authUserId) {

		List<Transaction> transactions;

		if ("Admin".equalsIgnoreCase(userRole)) {
			transactions = transactionServiceRepository.findByTransactionType(transactionType);
		} else if ("Customer".equalsIgnoreCase(userRole)) {
			ResponseStructure<CustomerResponseDto> customerResponseStructure = getCustomerDetails(authUserId);

			CustomerResponseDto customerResponseDto = customerResponseStructure.getData();

			if (customerResponseDto == null) {
				throw new AccessDeniedException("Customer Not Found");
			}

			int customerId = customerResponseDto.getCustomerId();

			ResponseStructure<List<AccountResponseDto>> accountResponseStructure = accountRestClient.get()
					.uri("/account/getaccountsbycustomerid?customerId={customerId}", customerId)
					.header("X-Internal-Service-Key", internalServiceKey).header("User-Id", String.valueOf(authUserId))
					.header("User-Role", userRole).retrieve()
					.body(new ParameterizedTypeReference<ResponseStructure<List<AccountResponseDto>>>() {
					});

			if (accountResponseStructure == null || accountResponseStructure.getData() == null) {
				throw new AccessDeniedException("Unable to get the customer account details");
			}

			boolean accountExists = accountResponseStructure.getData().stream()
					.anyMatch(account -> account.getAccountId() == accountId);

			if (!accountExists) {
				throw new AccessDeniedException("You are not authorized to access this account's transactions");
			}

			transactions = transactionServiceRepository
					.findByTransactionTypeAndAccountIdOrTransactionTypeAndReceiverAccountId(transactionType, accountId,
							transactionType, accountId);
		} else {

			throw new AccessDeniedException("Access Denied");
		}

		List<TransactionDetailsResponseDto> responseDtos = new ArrayList<>();

		for (Transaction transaction : transactions) {

			TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

			responseDto.setAmount(transaction.getAmount());
			responseDto.setBalanceAfter(transaction.getBalanceAfter());
			responseDto.setBalanceBefore(transaction.getBalanceBefore());
			responseDto.setDescription(transaction.getDescription());
			responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
			responseDto.setSenderAccountId(transaction.getAccountId());
			responseDto.setTransactionDate(transaction.getTransactionDate());
			responseDto.setTransactionId(transaction.getTransactionId());
			responseDto.setTransactionReference(transaction.getTransactionReference());
			responseDto.setTransactionStatus(transaction.getTransactionStatus());
			responseDto.setTransactionType(transaction.getTransactionType());

			responseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here All Transaction Details", responseDtos);

	}

	// Get transactions by transaction date
	public ResponseStructure<List<TransactionDetailsResponseDto>> getTransactionsByTransactionDate(
	        String userRole, int authUserId, LocalDate fromDate, LocalDate toDate) {

		
		if (fromDate == null || toDate == null) {
		    throw new IllegalArgumentException("From date and To date are required");
		}

		if (fromDate.isAfter(toDate)) {
		    throw new IllegalArgumentException("From date cannot be greater than to date");
		}

	    // Convert LocalDate into LocalDateTime
	    LocalDateTime fromDateTime = fromDate.atStartOfDay();
	    LocalDateTime toDateTime = toDate.atTime(LocalTime.MAX);

	    List<Transaction> transactions;

	    if ("Admin".equalsIgnoreCase(userRole)) {

	        transactions = transactionServiceRepository.findByTransactionDateBetween(
	                fromDateTime, toDateTime);

	    } else if ("Customer".equalsIgnoreCase(userRole)) {

	        ResponseStructure<CustomerResponseDto> customerResponse = getCustomerDetails(authUserId);

	        if (customerResponse == null || customerResponse.getData() == null) {
	            throw new AccessDeniedException("Customer Not Found");
	        }

	        int customerId = customerResponse.getData().getCustomerId();

	        ResponseStructure<List<AccountResponseDto>> accountResponse = accountRestClient.get()
	                .uri("/account/getaccountsbycustomerid?customerId={customerId}", customerId)
	                .header("X-Internal-Service-Key", internalServiceKey)
	                .header("User-Id", String.valueOf(authUserId))
	                .header("User-Role", userRole)
	                .retrieve()
	                .body(new ParameterizedTypeReference<ResponseStructure<List<AccountResponseDto>>>() {});

	        if (accountResponse == null || accountResponse.getData() == null
	                || accountResponse.getData().isEmpty()) {
	            throw new AccessDeniedException("No accounts found for this customer");
	        }

	        
	        List<Integer> accountIds = accountResponse.getData().stream()
	                .map(AccountResponseDto::getAccountId)
	                .toList();

	        transactions = transactionServiceRepository.findCustomerTransactions(
	                accountIds, fromDateTime, toDateTime);

	    } else {
	        throw new AccessDeniedException("Access Denied");
	    }

	    List<TransactionDetailsResponseDto> responseDtos = new ArrayList<>();

	    for (Transaction transaction : transactions) {

	        TransactionDetailsResponseDto responseDto = new TransactionDetailsResponseDto();

	        responseDto.setAmount(transaction.getAmount());
	        responseDto.setBalanceAfter(transaction.getBalanceAfter());
	        responseDto.setBalanceBefore(transaction.getBalanceBefore());
	        responseDto.setDescription(transaction.getDescription());
	        responseDto.setReceiverAccountId(transaction.getReceiverAccountId());
	        responseDto.setSenderAccountId(transaction.getAccountId());
	        responseDto.setTransactionDate(transaction.getTransactionDate());
	        responseDto.setTransactionId(transaction.getTransactionId());
	        responseDto.setTransactionReference(transaction.getTransactionReference());
	        responseDto.setTransactionStatus(transaction.getTransactionStatus());
	        responseDto.setTransactionType(transaction.getTransactionType());

	        responseDtos.add(responseDto);
	    }

	    return new ResponseStructure<>(
	            HttpStatus.OK.value(),
	            "Here All Transaction Details",
	            responseDtos);
	}
}