package com.alpha.customerservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.customerservice.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Integer> {

	// for registration
	boolean existsByEmail(String email);
	boolean  existsByMobileNumber(String mobileNumber);
	boolean existsByauthUserId(int authUserId);
	
	// for update customer
    boolean existsByEmailAndCustomerIdNot(String email, int customerId);
    boolean existsByMobileNumberAndCustomerIdNot(String mobileNumber, int customerId);
    
    // for authentication where user to customer 
    Optional<Customer> findByAuthUserId(int authUserId);
}
