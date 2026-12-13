package com.horacio.projects.airBnbApp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

//Springboot aplication 

@SpringBootApplication
@EnableScheduling
public class AirBnbAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(AirBnbAppApplication.class, args);
	}

}
//CREATE USER airbnb_user WITH PASSWORD 'mi_secreta_contra';
