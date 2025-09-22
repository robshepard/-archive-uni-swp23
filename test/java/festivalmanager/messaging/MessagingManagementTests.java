package festivalmanager.messaging;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.authmanager.Register;
import jakarta.validation.constraints.Size;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class MessagingManagementTests {

	@Autowired
	MessagingManagement messagingManagement;
	@Autowired
	AuthManagement authManagement;

	List<Role> roleList = new ArrayList<>();
	List<String>  nameList = new ArrayList<>();

	Authentication mockAuth, mockReceiver;
	Message mockMessage, mockSystemMessage;

	@BeforeEach
	void setup(){
		roleList.add(Role.of("MANAGER"));
		roleList.add(Role.of("PLANNING"));
		nameList.add("sta");
		nameList.add("cat");
		mockAuth = authManagement.createAccount(new Register("test", "123"), "manager", 14f, "Test", "Test");
		mockReceiver = authManagement.createAccount(new Register("test2", "123"), "manager", 20f, "Test", "Test");
		mockMessage = messagingManagement.createMessage("test", "Test", roleList, nameList, mockAuth.getId(), 1L);
		mockSystemMessage = messagingManagement.createSystemMessage("test", "test", roleList, 1L);
		mockAuth.setFestivalId(1L);
		mockAuth.setAllMessages(messagingManagement.findAll());
		mockReceiver.setAllMessages(messagingManagement.findAll());
		SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(mockAuth.getUserAccount().getUsername(), mockAuth.getUserAccount().getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_STAFF")));
		securityContext.setAuthentication(authenticationToken);
		SecurityContextHolder.setContext(securityContext);
	}

	@AfterEach
	void cleanup(){
		try{
			roleList.clear();
			nameList.clear();
			mockAuth.getAllMessages().clear();
			mockReceiver.getAllMessages().clear();
			authManagement.deleteAccount(mockAuth.getId());
			authManagement.deleteAccount(mockReceiver.getId());
			messagingManagement.findAll().clear();
		}
		catch (Exception ignore){}
	}

	@Test
	void testDeleteMessage(){
		messagingManagement.deleteMessage(mockMessage.getId().getIdentifier().toString(), mockReceiver);
        assertThat(messagingManagement.deleteMessage(mockMessage.getId().getIdentifier().toString(), mockReceiver)).isTrue();
	}

	@Test
	void testCountUnread(){
		assertEquals(4,messagingManagement.countUnread(mockAuth));
	}
}
