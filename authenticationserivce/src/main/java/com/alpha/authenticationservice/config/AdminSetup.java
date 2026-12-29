package com.alpha.authenticationservice.config;

import java.time.LocalDateTime;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.alpha.authenticationservice.entity.User;
import com.alpha.authenticationservice.entity.UserRole;
import com.alpha.authenticationservice.entity.UserStatus;
import com.alpha.authenticationservice.repository.AuthenticationserviceRepository;

@Configuration
public class AdminSetup {

	@Bean
	public CommandLineRunner createFirstAdmin(AuthenticationserviceRepository repository,
			PasswordEncoder passwordEncoder) {

		return args -> {

			boolean adminExists = repository.existsByUserRole(UserRole.ADMIN);

			if (!adminExists) {

				User admin = new User();

				admin.setUsername("bankadmin");
				admin.setEmail("admin@bankcore.com");
				admin.setPassword(passwordEncoder.encode("Admin@123"));
				admin.setUserRole(UserRole.ADMIN);
				admin.setUserStatus(UserStatus.ACTIVE);
				admin.setCreatedTime(LocalDateTime.now());

				repository.save(admin);

				System.out.println("First Admin Created Successfully");
			}
		};
	}
}