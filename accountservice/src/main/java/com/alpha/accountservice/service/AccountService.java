package com.alpha.accountservice.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import com.alpha.accountservice.entity.Account;
import com.alpha.accountservice.exception.AccessDeniedException;
import com.alpha.accountservice.exception.AccountBalanceException;
import com.alpha.accountservice.exception.AccountNotFoundException;
import com.alpha.accountservice.exception.AccountStatusException;
import com.alpha.accountservice.entity.AccountStatus;
import com.alpha.accountservice.entity.AccountType;
import com.alpha.accountservice.repository.AccountRepository;
import com.alpha.accountservice.requestdto.AccountRequestDto;
import com.alpha.accountservice.requestdto.AccountStatusUpdateRequestDto;
import com.alpha.accountservice.requestdto.UpdateAccountBalanceRequestDto;
import com.alpha.accountservice.requestdto.UpdateAccountDetailsRequestDto;
import com.alpha.accountservice.responsedto.AccountDetailsResponseDto;
import com.alpha.accountservice.responsedto.AccountResponseDto;
import com.alpha.accountservice.responsedto.BlockedAccountResponseDto;
import com.alpha.accountservice.responsedto.CheckAccountStatusResponseDto;
import com.alpha.accountservice.responsedto.CustomerResponseDto;
import com.alpha.accountservice.responsedto.GetAccountBalanceResponseDto;
import com.alpha.accountservice.responsedto.ResponseStructure;
import com.alpha.accountservice.responsedto.UpdateAccountDetailsResponseDto;

import jakarta.transaction.Transactional;

@Service
public class AccountService {

	// constructor DI
	private final AccountRepository accountRepository;
	private final RestClient customerRestClient;

	public AccountService(AccountRepository accountRepository, RestClient customerRestClient) {
		this.accountRepository = accountRepository;
		this.customerRestClient = customerRestClient;
	}

	// generate unique account number using TIMESTAMP
	private String generateAccountNumber() {

		long sequenceNumber = accountRepository.getNextAccountNumber();
		long timeStamp = System.currentTimeMillis();

		return "AC" + timeStamp + sequenceNumber;
	}

	// 
	public ResponseStructure<AccountDetailsResponseDto> getAccountDetailsForTransfer(int accountId) {

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account Not Found, Account ID: " + accountId));

		AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setCustomerId(account.getCustomerId());
		responseDto.setAccountNumber(account.getAccountNumber());
		responseDto.setAccountStatus(account.getAccountStatus());
		responseDto.setAccountBalance(account.getAccountBalance());
		responseDto.setAccountType(account.getAccountType());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Details Retrieved Successfully", responseDto);
	}

	// for customerId verification, I used RESTCLIENT spring framework tool
	private void verifyCustomerExists(int customerId) {

		try {
			customerRestClient.get().uri("/customer/getcustomerbyid?customerId={customerId}", customerId).retrieve()
					.toBodilessEntity();

		} catch (HttpClientErrorException.NotFound ex) {
			throw new RuntimeException("Customer not found. Customer ID: " + customerId);
		}
	}

	// these method use for fetching the data authenticated customer data from the
	// customer Service
	private int getCustomerIdByAuthUserId(int authUserId) {

		ResponseStructure<CustomerResponseDto> response = customerRestClient.get()
				.uri("/customer/authUserId?authUserId={authUserId}", authUserId).retrieve()
				.body(new ParameterizedTypeReference<ResponseStructure<CustomerResponseDto>>() {
				});

		return response.getData().getCustomerId();
	}

	// account creation
	public ResponseStructure<AccountResponseDto> accountCreate(int authUserId, AccountRequestDto accountRequestDto) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = new Account();

		account.setCustomerId(customerId);
		account.setAccountNumber(generateAccountNumber());
		account.setAccountType(accountRequestDto.getAccountType());
		account.setAccountNickname(accountRequestDto.getAccountNickname());
		account.setAccountStatus(AccountStatus.ACTIVE);
		account.setAccountBalance(BigDecimal.ZERO);

		Account saveAccount = accountRepository.save(account);

		AccountResponseDto responseDto = new AccountResponseDto();

		responseDto.setCustomerId(saveAccount.getCustomerId());
		responseDto.setAccountId(saveAccount.getAccountId());
		responseDto.setAccountNumber(saveAccount.getAccountNumber());

		return new ResponseStructure<>(HttpStatus.CREATED.value(), "Account Created", responseDto);
	}

	// get all accounts
	public ResponseStructure<List<AccountDetailsResponseDto>> getAllAccounts() {

		List<Account> accounts = accountRepository.findAll();
		List<AccountDetailsResponseDto> responseDtos = new ArrayList<AccountDetailsResponseDto>();

		for (Account account : accounts) {
			AccountDetailsResponseDto accountDetailsResponseDto = new AccountDetailsResponseDto();

			accountDetailsResponseDto.setCustomerId(account.getCustomerId());
			accountDetailsResponseDto.setAccountId(account.getAccountId());
			accountDetailsResponseDto.setAccountNumber(account.getAccountNumber());
			accountDetailsResponseDto.setAccountType(account.getAccountType());
			accountDetailsResponseDto.setAccountStatus(account.getAccountStatus());
			accountDetailsResponseDto.setAccountBalance(account.getAccountBalance());

			responseDtos.add(accountDetailsResponseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here All Customer Accounts", responseDtos);
	}

	// get account by using accountId
	public ResponseStructure<AccountDetailsResponseDto> getAccountById(int accountId, int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account Not Found, Account ID: " + accountId));

		if (account.getCustomerId() != customerId) {
			throw new AccessDeniedException("Your not authorized to get account details");
		}

		AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setCustomerId(account.getCustomerId());
		responseDto.setAccountNumber(account.getAccountNumber());
		responseDto.setAccountStatus(account.getAccountStatus());
		responseDto.setAccountBalance(account.getAccountBalance());
		responseDto.setAccountType(account.getAccountType());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here Customer Account Details", responseDto);

	}

	// get accounts by customer ID
	public ResponseStructure<List<AccountDetailsResponseDto>> getAccountsByCustomerId(int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);
		List<Account> accounts = accountRepository.findByCustomerId(customerId);

		List<AccountDetailsResponseDto> accountDeatilsResponseDtos = accounts.stream().map(account -> {
			AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();
			responseDto.setAccountId(account.getAccountId());
			responseDto.setCustomerId(account.getCustomerId());
			responseDto.setAccountNumber(account.getAccountNumber());
			responseDto.setAccountType(account.getAccountType());
			responseDto.setAccountStatus(account.getAccountStatus());
			responseDto.setAccountBalance(account.getAccountBalance());

			return responseDto;
		}).toList();

		return new ResponseStructure<>(HttpStatus.OK.value(),
				"Here Account Details Based on customer id: " + customerId, accountDeatilsResponseDtos);
	}

	// update account status
	@Transactional
	public ResponseStructure<List<AccountDetailsResponseDto>> updateStatus(
			AccountStatusUpdateRequestDto accountStatusUpdateRequestDto, int customerId) {

		verifyCustomerExists(customerId);
		List<Account> accounts = accountRepository.findByCustomerId(customerId);

		if (accounts.isEmpty()) {
			throw new AccountNotFoundException("No Accounts Founded, Based on Customer ID: " + customerId);
		}

		List<AccountDetailsResponseDto> accountDetailsResponseDtos = new ArrayList<AccountDetailsResponseDto>();

		for (Account account : accounts) {

			account.setAccountStatus(accountStatusUpdateRequestDto.getAccountStatus());

			accountRepository.save(account);

			AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();

			responseDto.setAccountId(account.getAccountId());
			responseDto.setCustomerId(account.getCustomerId());
			responseDto.setAccountNumber(account.getAccountNumber());
			responseDto.setAccountBalance(account.getAccountBalance());
			responseDto.setAccountType(account.getAccountType());
			responseDto.setAccountStatus(account.getAccountStatus());

			accountDetailsResponseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(),
				"Account status updated successfully for Customer ID: " + customerId, accountDetailsResponseDtos);
	}

	// close bank account
	@Transactional
	public ResponseStructure<AccountDetailsResponseDto> closeBankAccount(int accountId, int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = accountRepository.findById(accountId).orElseThrow(
				() -> new AccountNotFoundException("Account Not Found, Based on CustomerID: " + accountId));

		if (account.getCustomerId() != customerId) {
			throw new AccessDeniedException("Your not authorized to close account");
		}

		if (account.getAccountStatus() == AccountStatus.CLOSED) {
			throw new AccountNotFoundException("Account already closed !!");
		}

		if (account.getAccountBalance().compareTo(BigDecimal.ZERO) != 0) {
			throw new AccountBalanceException("Account Balance must be ZERO !!");
		}

		account.setAccountStatus(AccountStatus.CLOSED);
		accountRepository.save(account);

		AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setCustomerId(account.getCustomerId());
		responseDto.setAccountNumber(account.getAccountNumber());
		responseDto.setAccountStatus(account.getAccountStatus());
		responseDto.setAccountType(account.getAccountType());
		responseDto.setAccountBalance(account.getAccountBalance());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Closed Successfully", responseDto);
	}

	// get account balance
	public ResponseStructure<GetAccountBalanceResponseDto> getAccountBalance(int accountId, int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account Not Found, Based on AccountID: " + accountId));

		if (account.getCustomerId() != customerId) {
			throw new AccessDeniedException("Your not authorized to get account balance");
		}

		GetAccountBalanceResponseDto responseDto = new GetAccountBalanceResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setAccountNumber(account.getAccountNumber());
		responseDto.setAccountBalance(account.getAccountBalance());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Balance Retrieved Successfully", responseDto);
	}

	// check account status
	public ResponseStructure<CheckAccountStatusResponseDto> checkAccountStatus(int accountId, int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account Not Found, Based on accountId: " + accountId));

		if (account.getCustomerId() != customerId) {
			throw new AccessDeniedException("Your not authorized to check account status");
		}

		CheckAccountStatusResponseDto responseDto = new CheckAccountStatusResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setAccountStatus(account.getAccountStatus());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Status Retrieved Successfully", responseDto);

	}

	// account exist or not ?
	public ResponseStructure<Boolean> accountExists(int accountId) {

		Boolean accountExists = accountRepository.existsById(accountId);

		if (!accountExists) {
			return new ResponseStructure<>(HttpStatus.NOT_FOUND.value(), "Account Not Exists", false);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Exists", true);
	}

	// get accounts by account type
	public ResponseStructure<List<AccountDetailsResponseDto>> getAccountsByAccountType(AccountType accountType) {

		List<Account> accounts = accountRepository.findAccountsByAccountType(accountType);

		if (accounts.isEmpty()) {
			throw new AccountNotFoundException("Account Not Found, Based on AccountType : " + accountType);
		}

		List<AccountDetailsResponseDto> responseDtos = new ArrayList<AccountDetailsResponseDto>();

		for (Account account : accounts) {

			AccountDetailsResponseDto dto = new AccountDetailsResponseDto();

			dto.setAccountId(account.getAccountId());
			dto.setCustomerId(account.getCustomerId());
			dto.setAccountNumber(account.getAccountNumber());
			dto.setAccountBalance(account.getAccountBalance());
			dto.setAccountStatus(account.getAccountStatus());
			dto.setAccountType(account.getAccountType());

			responseDtos.add(dto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Accounts Retrieved Successfully", responseDtos);
	}

	// active accounts
	public ResponseStructure<List<AccountDetailsResponseDto>> getActiveAccounts(AccountStatus accountStatus) {

		List<Account> accounts = accountRepository.findByAccountStatus(accountStatus);

		if (accounts.isEmpty()) {
			throw new AccountNotFoundException("No Active Accouonts Found");
		}

		List<AccountDetailsResponseDto> responseDtos = new ArrayList<AccountDetailsResponseDto>();

		for (Account account : accounts) {

			AccountDetailsResponseDto dto = new AccountDetailsResponseDto();

			dto.setAccountId(account.getAccountId());
			dto.setCustomerId(account.getCustomerId());
			dto.setAccountNumber(account.getAccountNumber());
			dto.setAccountType(account.getAccountType());
			dto.setAccountStatus(account.getAccountStatus());
			dto.setAccountBalance(account.getAccountBalance());

			responseDtos.add(dto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Active Accounts Retrieved Successfully", responseDtos);

	}

	// get blocked accounts
	public ResponseStructure<List<BlockedAccountResponseDto>> getBlockedAccounts(AccountStatus accountStatus) {

		List<Account> accounts = accountRepository.findByAccountStatus(accountStatus);

		if (accounts.isEmpty()) {
			throw new AccountNotFoundException("No Blocked Account Found");
		}

		List<BlockedAccountResponseDto> responseDtos = new ArrayList<BlockedAccountResponseDto>();

		for (Account account : accounts) {

			BlockedAccountResponseDto dto = new BlockedAccountResponseDto();

			dto.setAccountId(account.getAccountId());
			dto.setCustomerId(account.getCustomerId());
			dto.setAccountNumber(account.getAccountNumber());
			dto.setAccountStatus(account.getAccountStatus());
			dto.setAccountType(account.getAccountType());
			dto.setAccountBalanace(account.getAccountBalance());

			responseDtos.add(dto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Blocked accounts retrieved successfully", responseDtos);
	}

	// get accounts by balance range
	public ResponseEntity<ResponseStructure<List<AccountDetailsResponseDto>>> getAccountsByBalanceRange(
			BigDecimal minimumBalance, BigDecimal maximumBalance) {

		if (minimumBalance.compareTo(BigDecimal.ZERO) < 0 || maximumBalance.compareTo(minimumBalance) < 0) {
			throw new AccountBalanceException("Invalid Balance Range");
		}

		List<Account> accounts = accountRepository.findByAccountBalanceBetween(minimumBalance, maximumBalance);

		if (accounts.isEmpty()) {
			throw new AccountNotFoundException("No accounts found in this balance range");
		}

		List<AccountDetailsResponseDto> accountDetails = accounts.stream()
				.map(account -> new AccountDetailsResponseDto(account.getAccountId(), account.getCustomerId(),
						account.getAccountNumber(), account.getAccountType(), account.getAccountStatus(),
						account.getAccountBalance()))
				.toList();

		ResponseStructure<List<AccountDetailsResponseDto>> response = new ResponseStructure<>();

		response.setStatusCode(HttpStatus.OK.value());
		response.setMessage("Accounts retrieved successfully");
		response.setData(accountDetails);

		return new ResponseEntity<>(response, HttpStatus.OK);
	}

	// update account details
	public ResponseStructure<UpdateAccountDetailsResponseDto> updateAccountDetails(int accountId,
			UpdateAccountDetailsRequestDto updateAccountDetailsRequestDto, int authUserId) {

		int customerId = getCustomerIdByAuthUserId(authUserId);

		Account account = accountRepository.findById(accountId)
				.orElseThrow(() -> new AccountNotFoundException("Account Not Found, Account ID: " + accountId));

		if (account.getCustomerId() != customerId) {
			throw new AccountNotFoundException("Your not authorized to update this account");
		}

		account.setAccountNickname(updateAccountDetailsRequestDto.getAccountNickname());

		Account updateAccount = accountRepository.save(account);

		UpdateAccountDetailsResponseDto responseDto = new UpdateAccountDetailsResponseDto();

		responseDto.setAccountId(updateAccount.getAccountId());
		responseDto.setCustomerId(updateAccount.getCustomerId());
		responseDto.setAccountNumber(updateAccount.getAccountNumber());
		responseDto.setAccountNickname(updateAccount.getAccountNickname());
		responseDto.setAccountStatus(updateAccount.getAccountStatus());
		responseDto.setAccountType(updateAccount.getAccountType());
		responseDto.setAccountBalance(updateAccount.getAccountBalance());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account details updated successfully", responseDto);
	}

	// update account balance
	public ResponseStructure<UpdateAccountDetailsResponseDto> updateAccountBalance(
			UpdateAccountBalanceRequestDto updateAccountBalanceRequestDto) {

		Account account = accountRepository.findById(updateAccountBalanceRequestDto.getAccountId())
				.orElseThrow(() -> new AccountNotFoundException(
						"Account Not Found, Account ID: " + updateAccountBalanceRequestDto.getAccountId()));

		if (!(account.getAccountStatus().equals(AccountStatus.ACTIVE))) {
			throw new AccountStatusException("For update account balance, Account status must be ACTIVE");
		}

		account.setAccountBalance(updateAccountBalanceRequestDto.getAccountBalance());

		accountRepository.save(account);

		UpdateAccountDetailsResponseDto responseDto = new UpdateAccountDetailsResponseDto();

		responseDto.setAccountId(account.getAccountId());
		responseDto.setCustomerId(account.getCustomerId());
		responseDto.setAccountNumber(account.getAccountNumber());
		responseDto.setAccountNickname(account.getAccountNickname());
		responseDto.setAccountStatus(account.getAccountStatus());
		responseDto.setAccountType(account.getAccountType());
		responseDto.setAccountBalance(account.getAccountBalance());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Account Balance Updated", responseDto);
	}

	// my account API
	public ResponseStructure<List<AccountDetailsResponseDto>> myAccount(int authUserId) {

		// authenticated customer ID
		int customerId = getCustomerIdByAuthUserId(authUserId);

		List<Account> accounts = accountRepository.findByCustomerId(customerId);

		List<AccountDetailsResponseDto> responseDtos = new ArrayList<AccountDetailsResponseDto>();

		for (Account account : accounts) {
			AccountDetailsResponseDto responseDto = new AccountDetailsResponseDto();

			responseDto.setAccountId(account.getAccountId());
			responseDto.setCustomerId(account.getCustomerId());
			responseDto.setAccountNumber(account.getAccountNumber());
			responseDto.setAccountStatus(account.getAccountStatus());
			responseDto.setAccountType(account.getAccountType());
			responseDto.setAccountBalance(account.getAccountBalance());

			responseDtos.add(responseDto);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here Account Details", responseDtos);
	}

}
