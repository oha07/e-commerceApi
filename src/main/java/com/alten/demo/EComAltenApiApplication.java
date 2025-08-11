package com.alten.demo;

import com.alten.demo.entities.InventoryStatus;
import com.alten.demo.entities.Product;
import com.alten.demo.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class EComAltenApiApplication {

	public static void main(String[] args) {
		SpringApplication.run(EComAltenApiApplication.class, args);
	}
}
