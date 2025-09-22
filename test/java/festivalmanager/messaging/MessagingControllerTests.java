package festivalmanager.messaging;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.authmanager.Register;
import org.apache.catalina.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.test.context.support.*;
import org.springframework.ui.ExtendedModelMap;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class MessagingControllerTests {

	@Autowired
	MessagingController controller;
	@Autowired
	MessagingManagement messagingManagement;
	@Autowired
	AuthManagement authManagement;

	String[] roleArray = new String[]{"FESTIVALDIRECTOR", "STAFF"};
	String names = "cat, sta";

	List<Role> roleList = new ArrayList<>();
	List<String>  nameList = new ArrayList<>();

	Authentication mockAuth;
	Message mockMessage;
	@BeforeEach
	void setup(){
		mockAuth = authManagement.createAccount(new Register("test", "123"), "staff", 14f, "Test", "Test");
		authManagement.assignFestival(1L, mockAuth.getUserAccount().getUsername());
		SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
		UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(mockAuth.getUserAccount().getUsername(), mockAuth.getUserAccount().getPassword(), Collections.singletonList(new SimpleGrantedAuthority("ROLE_MANAGER")));
		securityContext.setAuthentication(authenticationToken);
		SecurityContextHolder.setContext(securityContext);
		roleList.add(Role.of("FESTIVALDIRECTOR"));
		roleList.add(Role.of("STAFF"));
		nameList.add("sta");
		nameList.add("cat");
		mockAuth.setFestivalId(1L);
		mockAuth.setAllMessages(messagingManagement.findAll());
		mockMessage = messagingManagement.createMessage("test", "Test", roleList, nameList, mockAuth.getId(), 0L);
	}

	@AfterEach
	void cleanup(){
		try{
			roleList.clear();
			nameList.clear();
			mockAuth.getAllMessages().clear();
			authManagement.deleteAccount(mockAuth.getId());
			messagingManagement.findAll().clear();
		}
		catch (Exception ignore){}
	}

	@Test
	void testView(){
		ExtendedModelMap model = new ExtendedModelMap();
		controller.messageBoard(model);
		assertThat(model.get("allMessages")).isNotNull();
		assertThat(model.get("authManagement")).isNotNull();
		assertThat(model.get("userAccountManagement")).isNotNull();
		assertThat(model.get("currentUserAuth")).isNotNull();

		assertEquals("messaging", controller.messageBoard(model));
	}

	@Test
	@WithMockUser(roles = "FESTIVALDIRECTOR")
	void testCreateMessage(){
		assertEquals("redirect:/messaging", controller.createMessage(mockAuth.getUserAccount().getUsername(),"test", "Test", roleArray, names, 1L));
	}

	@Test
	@WithMockUser
	void testDeleteMessage(){
		assertEquals("redirect:/messaging", controller.deleteMessage(mockMessage.getId().getIdentifier().toString()));
	}
}
