package com.example.ticketmanager;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EntityScan(basePackages = "com.example.ticketmanager")
@EnableJpaRepositories(basePackages = "com.example.ticketmanager")
@EnableAsync
public class TicketmanagerApplication {

	public static void main(String[] args) {
		SpringApplication.run(TicketmanagerApplication.class, args);
	}

}
