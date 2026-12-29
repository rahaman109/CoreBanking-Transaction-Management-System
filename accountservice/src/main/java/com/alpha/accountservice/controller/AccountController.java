package com.alpha.accountservice.controller;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.alpha.accountservice.entity.AccountStatus;
import com.alpha.accountservice.entity.AccountType;
import com.alpha.accountservice.exception.AccessDeniedException;
import com.alpha.accountservice.requestdto.AccountRequestDto;
import com.alpha.accountservice.requestdto.AccountStatusUpdateRequestDto;
import com.alpha.accountservice.requestdto.UpdateAccountBalanceRequestDto;
import com.alpha.accountservice.requestdto.UpdateAccountDetailsRequestDto;
import com.alpha.accountservice.responsedto.AccountDetailsResponseDto;
import com.alpha.accountservice.responsedto.AccountResponseDto;
import com.alpha.accountservice.responsedto.BlockedAccountResponseDto;
import com.alpha.accountservice.responsedto.CheckAccountStatusResponseDto;
import com.alpha.accountservice.responsedto.GetAccountBalanceResponseDto;
import com.alpha.accountservice.responsedto.ResponseStructure;
import com.alpha.accountservice.responsedto.UpdateAccountDetailsResponseDto;
import com.alpha.accountservice.service.AccountService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/account")
public class AccountController {

	// constructor DI
	final private AccountService accountService;

	@Value("${internal.service.key}")
	private String internalServiceKey;

	public AccountController(AccountService accountService) {
		this.accountService = accountService;
	}

	// account creation
	@PostMapping("/create")
	public ResponseStructure<AccountResponseDto> accountCreate(@RequestHeader("User-Id") int authUserId,
			@Valid @RequestBody AccountRequestDto accountRequestDto) {
		return accountService.accountCreate(authUserId, accountRequestDto);
	}

	// get all accounts
	@GetMapping("/getallaccounts")
	public ResponseStructure<List<AccountDetailsResponseDto>> getAllAccount() {
		return accountService.getAllAccounts();
	}

	// get account by account ID
	@GetMapping("/getaccountbyid")
	public ResponseStructure<AccountDetailsResponseDto> getAccountById(@RequestParam int accountId,
			@RequestHeader("User-Id") int authUserId) {
		return accountService.getAccountById(accountId, authUserId);
	}

	// get accounts by customer ID
	@GetMapping("/getaccountsbycustomerid")
	public ResponseStructure<List<AccountDetailsResponseDto>> getAccountsByCustomerId(
			@RequestHeader("User-Id") int authUserId) {
		return accountService.getAccountsByCustomerId(authUserId);
	}

	// update status
	@PatchMapping("/updatestatus")
	public ResponseStructure<List<AccountDetailsResponseDto>> updateStatus(
			@Valid @RequestBody AccountStatusUpdateRequestDto accountStatusUpdateRequestDto,
			@RequestParam int customerId) {
		return accountService.updateStatus(accountStatusUpdateRequestDto, customerId);
	}

	// close bank account
	@PatchMapping("/closebankaccount")
	public ResponseStructure<AccountDetailsResponseDto> closeBankAccoount(@RequestParam int accountId,
			@RequestHeader("User-Id") int authUserId) {
		return accountService.closeBankAccount(accountId, authUserId);
	}

	// get account balance
	@GetMapping("/getaccountbalance")
	public ResponseStructure<GetAccountBalanceResponseDto> getAccountBalance(@RequestParam int accountId,
			@RequestHeader("User-Id") int authUserId) {
		return accountService.getAccountBalance(accountId, authUserId);
	}

	// check account status
	@GetMapping("/checkaccountstatus")
	public ResponseStructure<CheckAccountStatusResponseDto> checkAccountStatus(@RequestParam int accountId,
			@RequestHeader("User-Id") int authUserId) {
		return accountService.checkAccountStatus(accountId, authUserId);
	}

	// account exist
	@GetMapping("/accountexist")
	public ResponseStructure<Boolean> accountExists(@RequestParam int accountId) {
		return accountService.accountExists(accountId);
	}

	// Get Accounts By AccountType
	@GetMapping("/accountsbyaccounttype")
	public ResponseStructure<List<AccountDetailsResponseDto>> getAccountsByAccountType(
			@RequestParam AccountType accountType) {
		return accountService.getAccountsByAccountType(accountType);
	}

	// get active accounts
	@GetMapping("/activeaccounts")
	public ResponseStructure<List<AccountDetailsResponseDto>> activeAccounts(
			@RequestParam AccountStatus accountStatus) {
		return accountService.getActiveAccounts(accountStatus);
	}

	// get blocked accounts
	@GetMapping("/blockedaccounts")
	public ResponseStructure<List<BlockedAccountResponseDto>> getBlockedAccounts(
			@RequestParam AccountStatus accountStatus) {
		return accountService.getBlockedAccounts(accountStatus);
	}

	// get accounts by balance range
	@GetMapping("/getaccountsbybalance")
	public ResponseEntity<ResponseStructure<List<AccountDetailsResponseDto>>> getAccountsByBalanceRange(
			@RequestParam BigDecimal minimumBalance, @RequestParam BigDecimal maximumBalance) {

		return accountService.getAccountsByBalanceRange(minimumBalance, maximumBalance);
	}

	// update account details
	@PutMapping("/updateaccountdetails")
	public ResponseStructure<UpdateAccountDetailsResponseDto> updateAccountDetails(@RequestParam int accountId,
			@RequestBody UpdateAccountDetailsRequestDto updateAccountDetailsRequestDto,
			@RequestHeader("User-Id") int authUserId) {

		return accountService.updateAccountDetails(accountId, updateAccountDetailsRequestDto, authUserId);
	}

	// update account balance
	@PatchMapping("/updateaccountbalance")
	public ResponseStructure<UpdateAccountDetailsResponseDto> updateAccountBalance(
			@Valid @RequestBody UpdateAccountBalanceRequestDto updateAccountBalanceRequestDto,
			@RequestHeader("X-Internal-Service-Key") String serviceKey) {

		if (!MessageDigest.isEqual(serviceKey.getBytes(StandardCharsets.UTF_8),
				internalServiceKey.getBytes(StandardCharsets.UTF_8))) {

			throw new AccessDeniedException("Unauthorized service access");
		}

		return accountService.updateAccountBalance(updateAccountBalanceRequestDto);
	}

	// my account API
	@GetMapping("/myaccount")
	public ResponseStructure<List<AccountDetailsResponseDto>> myAccount(@RequestHeader("User-Id") Integer authUserId) {
		return accountService.myAccount(authUserId);
	}

	@GetMapping("/internal/account-details")
	public ResponseStructure<AccountDetailsResponseDto> getAccountDetailsForTransfer(@RequestParam int accountId,
			@RequestHeader("X-Internal-Service-Key") String serviceKey) {

		if (!MessageDigest.isEqual(serviceKey.getBytes(StandardCharsets.UTF_8),
				internalServiceKey.getBytes(StandardCharsets.UTF_8))) {
			throw new AccessDeniedException("Unauthorized service access");
		}

		return accountService.getAccountDetailsForTransfer(accountId);
	}
}
