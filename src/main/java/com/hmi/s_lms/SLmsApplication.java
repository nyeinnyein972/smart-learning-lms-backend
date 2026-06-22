package com.hmi.s_lms;

import org.springframework.boot.SpringApplication;

import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = "com.hmi.s_lms")
public class SLmsApplication {

	public static void main(String[] args) {
		SpringApplication.run(SLmsApplication.class, args);
	}

}
