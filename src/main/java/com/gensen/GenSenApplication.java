package com.gensen;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class GenSenApplication {
	public static void main(String[] args) {
		SpringApplication.run(GenSenApplication.class, args);
		System.out.println("🔐 GenSen iniciado com sucesso!");
		System.out.println("📱 Acesse: http://localhost:8080");
	}
}
