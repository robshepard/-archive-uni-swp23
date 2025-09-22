package festivalmanager.ticketing;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSenderImpl;

import festivalmanager.festivals.FestivalManager;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;


@SpringBootTest
class TicketingEmailTests {

	TicketingEmail ticketingEmail;

	@Mock
	JavaMailSenderImpl mockMailSender;

	@Mock
	FestivalManager mockFestivalManager;

	@BeforeEach
	void setup(){
		MockitoAnnotations.openMocks(this);
		ticketingEmail = new TicketingEmail(mockMailSender, mockFestivalManager);
	}

	@Test
	void testSendEmail() {
		try {
			SimpleMailMessage mockMail = ticketingEmail.getMessage();
			Ticket mockTicket = new Ticket();
			ticketingEmail.sendEmail("test@test", "Test", mockTicket);
			verify(mockMailSender).send(mockMail);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
