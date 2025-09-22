package festivalmanager.ticketing;



import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.test.context.support.WithMockUser;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.context.WebApplicationContext;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@AutoConfigureMockMvc
class TicketingControllerTests {

	@Autowired
	TicketingController controller;

	@Autowired
	private MockMvc mockMvc;

	@Mock
	JavaMailSenderImpl mockMail;

	@Autowired
	WebApplicationContext webApplicationContext;

	@Autowired
	TicketingManagement ticketingManagement;
	@Mock
	RedirectAttributes redirectAttributes;
	Ticket mockTicket, filler;

	@BeforeEach
	void setup(){
		Long id=1L;
		this.filler = new Ticket("String",id);
		this.mockTicket = ticketingManagement.createTicket(filler,"DAY");
	}

	@Test
	void testDeniedControllerAccess() throws Exception {
		// Perform the request and expect a redirection to the login page.
		mockMvc.perform(get("/ticketing"))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl("http://localhost/login"));
	}


	@Test
	@WithMockUser(roles = {"TICKETSALES", "SECURITY", "FESTIVALDIRECTOR"})
	void testAuthenticatedControllerInteraction()throws Exception {
		mockMvc.perform(get("/ticketing"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("tickets"));
	}

	@Test
	@WithMockUser(roles = "FESTIVALDIRECTOR")
	void testView(){
		ExtendedModelMap extendedModelMap = new ExtendedModelMap();
		controller.ticketing(extendedModelMap);
		assertThat(extendedModelMap.get("tickets")).isNotNull();
	}

	@Test
	@WithMockUser(roles = "FESTIVALDIRECTOR")
	void testCreateTicket(){
		FestivalManager mockFestivalManager = Mockito.mock(FestivalManager.class);
		RedirectAttributes redirectAttributes = new RedirectAttributesModelMap();
		controller.setTicketingEmail(mockMail, mockFestivalManager);
		assertEquals(controller.createTicket(redirectAttributes, "testTicket", "test@test",1L, "DAY"), "redirect:/ticketing");
	}

	@Test
	@WithMockUser(roles = "FESTIVALDIRECTOR")
	void testCheckTicket(){
		Long someLongValue = 1L;
		controller.checkTicket(mockTicket.getTicketID().getTicketNumber(), redirectAttributes, someLongValue);
		assertThat(ticketingManagement.getTicketStatus(mockTicket.getTicketID().getTicketNumber())).isEqualTo("SCANNED");
		redirectAttributes.addFlashAttribute("success", "Ticket exists!");
		controller.checkTicket(mockTicket.getTicketID().getTicketNumber(), redirectAttributes,someLongValue);
		assertThat(ticketingManagement.getTicketStatus(mockTicket.getTicketID().getTicketNumber())).isEqualTo("INACTIVE");
		redirectAttributes.addFlashAttribute("error", "Ticket is now inactive!");
		controller.checkTicket(mockTicket.getTicketID().getTicketNumber(), redirectAttributes,someLongValue);
		redirectAttributes.addFlashAttribute("error", "Ticket does not exist!");

	}
}
