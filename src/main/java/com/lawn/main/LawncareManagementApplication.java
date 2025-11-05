package com.lawn.main;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;

@SpringBootApplication()
public class LawncareManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(LawncareManagementApplication.class, args);
	}

}
