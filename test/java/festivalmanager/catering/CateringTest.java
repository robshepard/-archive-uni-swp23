package festivalmanager.catering;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.messaging.MessagingManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
import java.util.Optional;

@SpringBootTest
class CateringTest {

	private Catering catering;

	@Mock
	private ConsumableRepository consumableRepository;
	@Mock
	private ApplicationEventPublisher eventPublisher;

	@Autowired
	private MessagingManagement messagingManagement;
	@Autowired
	private AuthManagement authManagement;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		catering = new Catering(consumableRepository, eventPublisher, messagingManagement, authManagement);
	}

	@Test
	void testAddNewConsumable() {
		ConsumableKey key = new ConsumableKey("Pizza", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		String response = catering.addNewConsumable("Pizza", 10.0f, 100, "Food", 5.0f, 50, 0L);

		assertEquals("New product added successfully", response);
		verify(consumableRepository).save(any(Consumable.class));
	}

	@Test
	void testAddToCartWithSufficientStock() {
		ConsumableKey key = new ConsumableKey("Pizza", 0L);
		Consumable pizza = new Consumable("Pizza", 10.0f, 100, "Food", 5.0f,50,  0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(pizza));

		String response = catering.addToCart("Pizza", 0L, 10);

		assertEquals("", response);
		verify(consumableRepository).save(any(Consumable.class));
	}

	@Test
	void testRemoveFromCart() {
		ConsumableKey key = new ConsumableKey("Pizza", 0L);
		Consumable pizza = new Consumable("Pizza", 10.0f, 100, "Food", 5.0f,50,  0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(pizza));
		catering.addToCart("Pizza", 0L, 10);

		catering.removeFromCart("Pizza", 0L, 5);

		assertTrue(catering.getCartContents().containsKey(key));
		assertEquals(5, catering.getCartContents().get(key));
	}

	@Test
	void testCalculateTotalPrice() {
		ConsumableKey key = new ConsumableKey("Pizza", 0L);
		Consumable pizza = new Consumable("Pizza", 10.0f, 100, "Food", 5.0f,50,  0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(pizza));
		catering.addToCart("Pizza", 0L, 2);

		float totalPrice = catering.calculateTotalPrice();

		assertEquals(20.0f, totalPrice);
	}
	@Test
	void testAddExistingConsumable() {
		ConsumableKey key = new ConsumableKey("ExistingProduct", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(new Consumable("ExistingProduct", 15.0f, 50, "Drink", 5.0f, 50, 0L)));

		String response = catering.addNewConsumable("ExistingProduct", 15.0f, 50, "Drink", 5.0f, 50, 0L);

		assertEquals("Product 'ExistingProduct' already exists in this festival!", response);
	}

	@Test
	void testGetFoodProducts() {
		Long festivalId = 0L;
		List<Consumable> foodProducts = List.of(new Consumable("Pizza", 10.0f, 100, "Food", 5.0f,50,  festivalId));
		when(consumableRepository.findByTypeAndFestivalId("Food", festivalId)).thenReturn(foodProducts);

		List<Consumable> result = catering.getFoodProducts(festivalId);

		assertEquals(foodProducts, result);
	}

	@Test
	void testGetDrinkProducts() {
		Long festivalId = 0L;
		List<Consumable> drinkProducts = List.of(new Consumable("Coke", 2.0f, 100, "Drink", 5.0f, 50, festivalId));
		when(consumableRepository.findByTypeAndFestivalId("Drink", festivalId)).thenReturn(drinkProducts);

		List<Consumable> result = catering.getDrinkProducts(festivalId);

		assertEquals(drinkProducts, result);
	}

	@Test
	void testProductStockUpdateAfterCartOperations() {
		ConsumableKey key = new ConsumableKey("Product", 0L);
		Consumable product = new Consumable("Product", 20.0f, 100, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(product));

		catering.addToCart("Product", 0L, 10);
		catering.removeFromCart("Product", 0L, 5);

		verify(consumableRepository, times(2)).save(product);
	}

	@Test
	void testCalculateTotalPriceMultipleProducts() {
		ConsumableKey key1 = new ConsumableKey("Product1", 0L);
		ConsumableKey key2 = new ConsumableKey("Product2", 0L);
		when(consumableRepository.findById(key1)).thenReturn(Optional.of(new Consumable("Product1", 10.0f, 100, "Food", 5.0f, 50, 0L)));
		when(consumableRepository.findById(key2)).thenReturn(Optional.of(new Consumable("Product2", 20.0f, 100, "Drink", 5.0f, 50, 0L)));

		catering.addToCart("Product1", 0L, 2); // 20.0 total
		catering.addToCart("Product2", 0L, 1); // 20.0 total

		float totalPrice = catering.calculateTotalPrice();

		assertEquals(40.0f, totalPrice);
	}

	@Test
	void testAddNegativeAmountToCart() {
		ConsumableKey key = new ConsumableKey("Product", 0L);
		Consumable product = new Consumable("Product", 20.0f, 100, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(product));

		assertThrows(IllegalArgumentException.class, () -> catering.addToCart("Product", 0L, -10));
	}

	@Test
	void testRemoveMoreItemsThanInCart() {
		ConsumableKey key = new ConsumableKey("Product", 0L);
		Consumable product = new Consumable("Product", 20.0f, 100, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(product));
		catering.addToCart("Product", 0L, 5);

		assertThrows(IllegalArgumentException.class, () -> catering.removeFromCart("Product", 0L, 10));
	}
	@Test
	void testRemoveMoreItemsThanAvailable() {
		ConsumableKey key = new ConsumableKey("Product", 0L);
		Consumable product = new Consumable("Product", 20.0f, 5, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(product));
		catering.addToCart("Product", 0L, 3);

		Exception exception = assertThrows(IllegalArgumentException.class, () ->
			catering.removeFromCart("Product", 0L, 10));

		assertEquals("Removing more items than in cart", exception.getMessage());
	}

	@Test
	void testDeleteNonExistentConsumable() {
		ConsumableKey key = new ConsumableKey("NonExistentProduct", 100L);
		doNothing().when(consumableRepository).deleteById(key);

		catering.deleteConsumable(key);
		verify(consumableRepository, times(1)).deleteById(key);
	}

	@Test
	void testConfirmOrderWithNonEmptyCart() {
		ConsumableKey key = new ConsumableKey("Product", 1L);
		Consumable product = new Consumable("Product", 20.0f, 100, "Food", 5.0f, 50, 1L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(product));
		catering.addToCart("Product", 1L, 2);

		String result = catering.confirmOrder(1L);

		assertTrue(catering.getCartContents().isEmpty());
		assertEquals("Payment successful", result);
		verify(eventPublisher, times(1)).publishEvent(any(ItemSoldEvent.class));
	}

	@Test
	void testRestockProduct() {
		ConsumableKey key = new ConsumableKey("Water", 0L);
		Consumable water = new Consumable("Water", 1.0f, 100, "Drink", 0.5f, 50, 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(water));

		String result = catering.restockProduct("Water", 0L, 50);

		assertEquals("Restocked product by 50", result);
		assertEquals(150, water.getStock());
		verify(consumableRepository).save(water);
	}

	@Test
	void testRestockProductWithNegativeAmount() {
		String productName = "Water";
		Long festivalId = 0L;

		Exception exception = assertThrows(IllegalArgumentException.class, () ->
			catering.restockProduct(productName, festivalId, -10));

		String expectedMessage = "Invalid restock amount";
		assertEquals(expectedMessage, exception.getMessage());
	}

	@Test
	void testItemSoldEventConstructorAndGetters() {
		String expectedItemName = "Pizza";
		int expectedQuantitySold = 10;
		Long festivalId = 1L;
		ConsumableKey key = new ConsumableKey(expectedItemName, festivalId);

		ItemSoldEvent event = new ItemSoldEvent(key, expectedQuantitySold, festivalId);

		assertEquals(expectedItemName, event.getProductName());
		assertEquals(expectedQuantitySold, event.getQuantitySold());
		assertEquals(festivalId, event.getFestivalId());
	}
	@Test
	void testClearEmptyCart() {
		catering.clearCart();
		assertTrue(catering.getCartContents().isEmpty(), "Clearing an empty cart should not cause issues.");
	}

	@Test
	void testConfirmOrderWithEmptyCart() {
		String response = catering.confirmOrder(0L);
		assertEquals("Cart is empty.", response, "Confirming an order with an empty cart should return the correct message.");
	}

	@Test
	void testRestockNonexistentProduct() {
		ConsumableKey key = new ConsumableKey("Nonexistent", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		String response = catering.restockProduct("Nonexistent", 0L, 10);
		assertEquals("Product not found", response, "Restocking a non-existent product should return 'Product not found'.");
	}

	@Test
	void testDeleteExistingConsumable() {
		ConsumableKey key = new ConsumableKey("ExistingProduct", 0L);
		catering.deleteConsumable(key);
		verify(consumableRepository).deleteById(key);
	}

	@Test
	void testEditNonexistentProduct() {
		ConsumableKey key = new ConsumableKey("Nonexistent", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		String response = catering.editProduct("Nonexistent", 0L, "NewName", 20.0f, 10);
		assertEquals("Original product not found", response, "Editing a non-existent product should return 'Original product not found'.");
	}

	@Test
	void testGetProductStockForNonExistingProduct() {
		ConsumableKey key = new ConsumableKey("Nonexistent", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		int stock = catering.getProductStockForProduct("Nonexistent", 0L);
		assertEquals(0, stock, "Stock for a non-existent product should be 0.");
	}

	@Test
	void testEditProductWithInvalidParameters() {
		ConsumableKey originalKey = new ConsumableKey("Product", 0L);
		Consumable originalProduct = new Consumable("Product", 20.0f, 100, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(originalKey)).thenReturn(Optional.of(originalProduct));

		assertThrows(IllegalArgumentException.class, () ->
				catering.editProduct("Product", 0L, "Product", -20.0f, -10),
			"Editing a product with negative price or stock should throw IllegalArgumentException.");
	}
	@Test
	void testUpdateProductStockForNonExistentProduct() {
		ConsumableKey key = new ConsumableKey("Nonexistent", 0L);
		when(consumableRepository.findById(key)).thenReturn(Optional.empty());

		catering.updateProductStock(key, 50);
		verify(consumableRepository, never()).save(any(Consumable.class));
	}

	@Test
	void testAddToCartWithExactStock() {
		Consumable pizza = new Consumable("Pizza", 10.0f, 5, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(any(ConsumableKey.class))).thenReturn(Optional.of(pizza));

		String response = catering.addToCart("Pizza", 0L, 5);
		assertEquals("", response);
		assertEquals(0, pizza.getStock());
	}

	@Test
	void testAddToCartWithInsufficientStock() {
		Consumable pizza = new Consumable("Pizza", 10.0f, 5, "Food", 5.0f, 50, 0L);
		when(consumableRepository.findById(any(ConsumableKey.class))).thenReturn(Optional.of(pizza));

		String response = catering.addToCart("Pizza", 0L, 10);
		assertEquals("Not enough stock", response);
	}

	@Test
	void testAddToCartWithNegativeQuantity() {
		assertThrows(IllegalArgumentException.class, () ->
				catering.addToCart("Pizza", 0L, -1),
			"Adding a negative amount to the cart should throw IllegalArgumentException.");
	}

	@Test
	void testConfirmOrderWithInsufficientStock() {
		Consumable pizza = new Consumable("Pizza", 10.0f, 5, "Food", 5.0f, 50, 1L);
		when(consumableRepository.findById(any(ConsumableKey.class))).thenReturn(Optional.of(pizza));
		catering.addToCart("Pizza", 1L, 5);

		String result = catering.confirmOrder(1L);
		assertEquals("Payment successful", result);
	}

	@Test
	void testRestockProductWithExcessiveAmount() {
		Consumable water = new Consumable("Water", 1.0f, Integer.MAX_VALUE - 1, "Drink", 0.5f, 50, 0L);
		when(consumableRepository.findById(any(ConsumableKey.class))).thenReturn(Optional.of(water));

		assertThrows(IllegalArgumentException.class, () ->
			catering.restockProduct("Water", 0L, 10));
	}

	@Test
	void testDeleteConsumableWithNullKey() {
		assertThrows(NullPointerException.class, () ->
			catering.deleteConsumable(null));
	}

}

