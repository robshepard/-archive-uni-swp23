/*
 * Copyright 2014-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package festivalmanager;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.authmanager.AuthenticationRepository;
import festivalmanager.authmanager.Register;
import festivalmanager.catering.Consumable;
import festivalmanager.catering.ConsumableRepository;
import festivalmanager.festivalimage.FestivalImageManager;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.artists.ArtistManager;
import festivalmanager.messaging.MessagingManagement;
import festivalmanager.ticketing.Ticket;
import festivalmanager.ticketing.TicketingManagement;
import org.salespointframework.EnableSalespoint;
import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer.FrameOptionsConfig;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;


/**
 * The main application class.
 */
@SpringBootApplication
@EnableSalespoint
@EnableAutoConfiguration
public class Application {

	/**
	 * The main application method
	 * 
	 * @param args application arguments
	 */
	public static void main(String[] args) {
		SpringApplication.run(Application.class, args);
	}

	
	/** 
	 * @param consumableRepository
	 * @param authenticationRepository
	 * @param userAccountManagement
	 * @param authManagement
	 * @param ticketingManagement
	 * @param artistManager
	 * @param messagingManagement
	 * @param festivalManager
	 * @param festivalImageManager
	 * @return CommandLineRunner
	 */
	@Bean
	public CommandLineRunner demo(ConsumableRepository consumableRepository,
								  AuthenticationRepository authenticationRepository,
								  UserAccountManagement userAccountManagement,
								  AuthManagement authManagement,
								  TicketingManagement ticketingManagement,
								  ArtistManager artistManager,
								  MessagingManagement messagingManagement,
								  FestivalManager festivalManager,
								  FestivalImageManager festivalImageManager) {
		return (args) -> {
			festivalManager.createFestival(
				"Electric Love 2024", LocalDateTime.now().plusDays(5).truncatedTo(ChronoUnit.MINUTES),
				LocalDateTime.now().plusDays(7).truncatedTo(ChronoUnit.MINUTES));
			festivalManager.createFestival(
				"Dark Lord Techno: Crutiatus Edition",
				LocalDateTime.now().withHour(23).withMinute(0).truncatedTo(ChronoUnit.MINUTES),
				LocalDateTime.now().plusDays(1).withHour(4).withMinute(30).truncatedTo(ChronoUnit.MINUTES));

			consumableRepository.save(new Consumable("Apple",
				5, 200, "Food",2,50, 1L));
			consumableRepository.save(new Consumable("Banana",
				4, 150, "Food", 1.5f, 60, 2L));
			consumableRepository.save(new Consumable("Orange juice",
				10, 250, "Drink", 5, 30, 1L));
			consumableRepository.save(new Consumable("Apple juice",
				10, 250, "Drink", 6, 20, 2L));
			authManagement.createAccount(new Register("fes" ,"123"),
				"festivalDirector", 17f, "Johan", "Mustermann");
			authManagement.createAccount(new Register("sta" ,"123"),
				"staff", 14f, "Max", "Mustermann");
			authManagement.createAccount(new Register("cat" ,"123"),
				"catering", 15f, "Erika", "Mustermann");
			authManagement.createAccount(new Register("sec" ,"123"),
				"security", 15f,"Bernhard", "Mustermann");
			authManagement.createAccount(new Register("tic", "123"),
				"ticketSales", 15f, "Lisa", "Mustermann");
			authManagement.createAccount(new Register("pla" ,"123"),
				"planning", 16f ,"Manuel", "Mustermann");
			authManagement.createAccount(new Register("man" ,"123"),
				"manager", 20f, "Manfred", "Mustermann");
			ticketingManagement.createTicket((new Ticket("Adrian",
				festivalManager.festivalIdbyName("Electric Love 2024"))),"DAY");
			ticketingManagement.createTicket((new Ticket("Igor",
				festivalManager.festivalIdbyName("Dark Lord Techno: Crutiatus Edition"))),"DAY");
			artistManager.createArtist("Test-Act", 200.00);
			artistManager.createArtist("Johnny Test", 2.50);
			artistManager.createArtist("No Smile only Compile", 250.50);
			artistManager.createArtist("Testing not Resting", 260.00);
			artistManager.createArtist("80 Gold Plus", 450.00);
			festivalImageManager.init();
		};
	}

	@Configuration
	static class WebSecurityConfiguration {

		@Bean
		SecurityFilterChain festivalmanagerSecurity(HttpSecurity http) throws Exception {

			return http
					.headers(headers -> headers.frameOptions(FrameOptionsConfig::sameOrigin))
					.csrf(csrf -> csrf.disable())
					.formLogin(login -> login.loginProcessingUrl("/login"))
					.logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/"))
					.build();
		}
	}
}
