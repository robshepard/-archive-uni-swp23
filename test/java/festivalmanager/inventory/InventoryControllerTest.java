package festivalmanager.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.util.Streamable;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Collections;


import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import festivalmanager.stagemanager.areas.AreaManager;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.areas.Area;
import org.springframework.web.servlet.view.InternalResourceView;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

@ExtendWith(MockitoExtension.class)
public class InventoryControllerTest {

	@Mock
	private InventoryService inventoryService;

	@Mock
	private FestivalManager festivalManager;

	@Mock
	private AreaManager areaManager;

	@InjectMocks
	private InventoryController inventoryController;

	private MockMvc mockMvc;

	@BeforeEach
	public void setup() {
		InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
		viewResolver.setViewClass(InternalResourceView.class);
		viewResolver.setPrefix("/WEB-INF/views/");
		viewResolver.setSuffix(".jsp");

		mockMvc = MockMvcBuilders
			.standaloneSetup(inventoryController)
			.setViewResolvers(viewResolver)
			.build();
	}

	@Test
	public void showInventoryPage_ShouldAddModelAttributes() throws Exception {
		when(inventoryService.getAllItems()).thenReturn(Collections.emptyList());
		when(festivalManager.readAllFestivals()).thenReturn(Streamable.empty());
		when(areaManager.readAllAreas()).thenReturn(Streamable.empty());

		mockMvc.perform(get("/inventory"))
			.andExpect(status().isOk())
			.andExpect(view().name("inventory"))
			.andExpect(model().attributeExists("inventoryItems", "festivals", "areas"));
	}

	@Test
	public void addNewItem_WhenItemExists_ShouldRedirectWithError() throws Exception {
		String name = "existingItem";
		int quantity = 5;
		Long festivalId = 1L;
		Long areaId = 1L;
		when(festivalManager.readFestival(festivalId)).thenReturn(new Festival());
		when(areaManager.readArea(areaId)).thenReturn(new Area());
		when(inventoryService.itemExists(eq(name), any(Festival.class), any(Area.class))).thenReturn(true);

		mockMvc.perform(post("/addNewItem")
				.param("name", name)
				.param("quantity", String.valueOf(quantity))
				.param("festivalId", String.valueOf(festivalId))
				.param("areaId", String.valueOf(areaId)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attribute("errorMessage", "An item with the same name, festival, and area already exists."));
	}

	@Test
	public void addNewItem_WhenNewItem_ShouldRedirectWithSuccess() throws Exception {
		String name = "newItem";
		int quantity = 5;
		Long festivalId = 1L;
		Long areaId = 1L;
		when(festivalManager.readFestival(festivalId)).thenReturn(new Festival());
		when(areaManager.readArea(areaId)).thenReturn(new Area());
		when(inventoryService.itemExists(eq(name), any(Festival.class), any(Area.class))).thenReturn(false);

		mockMvc.perform(post("/addNewItem")
				.param("name", name)
				.param("quantity", String.valueOf(quantity))
				.param("festivalId", String.valueOf(festivalId))
				.param("areaId", String.valueOf(areaId)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attribute("successMessage", "Item added successfully"));

		verify(inventoryService).addItem(eq(name), eq(quantity), any(Festival.class), any(Area.class));
	}

	@Test
	public void deleteItem_ShouldRedirectWithSuccess() throws Exception {
		Long itemId = 1L;

		mockMvc.perform(post("/deleteItem/{id}", itemId))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attribute("successMessage", "Item deleted successfully"));

		verify(inventoryService).deleteItem(itemId);
	}
	@Test
	void editItem_Success() throws Exception {
		Long itemId = 1L;
		String itemName = "NewItemName";
		int itemQuantity = 10;
		Long festivalId = 2L;
		Long areaId = 3L;

		mockMvc.perform(post("/editItem/{id}", itemId)
				.param("name", itemName)
				.param("quantity", String.valueOf(itemQuantity))
				.param("festivalId", String.valueOf(festivalId))
				.param("areaId", String.valueOf(areaId)))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attributeExists("successMessage"));

		// Using matchers for all arguments
		verify(inventoryService).editItem(eq(itemId), eq(itemName), eq(itemQuantity), any(), any());
	}


	@Test
	void editItem_NegativeQuantity() throws Exception {
		mockMvc.perform(post("/editItem/{id}", 1L)
				.param("name", "ItemName")
				.param("quantity", "-5")
				.param("festivalId", "2")
				.param("areaId", "3"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attribute("errorMessage", "Quantity cannot be negative."));

		verify(inventoryService, never()).editItem(any(), any(), anyInt(), any(), any());
	}

	@Test
	void editItem_IllegalArgumentException() throws Exception {
		doThrow(new IllegalArgumentException("Error message")).when(inventoryService).editItem(anyLong(), anyString(), anyInt(), any(), any());

		mockMvc.perform(post("/editItem/{id}", 1L)
				.param("name", "ItemName")
				.param("quantity", "10")
				.param("festivalId", "2")
				.param("areaId", "3"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/inventory"))
			.andExpect(flash().attribute("errorMessage", "Error message"));
	}
}
