package com.oibsip.library.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("library")
public record LibraryProperties(int loanDays, int maxLoans, int finePerDay, String adminEmail, String adminPassword) {}
