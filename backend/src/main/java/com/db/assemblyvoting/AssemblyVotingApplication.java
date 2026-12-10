package com.db.assemblyvoting;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class AssemblyVotingApplication {

	public static void main(String[] args) {
		SpringApplication.run(AssemblyVotingApplication.class, args);
	}

}