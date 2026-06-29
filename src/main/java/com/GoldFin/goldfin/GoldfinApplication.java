package com.GoldFin.goldfin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * GoldFin ERP - Gold Shop Management & Gold Loan Management System.
 * Entry point of the Spring Boot application.
 */
@SpringBootApplication
@EnableJpaAuditing
@EnableScheduling
@EnableCaching
public class GoldfinApplication {

	public static void main(String[] args) {
		SpringApplication.run(GoldfinApplication.class, args);
	}

}
