package com.ai;

import org.springframework.boot.SpringApplication;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ImportResource;

@SpringBootApplication
@ImportResource("classpath:query.xml")
public class ArticleHubApplication {

	public static void main(String[] args) {
		SpringApplication.run(ArticleHubApplication.class, args);
	}

}
