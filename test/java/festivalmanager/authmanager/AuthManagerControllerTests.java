package festivalmanager.authmanager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@SpringBootTest
class AuthManagerControllerTests {

	@Autowired
	AuthManagerController controller;
	@Autowired
	AuthManagement authManagement;
	@Autowired
	UserAccountManagement userAccountManagement;
	@Mock
	BindingResult errors;
	@Mock
	RedirectAttributes redirectAttributes;

	Authentication mockAuth;

	@BeforeEach
	void setup(){
		MockitoAnnotations.openMocks(this);
		this.mockAuth = authManagement.createAccount(new Register("Test1", "123"), "staff", 14f, "Test", "Test");
	}

	@AfterEach
	void cleanup(){
		try {
			authManagement.deleteAccount(mockAuth.getId());
			authManagement.deleteAccount(userAccountManagement.findByUsername("Test3").get().getId());
		}
		catch (Exception ignore){}
	}


	@Test
	void testDeniedControllerAccess(){
		assertThrows(AuthenticationException.class, () -> controller.authmanager(new ExtendedModelMap()));
	}


	@Test
	@WithMockUser(roles = "MANAGER")
	void testAuthenticatedControllerInteraction(){
		ExtendedModelMap model = new ExtendedModelMap();

		controller.authmanager(model);

		assertThat(model.get("allAccounts")).isNotNull();
		assertThat(controller.authmanager(model)).isEqualTo("authManager/accountOverview");
	}

	@Test
	@WithMockUser(roles = "MANAGER")
	void testEditAccountView(){
		ExtendedModelMap model = new ExtendedModelMap();

		controller.editAccountView(model, mockAuth.getId());
		assertThat(model.get("allAccounts")).isNotNull();
		assertThat(model.get("editedId")).isNotNull();
		assertThat(model.get("editedUser")).isNotNull();
		assertThat(model.get("authManagement")).isNotNull();
		assertThat(controller.editAccountView(model, mockAuth.getId())).isEqualTo("authManager/editAccount");
	}

	@Test
	@WithMockUser(roles = "MANAGER")
	void testRegistration(){

		assertThat(controller.registration(new Register("Test3", "123"), errors, "staff", 14f,"Test","Test", redirectAttributes))
			.isEqualToIgnoringCase("redirect:/authmanager");
		verify(errors).hasErrors();
		verify(redirectAttributes).addFlashAttribute("success", "Account with the username " +
			String.format("'%s'", "test3")+ " was created successfully!");

		assertThat(controller.registration(new Register("Test3", "123"), errors , "staff", 14f,"Test","Test", redirectAttributes))
			.isEqualToIgnoringCase("redirect:/authmanager");
		verify(redirectAttributes).addFlashAttribute("error", " A user with the username " +
			String.format("'%s'", "test3") + " already exists!");

	}

	@WithMockUser(roles = "MANAGER")
	@Test
	void testEditAccount(){
		ExtendedModelMap model = new ExtendedModelMap();
		assertThat(controller.editAccount(model, mockAuth.getId(),"test2",15f,"Test", "Test", redirectAttributes)).isEqualTo("redirect:/authmanager");
	}

	@WithMockUser(roles = "MANAGER")
	@Test
	void testDeleteAccount(){
		controller.deleteAccount(mockAuth.getId());
		assertThrows(NoSuchElementException.class ,() -> authManagement.readAccount(mockAuth.getId()));
	}

	@Test
	@WithMockUser(roles = "MANAGER" )
	void testAssignFestival(){
		assertThat(controller.assignFestival(1L, mockAuth.getUserAccount().getUsername())).isEqualTo("redirect:/authmanager");
	}
}
