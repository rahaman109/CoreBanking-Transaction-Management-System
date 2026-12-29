package com.alpha.customerservice.service;

import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import com.alpha.customerservice.entity.Customer;
import com.alpha.customerservice.exception.AccessDeniedException;
import com.alpha.customerservice.exception.CustomerEmailAlreadyExistExcepion;
import com.alpha.customerservice.exception.CustomerNotFoundException;
import com.alpha.customerservice.exception.CustomerNumberAlreadyExistException;
import com.alpha.customerservice.exception.DuplicateCustomerException;
import com.alpha.customerservice.repository.CustomerRepository;
import com.alpha.customerservice.requestDto.CustomerDto;
import com.alpha.customerservice.responseDto.CustomerResponseDto;
import com.alpha.customerservice.responseDto.ResponseStructure;

@Service
public class CustomerService {

	// Constructor DI
	private final CustomerRepository customerRepository;

	public CustomerService(CustomerRepository customerRepository) {
		this.customerRepository = customerRepository;
	}

	// customer registration
	public ResponseStructure<CustomerResponseDto> customerRegistration(CustomerDto customerDto, int authUserId, String userRole) {

		if (customerRepository.existsByEmail(customerDto.getEmail())) {
			throw new CustomerEmailAlreadyExistExcepion("Email already exists: " + customerDto.getEmail());
		}

		if (customerRepository.existsByMobileNumber(customerDto.getMobileNumber())) {
			throw new CustomerNumberAlreadyExistException("Mobile number exists: " + customerDto.getMobileNumber());
		}

		if (customerRepository.existsByauthUserId(authUserId)) {
			throw new DuplicateCustomerException("Customer already registered for this user");
		}
		
		if("CUSTOMER".equalsIgnoreCase(userRole))
		{
			Customer customer = new Customer();
			customer.setAuthUserId(authUserId);
			customer.setCustomerName(customerDto.getCustomerName());
			customer.setEmail(customerDto.getEmail());
			customer.setAddress(customerDto.getAddress());
			customer.setMobileNumber(customerDto.getMobileNumber());
			customer.setRegistrationDate(customerDto.getRegistrationDate());
			
			Customer saveCustomer = customerRepository.save(customer);
			
			CustomerResponseDto responseDto = new CustomerResponseDto();
			
			responseDto.setCustomerId(saveCustomer.getCustomerId());
			responseDto.setCustomerName(saveCustomer.getCustomerName());
			
			return new ResponseStructure<>(HttpStatus.CREATED.value(), "Customer Registered Successfully", responseDto);
		}
		
		throw new AccessDeniedException("Access Denied");
	}

	// get all customers
	public ResponseStructure<List<CustomerResponseDto>> getAllCustomers() {

		List<Customer> customers = customerRepository.findAll();

		List<CustomerResponseDto> responseDto = new ArrayList<CustomerResponseDto>();

		for (Customer customer : customers) {

			CustomerResponseDto response = new CustomerResponseDto();
			response.setCustomerId(customer.getCustomerId());
			response.setCustomerName(customer.getCustomerName());
			responseDto.add(response);
		}

		return new ResponseStructure<>(HttpStatus.OK.value(), "Here All customers", responseDto);
	}

	// get customer by id
	public ResponseStructure<CustomerResponseDto> getCustomerById(int customerId, int authUserId, String userRole) {

		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not exist, Customer ID: " + customerId));

		if ("ADMIN".equalsIgnoreCase(userRole)) {
			CustomerResponseDto responseDto = new CustomerResponseDto();

			responseDto.setCustomerId(customer.getCustomerId());
			responseDto.setCustomerName(customer.getCustomerName());

			return new ResponseStructure<>(HttpStatus.OK.value(), "Here customer details", responseDto);
		}

		if ("CUSTOMER".equalsIgnoreCase(userRole)) {
			Customer validCustomer = customerRepository.findByAuthUserId(authUserId)
					.orElseThrow(() -> new CustomerNotFoundException("Customer not found"));

			if (validCustomer.getCustomerId() != customerId) {
				throw new AccessDeniedException("You are not authorized to access this customer's details");
			}

			CustomerResponseDto responseDto = new CustomerResponseDto();

			responseDto.setCustomerId(validCustomer.getCustomerId());
			responseDto.setCustomerName(validCustomer.getCustomerName());

			return new ResponseStructure<CustomerResponseDto>(HttpStatus.OK.value(), "Here Customer Details",
					responseDto);
		}

		throw new AccessDeniedException("Access Denied");
	}

	// update customer
	public ResponseStructure<CustomerResponseDto> updateCustomer(int customerId, CustomerDto customerDto,
			String userRole, int authUserId) {

		Customer customer = customerRepository.findById(customerId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

		if ("ADMIN".equalsIgnoreCase(userRole)) {
			customer.setCustomerName(customerDto.getCustomerName());
			customer.setEmail(customerDto.getEmail());
			customer.setAddress(customerDto.getAddress());
			customer.setMobileNumber(customerDto.getMobileNumber());
			customer.setRegistrationDate(customerDto.getRegistrationDate());

			Customer saveCustomer = customerRepository.save(customer);

			CustomerResponseDto responseDto = new CustomerResponseDto();

			responseDto.setCustomerId(saveCustomer.getCustomerId());
			responseDto.setCustomerName(saveCustomer.getCustomerName());

			return new ResponseStructure<>(HttpStatus.OK.value(), "Customer Details Updated Successfully", responseDto);
		}

		if ("CUSTOMER".equalsIgnoreCase(userRole)) {
			Customer validCustomer = customerRepository.findByAuthUserId(authUserId)
					.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

			if (validCustomer.getCustomerId() != customerId) {
				throw new AccessDeniedException("Your not Authorized to update customer details");
			}

			customer.setCustomerName(customerDto.getCustomerName());
			customer.setEmail(customerDto.getEmail());
			customer.setAddress(customerDto.getAddress());
			customer.setMobileNumber(customerDto.getMobileNumber());
			customer.setRegistrationDate(customerDto.getRegistrationDate());

			Customer saveCustomer = customerRepository.save(customer);

			CustomerResponseDto responseDto = new CustomerResponseDto();

			responseDto.setCustomerId(saveCustomer.getCustomerId());
			responseDto.setCustomerName(saveCustomer.getCustomerName());

			return new ResponseStructure<>(HttpStatus.OK.value(), "Customer Details Updated Successfully", responseDto);
		}

		throw new AccessDeniedException("Access Denied");
	}

	// Delete Customer
	public ResponseStructure<CustomerResponseDto> deleteCustomer(int customerId, String userRole, int userId) {

		if ("ADMIN".equalsIgnoreCase(userRole)) {

			Customer customer = customerRepository.findById(customerId)
					.orElseThrow(() -> new CustomerNotFoundException("Customer Not Found"));

			CustomerResponseDto responseDto = new CustomerResponseDto();
			responseDto.setCustomerId(customer.getCustomerId());
			responseDto.setCustomerName(customer.getCustomerName());

			customerRepository.delete(customer);

			return new ResponseStructure<>(HttpStatus.OK.value(), "Customer Deleted Successfully", responseDto);
		}

		throw new AccessDeniedException("You are not authorized to delete customers");
	}

	// get authentication user ID
	public ResponseStructure<CustomerResponseDto> getCustomerByAuthUserId(int authUserId) {

		Customer customer = customerRepository.findByAuthUserId(authUserId)
				.orElseThrow(() -> new CustomerNotFoundException("Customer not found for Auth User ID: " + authUserId));

		CustomerResponseDto responseDto = new CustomerResponseDto();

		responseDto.setCustomerId(customer.getCustomerId());
		responseDto.setCustomerName(customer.getCustomerName());

		return new ResponseStructure<>(HttpStatus.OK.value(), "Customer Details Found", responseDto);
	}
}
