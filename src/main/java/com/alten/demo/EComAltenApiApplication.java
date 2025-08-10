package com.alten.demo;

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

	@Bean
	CommandLineRunner commandLineRunner (ProductRepository productRepository){

		return args -> {

			productRepository.save(Product.builder()
					.code("P001").name("Produit Test").description("Description du produit").price(19.99)
					.quantity(5).internalReference("REF123").shellId(1L).rating(5).category("Catégorie A").image("image1.png").inventoryStatus(Product.InventoryStatus.INSTOCK)
					.build()
			);
			productRepository.save(Product.builder()
					.code("P002").name("PC1").description("Description du produit").price(1203.99)
					.quantity(130).internalReference("REF123").shellId(2L).rating(5).category("Catégorie B").image("image2.png").inventoryStatus(Product.InventoryStatus.LOWSTOCK)
					.build()
			);
			productRepository.save(Product.builder()
					.code("P003").name("TV").description("Description du produit").price(876.99)
					.quantity(56).internalReference("REF123").shellId(3L).rating(5).category("Catégorie B").image("image3.png").inventoryStatus(Product.InventoryStatus.LOWSTOCK)
					.build()
			);
			productRepository.save(Product.builder()
					.code("P004").name("SMART PHONE").description("Description du produit").price(359.99)
					.quantity(81).internalReference("REF123").shellId(4L).rating(5).category("Catégorie B").image("image4.png").inventoryStatus(Product.InventoryStatus.INSTOCK)
					.build()
			);
			productRepository.save(Product.builder()
					.code("P005").name("PORTE").description("Description du produit").price(19.99)
					.quantity(3).internalReference("REF123").shellId(5L).rating(5).category("Catégorie C").image("image5.png").inventoryStatus(Product.InventoryStatus.OUTOFSTOCK)
					.build()
			);
		};
	}
}
