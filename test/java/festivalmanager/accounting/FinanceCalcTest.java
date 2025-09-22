package festivalmanager.accounting;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.catering.Consumable;
import festivalmanager.catering.ConsumableKey;
import festivalmanager.catering.ConsumableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class FinanceCalcTest {

	@Mock
	private AuthManagement authManagement;
	@Mock
	private ConsumableRepository consumableRepository;
	@Mock
	private TransactionRecordRepository transactionRecordRepository;
	@InjectMocks
	private FinanceCalc financeCalc;
	private


	@BeforeEach
	void setUp() {
		financeCalc = new FinanceCalc(consumableRepository, authManagement, transactionRecordRepository);
	}

	@Test
	void testGetHourlyWageForExistingUser() {
		String userName = "existingUser";
		float expectedRate = 15.0f;

		Authentication mockAuth = mock(Authentication.class);
		when(mockAuth.getRate()).thenReturn(expectedRate);
		when(authManagement.findAuthenticationByUserName(userName)).thenReturn(mockAuth);

		double wage = financeCalc.getHourlyWage(userName);

		assertEquals(expectedRate, wage);
	}

	@Test
	void testGetHourlyWageForNonExistingUser() {
		String userName = "nonExistingUser";
		when(authManagement.findAuthenticationByUserName(userName)).thenReturn(null);

		double wage = financeCalc.getHourlyWage(userName);

		assertEquals(0, wage);
	}

	@Test
	void testCalculateWageForSpecificRole() {
		String role = "manager";
		LocalDateTime start = LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES);
		LocalDateTime end = LocalDateTime.now().plusHours(5).truncatedTo(ChronoUnit.MINUTES);
		float hourlyRate = 20.0f;
		float minuteRate = hourlyRate/60;

		Authentication mockAuth = mock(Authentication.class);
		when(mockAuth.getRate()).thenReturn(hourlyRate);
		when(authManagement.findAuthenticationByUserName(role)).thenReturn(mockAuth);

		double calculatedWage = financeCalc.calculateWage(role, start, end);

		assertEquals(Duration.between(start, end).toMinutes() * minuteRate, calculatedWage);
	}

	@Test
	void testCalculateItemDetails_ItemFound() {
		String itemName = "Coke";
		int quantity = 5;
		Long festivalId = 1L;
		float sellingPrice = 2.0f;
		float buyingPrice = 1.0f;
		float totalProfit = (sellingPrice - buyingPrice) * quantity;

		ConsumableKey key = new ConsumableKey(itemName, festivalId);
		Consumable mockConsumable = mock(Consumable.class);
		when(mockConsumable.getPrice()).thenReturn(sellingPrice);
		when(mockConsumable.getBuyingPrice()).thenReturn(buyingPrice);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(mockConsumable));

		Map<String, Object> result = financeCalc.calculateItemDetails(itemName, quantity, festivalId);

		assertEquals(quantity, result.get("quantitySold"));
		assertEquals(buyingPrice, result.get("buyingPrice"));
		assertEquals(sellingPrice, result.get("sellingPrice"));
		assertEquals(totalProfit, result.get("totalProfit"));
	}

	@Test
	void testCalculateItemDetails_ItemNotFound() {
		String itemName = "NonExistentItem";
		int quantity = 5;
		Long festivalId = 1L;

		ConsumableKey key = new ConsumableKey(itemName, festivalId);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		Map<String, Object> result = financeCalc.calculateItemDetails(itemName, quantity, festivalId);

		assertTrue(result.containsKey("error"));
		assertEquals("Item not found: " + itemName, result.get("error"));
	}
}
