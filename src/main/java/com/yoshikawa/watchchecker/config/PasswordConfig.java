package com.yoshikawa.watchchecker.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Configuration
public class PasswordConfig {
	@Bean
	public BCryptPasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

}


//BCeypt生成のためのコード//
//@Bean 
//	public BCryptPasswordEncoder passwordEncoder() {
//		BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
//		System.out.println("BCrypt = " + encoder.encode("1234"));
//		return encoder;
//	}