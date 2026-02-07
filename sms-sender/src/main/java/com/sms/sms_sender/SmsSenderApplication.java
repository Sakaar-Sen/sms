package com.sms.sms_sender;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.sms.sms_sender.repository.BlocklistRepository;

@SpringBootApplication
public class SmsSenderApplication {
	public static void main(String[] args) {
		SpringApplication.run(SmsSenderApplication.class, args);
	}

	@Bean
	CommandLineRunner initBlocklist(BlocklistRepository blocklistRepository) {
		return args -> {
			String testPhoneNumber = "123";
			blocklistRepository.addToBlocklist(testPhoneNumber);
			System.out.println("Added " + testPhoneNumber + " to blocklist");
		};
	}
}
