package festivalmanager.ticketing;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class TicketingManagementTests {

	@Autowired
	TicketingManagement ticketingManagement;

	Ticket mockTicket, mockTicket2;
	@BeforeEach
	void setup(){
		mockTicket = new Ticket("Test", 1L);
		mockTicket = ticketingManagement.createTicket(mockTicket, "DAY");
		mockTicket2 = ticketingManagement.createTicket(mockTicket, "WEEKEND");
	}


	@Test
	void testTicketCreation(){
		for (Ticket ticket: ticketingManagement.findAll()){
			if(ticket.getTicketID().equals(mockTicket.getTicketID())){
				assertThat(mockTicket).isIn(ticketingManagement.findAll());
				assertEquals("DAY", mockTicket.getTicketType());
			}
			if(ticket.getTicketID().equals(mockTicket2.getTicketID())){
				assertEquals("WEEKEND", mockTicket2.getTicketType());
			}
		}
        assertEquals(mockTicket.getCustomerName(), mockTicket2.getCustomerName());
	}

	@Test
	void testTicketValidation(){
		assertThat(ticketingManagement.getTicketStatus(mockTicket.getTicketID().getTicketNumber())).isEqualTo("ACTIVE");
		ticketingManagement.updateTicketStatus(mockTicket.getTicketID().getTicketNumber(), "SCANNED");
		assertThat(ticketingManagement.getTicketStatus(mockTicket.getTicketID().getTicketNumber())).isEqualTo("SCANNED");
		ticketingManagement.updateTicketStatus(mockTicket.getTicketID().getTicketNumber(), "INVALID");
		assertThat(ticketingManagement.getTicketStatus(mockTicket.getTicketID().getTicketNumber())).isEqualTo("INVALID");
	}
}
