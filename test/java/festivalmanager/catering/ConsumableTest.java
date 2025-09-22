package festivalmanager.catering;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConsumableTest {

	private Consumable consumable;


	@BeforeEach
	void setUp() {
		consumable = new Consumable("TestProduct", 10.0f, 100, "Food", 5.0f, 50, 0L);
	}

	@Test
	void testGettersAndSetters() {
		consumable.setId(1L);
		assertEquals(1L, consumable.getId());

		consumable.setName("NewName");
		assertEquals("NewName", consumable.getName());

		consumable.setPrice(20.0f);
		assertEquals(20.0f, consumable.getPrice());

		consumable.setStock(50);
		assertEquals(50, consumable.getStock());

		consumable.setType("Drink");
		assertEquals("Drink", consumable.getType());

		consumable.setBuyingPrice(3.0f);
		assertEquals(3.0f, consumable.getBuyingPrice());
	}
	@Test
	void testNameSetterAndGetter() {
		String expectedName = "NewProductName";
		consumable.setName(expectedName);
		assertEquals(expectedName, consumable.getName(), "The setName method should correctly set the name.");
	}

	@Test
	void testPriceSetterAndGetter() {
		float expectedPrice = 15.0f;
		consumable.setPrice(expectedPrice);
		assertEquals(expectedPrice, consumable.getPrice(), "The setPrice method should correctly set the price.");
	}

	@Test
	void testStockSetterAndGetter() {
		int expectedStock = 80;
		consumable.setStock(expectedStock);
		assertEquals(expectedStock, consumable.getStock(), "The setStock method should correctly set the stock.");
	}

	@Test
	void testTypeSetterAndGetter() {
		String expectedType = "Drink";
		consumable.setType(expectedType);
		assertEquals(expectedType, consumable.getType(), "The setType method should correctly set the type.");
	}

	@Test
	void testBuyingPriceSetterAndGetter() {
		float expectedBuyingPrice = 4.5f;
		consumable.setBuyingPrice(expectedBuyingPrice);
		assertEquals(expectedBuyingPrice, consumable.getBuyingPrice(), "The setBuyingPrice method should correctly set the buying price.");
	}

	@Test
	void testFestivalIdSetterAndGetter() {
		Long expectedFestivalId = 123L;
		consumable.setFestivalId(expectedFestivalId);
		assertEquals(expectedFestivalId, consumable.getFestivalId(), "The setFestivalId method should correctly set the festivalId.");
	}

	@Test
	void testMinStockSetterAndGetter() {
		int expectedMinStock = 30;
		consumable.setMinStock(expectedMinStock);
		assertEquals(expectedMinStock, consumable.getMinStock(), "The setMinStock method should correctly set the minimum stock.");
	}

	@Test
	void testIdSetterAndGetter() {
		Long expectedId = 5L;
		consumable.setId(expectedId);
		assertEquals(expectedId, consumable.getId(), "The setId method should correctly set the ID.");
	}
}