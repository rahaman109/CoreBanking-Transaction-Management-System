package com.alpha.authenticationservice.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.alpha.authenticationservice.entity.User;
import com.alpha.authenticationservice.entity.UserRole;

@Repository
public interface AuthenticationserviceRepository extends JpaRepository<User, Integer> {

	Optional<User> findByEmail(String email);
	boolean existsByEmail(String email);
	boolean existsByUserRole(UserRole admin);
}
