package com.travel.travelPalette;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration;
import org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration;

// 12-03 디비구동 임의로 비활성
@SpringBootApplication(exclude = {
		DataSourceAutoConfiguration.class,
		HibernateJpaAutoConfiguration.class
})
//@SpringBootApplication
public class TravelPaletteApplication {

	public static void main(String[] args) {
		SpringApplication.run(TravelPaletteApplication.class, args);
	}

}
