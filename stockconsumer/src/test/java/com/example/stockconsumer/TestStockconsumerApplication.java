package com.example.stockconsumer;

import org.springframework.boot.SpringApplication;

public class TestStockconsumerApplication {

	public static void main(String[] args) {
		SpringApplication.from(StockconsumerApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
