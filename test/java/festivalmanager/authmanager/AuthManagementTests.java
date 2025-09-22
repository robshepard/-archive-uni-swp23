package festivalmanager.authmanager;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.salespointframework.useraccount.Role;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class AuthManagementTests {

	@Autowired
	AuthManagement authManagement;

	Authentication mockAuth;

	@BeforeEach
	void setup() {
		this.mockAuth = authManagement.createAccount(new Register("Test", "123"), "staff", 14f, "Test", "Test");
	}

	@AfterEach
	void cleanUp() {
		try {
			authManagement.deleteAccount(mockAuth.getId());
		} catch (NoSuchElementException ignored) {
		}
	}

	@Test
	void testAccountCreation() {
		assertThat(authManagement.readAccount(mockAuth.getId())).isIn(authManagement.findAll());
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getUsername()).isEqualToIgnoringCase("Test");
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().hasRole(Role.of("STAFF"))).isTrue();
		assertThat(authManagement.readAccount(mockAuth.getId()).getRate()).isEqualTo(14f);
		assertThat(authManagement.readAccount(mockAuth.getId()).getHours()).isZero();
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getFirstname()).isEqualTo("Test");
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getLastname()).isEqualTo("Test");
	}

	@Test
	void testAccountDeletion() {
		authManagement.deleteAccount(mockAuth.getId());
		assertThrows(NoSuchElementException.class, () -> authManagement.readAccount(mockAuth.getId()));
	}

	@Test
	void testAccountEditing() {
		authManagement.editAccount(mockAuth.getId(), "Test1", 15f, "Test2", "Test2");
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getUsername()).isEqualToIgnoringCase("Test1");
		assertThat(authManagement.readAccount(mockAuth.getId()).getRate()).isEqualTo(15f);
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getFirstname()).isEqualTo("Test2");
		assertThat(authManagement.readAccount(mockAuth.getId()).getUserAccount().getLastname()).isEqualTo("Test2");
	}

	@Test
	void testRoleAssignment() {
		assertThat(authManagement.roleAssignment("staff")).isEqualTo(authManagement.getRoles()[5]);
		assertThat(authManagement.roleAssignment("catering")).isEqualTo(authManagement.getRoles()[1]);
		assertThat(authManagement.roleAssignment("security")).isEqualTo(authManagement.getRoles()[2]);
		assertThat(authManagement.roleAssignment("planning")).isEqualTo(authManagement.getRoles()[3]);
		assertThat(authManagement.roleAssignment("ticketSales")).isEqualTo(authManagement.getRoles()[4]);
		assertThat(authManagement.roleAssignment("festivalDirector")).isEqualTo(authManagement.getRoles()[0]);
		assertThrows(IllegalStateException.class, () -> authManagement.roleAssignment("falseRole"));
	}

	@Test
	void testNameCheck(){
		assertThat(authManagement.nameCheck("test")).isFalse();
		assertThat(authManagement.nameCheck("ttest")).isTrue();
	}
}