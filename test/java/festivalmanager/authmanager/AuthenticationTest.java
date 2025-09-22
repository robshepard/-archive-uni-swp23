package festivalmanager.authmanager;

import festivalmanager.messaging.MessagingManagement;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AuthenticationTest {

	@Autowired
	MessagingManagement messagingManagement;
	@Autowired
	AuthManagement authManagement;
	@Autowired
	UserAccountManagement userAccountManagement;

	Authentication mockAuth, sender;



	@WithMockUser(roles = "MANAGER")
	@BeforeEach
	void setup() {
		this.sender = authManagement.createAccount(new Register("TestSender", "123"), "festivalDirector", 14f, "Test", "Test");
		messagingManagement.createMessage("Moin Meister1", "Test1", List.of(Role.of("FESTIVALDIRECTOR")), List.of("sta"), sender.getId(), 1L);
		messagingManagement.createMessage("Moin Meister2", "Test2", List.of(Role.of("FESTIVALDIRECTOR")), List.of("test"), sender.getId(), 1L);
		messagingManagement.createMessage("Moin Meister3", "Test3", List.of(Role.of("STAFF")), List.of("cat"), sender.getId(), 1L);
		this.mockAuth = authManagement.createAccount(new Register("Test", "123"), "staff", 14f, "Test", "Test");
	}

	@AfterEach
	void cleanUp() {
		authManagement.deleteAccount(mockAuth.getId());
		authManagement.deleteAccount(sender.getId());
		messagingManagement.findAll().clear();
	}

	@Test
	void testSetAllMessages() {
		mockAuth.setFestivalId(1L);
		mockAuth.setAllMessages(messagingManagement.findAll());
		assertEquals("Test3", mockAuth.getAllMessages().get(0).getSubject());
		assertNotEquals("Test1", mockAuth.getAllMessages().get(0).getSubject());
		assertEquals(mockAuth.getAllMessages().get(0).getSenderUserId(), sender.getId());
	}

	@Test
	void testSetHours(){
		mockAuth.setFestivalId(1L);
		mockAuth.setHours(10);
		assertEquals(140, mockAuth.getSalary());
	}

	@Test
	void testAddHours(){
		mockAuth.setFestivalId(1L);
		mockAuth.setHours(10);
		mockAuth.addHours(10);
		assertEquals(280, mockAuth.getSalary());
	}
}
