package com.vam.genai.login.auth;

import com.vam.genai.login.auth.model.Role;
import com.vam.genai.login.auth.model.User;
import com.vam.genai.login.auth.repository.RoleRepository;
import com.vam.genai.login.auth.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Set;

@SpringBootApplication
public class GenericExceptionHandlerApplication {

	public static void main(String[] args) {
		SpringApplication.run(GenericExceptionHandlerApplication.class, args);
	}

	@Bean
	CommandLineRunner init(RoleRepository roleRepo, UserRepository userRepo, PasswordEncoder encoder) {
		return args -> {
			System.out.println("Initializing users and roles...");
			
			Role adminRole = roleRepo.findByName("ROLE_ADMIN").orElseGet(() -> {
				System.out.println("Creating ROLE_ADMIN");
				return roleRepo.save(Role.builder().name("ROLE_ADMIN").build());
			});
			Role userRole = roleRepo.findByName("ROLE_USER").orElseGet(() -> {
				System.out.println("Creating ROLE_USER");
				return roleRepo.save(Role.builder().name("ROLE_USER").build());
			});
			
			if (!userRepo.existsByUsername("admin")) {
				User admin = User.builder()
					.username("admin")
					.password(encoder.encode("admin123"))
					.roles(Set.of(adminRole))
					.build();
				userRepo.save(admin);
				System.out.println("Created user: admin");
			}
			
			if (!userRepo.existsByUsername("user1")) {
				User user1 = User.builder()
					.username("user1")
					.password(encoder.encode("password1"))
					.roles(Set.of(userRole))
					.build();
				userRepo.save(user1);
				System.out.println("Created user: user1");
			}
			
			if (!userRepo.existsByUsername("user2")) {
				User user2 = User.builder()
					.username("user2")
					.password(encoder.encode("password2"))
					.roles(Set.of(userRole))
					.build();
				userRepo.save(user2);
				System.out.println("Created user: user2");
			}
			
			if (!userRepo.existsByUsername("user3")) {
				User user3 = User.builder()
					.username("user3")
					.password(encoder.encode("password3"))
					.roles(Set.of(adminRole, userRole))
					.build();
				userRepo.save(user3);
				System.out.println("Created user: user3");
			}
			
			System.out.println("Total users in database: " + userRepo.count());
		};
	}

}
