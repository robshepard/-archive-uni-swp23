package festivalmanager.catering;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

import java.util.*;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class CateringControllerTest {

	private MockMvc mockMvc;

	@Mock
	private Catering catering;

	@Mock
	private ConsumableRepository consumableRepository;

	@InjectMocks
	private CateringController cateringController;

	@BeforeEach
	public void setup() {
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setPrefix("/WEB-INF/jsp/view/");
		viewResolver.setSuffix(".jsp");

		mockMvc = MockMvcBuilders.standaloneSetup(cateringController)
			.setViewResolvers(viewResolver)
			.build();
	}

	@Test
	public void testShowCateringPage() throws Exception {
		Long activeFestivalId = 0L;
		List<Consumable> foodProducts = List.of(new Consumable("Pizza", 10.0f, 20, "Food", 5.0f,50,  activeFestivalId));
		List<Consumable> drinkProducts = List.of(new Consumable("Coke", 2.0f, 50, "Drink", 5.0f,50,  activeFestivalId));
		Map<ConsumableKey, Integer> cartContents = new HashMap<>();
		cartContents.put(new ConsumableKey("Pizza", activeFestivalId), 2);
		cartContents.put(new ConsumableKey("Coke", activeFestivalId), 3);

		when(catering.getCartContents()).thenReturn(cartContents);
		when(catering.calculateTotalPrice()).thenReturn(20.0f);
		when(catering.getProductStock(activeFestivalId)).thenReturn(Map.of(
			new ConsumableKey("Pizza", activeFestivalId), 18,
			new ConsumableKey("Coke", activeFestivalId), 47));
		when(catering.getFoodProducts(activeFestivalId)).thenReturn(foodProducts);
		when(catering.getDrinkProducts(activeFestivalId)).thenReturn(drinkProducts);

		mockMvc.perform(get("/catering").sessionAttr("activeFestivalId", activeFestivalId))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("products", "cartContents", "totalPrice", "productStock", "foodProducts", "drinkProducts"))
			.andExpect(view().name("catering"));
	}
	@Test
	public void testAddToCart() throws Exception {
		Long festivalId = 1L; // Example festival ID
		String productName = "Pizza";
		int amount = 1;

		// Mocking the behavior to return a positive stock
		when(catering.getProductStockForProduct(productName, festivalId)).thenReturn(10); // Assume 10 items in stock

		when(catering.addToCart(productName, festivalId, amount)).thenReturn("Item added");

		mockMvc.perform(post("/addToCart")
				.param("productName", productName)
				.param("festivalId", String.valueOf(festivalId))
				.param("amount", String.valueOf(amount)))
			.andExpect(status().is3xxRedirection()) // Expecting redirection
			.andExpect(redirectedUrl("/catering"));

		// Verify that getProductStockForProduct and addToCart methods are called
		verify(catering).getProductStockForProduct(productName, festivalId);
		verify(catering).addToCart(productName, festivalId, amount);
	}



	@Test
	public void testRemoveFromCart() throws Exception {
		Long festivalId = 1L; // Example festival ID or fetch from the session if necessary

		mockMvc.perform(post("/removeFromCart")
				.param("productName", "Pizza")
				.param("festivalId", String.valueOf(festivalId))
				.param("amount", "1"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));

		verify(catering, times(1)).removeFromCart("Pizza", festivalId, 1);
	}



	@Test
	public void testConfirmOrder() throws Exception {
		// Arrange
		Long festivalId = 5L; // Example festival ID
		String expectedMessage = "Your order has been confirmed!";
		when(catering.confirmOrder(festivalId)).thenReturn(expectedMessage);

		mockMvc.perform(post("/confirmOrder")
				.sessionAttr("activeFestivalId", festivalId)) // Mock session attribute
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("confirmationMessage", expectedMessage));

		verify(catering, times(1)).confirmOrder(festivalId);
	}



	@Test
	public void testAddNewConsumable() throws Exception {
		Long festivalId = 1L; // Example festival ID
		String expectedResponse = "New product added successfully";
		when(catering.addNewConsumable("New Item", 10.50f, 100, "Food", 5.0f,50,  festivalId))
			.thenReturn(expectedResponse);

		mockMvc.perform(post("/addNewConsumable")
				.param("name", "New Item")
				.param("price", "10.50")
				.param("stock", "100")
				.param("type", "Food")
				.param("buyingPrice", "5.0")
				.param("minStock", "50")
				.sessionAttr("activeFestivalId", festivalId)) // Mock session attribute
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));

		verify(catering, times(1)).addNewConsumable("New Item", 10.50f, 100, "Food", 5.0f,50,  festivalId);
	}

	@Test
	public void testDeleteConsumable() throws Exception {
		Long festivalId = 0L;
		String productName = "Product";
		ConsumableKey key = new ConsumableKey(productName, festivalId);

		mockMvc.perform(post("/deleteConsumable/{name}/{festivalId}", productName, festivalId))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));

		verify(consumableRepository, times(1)).deleteById(key);
	}


	@Test
	public void testAddToCartProductNotFound() throws Exception {
		Long festivalId = 1L; // Example festival ID

		// Mocking the behavior when a non-existent or out of stock product is added
		when(catering.getProductStockForProduct(eq("Unknown"), eq(festivalId))).thenReturn(0);

		mockMvc.perform(post("/addToCart")
				.param("productName", "Unknown")
				.param("festivalId", String.valueOf(festivalId))
				.param("amount", "1"))
			.andExpect(status().is3xxRedirection()) // Expecting redirection
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("errorMessage", "Product out of stock"));

		// Verify that getProductStockForProduct is called and addToCart is not called
		verify(catering).getProductStockForProduct(eq("Unknown"), eq(festivalId));
		verify(catering, never()).addToCart(eq("Unknown"), eq(festivalId), anyInt());
	}





	@Test
	public void testRemoveFromCartProductNotFound() throws Exception {
		Long festivalId = 1L; // Example festival ID

		doThrow(new IllegalArgumentException("Product not found")).when(catering)
			.removeFromCart("Unknown", festivalId, 1);

		mockMvc.perform(post("/removeFromCart")
				.param("productName", "Unknown")
				.param("festivalId", String.valueOf(festivalId))
				.param("amount", "1"))
			.andExpect(status().is3xxRedirection()) // Expecting redirection
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("errorMessage", "Product not found"));

		verify(catering, times(1)).removeFromCart("Unknown", festivalId, 1);
	}


	@Test
	public void testAddNewConsumableWithInvalidData() throws Exception {
		Long festivalId = 1L;

		mockMvc.perform(post("/addNewConsumable")
				.param("name", "")
				.param("price", "-10.0")
				.param("stock", "-1")
				.param("type", "Unknown")
				.param("buyingPrice", "-5.0")
				.param("minStock", "-50")
				.sessionAttr("activeFestivalId", festivalId))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("message", "Price, stock, buying price, and minimum stock cannot be negative"));

		// Verify that addNewConsumable was never called
		verify(catering, never()).addNewConsumable(anyString(), anyFloat(), anyInt(), anyString(), anyFloat(), anyInt(), anyLong());
	}


	@Test
	public void testRestockProduct() throws Exception {
		Long festivalId = 1L; // Example festival ID
		String productName = "Water";
		int additionalStock = 10;
		String responseMessage = "Restocked Water by 10";

		when(catering.restockProduct(productName, festivalId, additionalStock)).thenReturn(responseMessage);

		mockMvc.perform(post("/restockProduct")
				.param("productName", productName)
				.param("festivalId", String.valueOf(festivalId))
				.param("additionalStock", String.valueOf(additionalStock)))
			.andExpect(status().is3xxRedirection()) // Expecting redirection
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("restockMessage", responseMessage));

		verify(catering, times(1)).restockProduct(productName, festivalId, additionalStock);
	}


	@Test
	public void testRestockProductWithInvalidAmount() throws Exception {
		Long festivalId = 1L; // Example festival ID

		mockMvc.perform(post("/restockProduct")
				.param("productName", "Water")
				.param("festivalId", String.valueOf(festivalId))
				.param("additionalStock", "-10"))
			.andExpect(status().is3xxRedirection()) // Expecting redirection due to the controller's design
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("errorMessage", "Invalid restock amount for Water"));

		verify(catering, never()).restockProduct(eq("Water"), eq(festivalId), anyInt());
	}
	@Test
	public void testShowCateringPageNoActiveFestival() throws Exception {
		mockMvc.perform(get("/catering"))
			.andExpect(status().isOk())
			.andExpect(view().name("catering"));
		// Additional assertions can be added here if needed
	}

	@Test
	public void testConfirmOrderNoActiveFestival() throws Exception {
		mockMvc.perform(post("/confirmOrder"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("errorMessage", "No active festival selected."));
	}

	@Test
	public void testEditProductWithNullParameters() throws Exception {
		String originalName = "Product";
		Long festivalId = 1L;

		mockMvc.perform(post("/editProduct")
				.param("originalName", originalName)
				.param("festivalId", festivalId.toString()))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testAddToCartWithNegativeAmount() throws Exception {
		mockMvc.perform(post("/addToCart")
				.param("productName", "Pizza")
				.param("festivalId", "1")
				.param("amount", "-1"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testConfirmOrderWithEmptyCart() throws Exception {
		when(catering.confirmOrder(anyLong())).thenReturn("Cart is empty.");

		mockMvc.perform(post("/confirmOrder").sessionAttr("activeFestivalId", 1L))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("errorMessage", "Cart is empty."));
	}
	@Test
	public void testEditProductSuccess() throws Exception {
		mockMvc.perform(post("/editProduct")
				.param("originalName", "Coke")
				.param("festivalId", "1")
				.param("editedProductName", "Diet Coke")
				.param("editedProductPrice", "2.5"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testDeleteConsumableSuccess() throws Exception {
		mockMvc.perform(post("/deleteConsumable/Coke/1"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("successMessage", "Item deleted successfully"));
	}
	@Test
	public void testUpdateSelectedFestival() throws Exception {
		mockMvc.perform(post("/catering/setActiveFestival")
				.param("newSelectedFestivalId", "2"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testRestockProductSuccess() throws Exception {
		mockMvc.perform(post("/restockProduct")
				.param("productName", "Coke")
				.param("festivalId", "1")
				.param("additionalStock", "50"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testEditProductUnchangedName() throws Exception {
		mockMvc.perform(post("/editProduct")
				.param("originalName", "Coke")
				.param("festivalId", "1")
				.param("editedProductName", "Coke") // Same name
				.param("editedProductPrice", "2.5"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));
	}
	@Test
	public void testEditProductAllFieldsWithNewName() throws Exception {
		// Setup mock for original product
		Consumable originalConsumable = new Consumable("Coke", 2.0f, 50, "Drink", 1.0f, 10, 1L);
		ConsumableKey originalKey = new ConsumableKey("Coke", 1L);
		when(consumableRepository.findById(originalKey)).thenReturn(Optional.of(originalConsumable));

		// Ensure no product exists with the new name
		ConsumableKey newKey = new ConsumableKey("Diet Coke", 1L);
		when(consumableRepository.findById(newKey)).thenReturn(Optional.empty());

		mockMvc.perform(post("/editProduct")
				.param("originalName", "Coke")
				.param("festivalId", "1")
				.param("editedProductName", "Diet Coke")
				.param("editedProductPrice", "2.5")
				.param("editedMinStock", "15")
				.param("editedBuyingPrice", "1.5"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"))
			.andExpect(flash().attribute("editProductMessage", "Product name changed and updated successfully"));

		// Verify save and delete methods were called on the repository
		verify(consumableRepository, times(2)).save(any(Consumable.class));
		verify(consumableRepository).delete(originalConsumable);
	}
	@Test
	public void testClearCart() throws Exception {
		// Setup mock cart contents
		Map<ConsumableKey, Integer> cartContents = new HashMap<>();
		ConsumableKey key = new ConsumableKey("Pizza", 1L);
		cartContents.put(key, 2);
		when(catering.getCartContents()).thenReturn(cartContents);

		// Mock consumable retrieval
		Consumable pizza = new Consumable("Pizza", 10.0f, 20, "Food", 5.0f, 10, 1L);
		when(consumableRepository.findById(key)).thenReturn(Optional.of(pizza));

		mockMvc.perform(post("/clearCart").sessionAttr("activeFestivalId", 1L))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/catering"));

		// Verify stock is updated and cart is cleared
		verify(catering).updateProductStock(eq(key), anyInt());
		verify(catering).clearCart();
	}

}

