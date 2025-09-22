package festivalmanager.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.areas.Area;

public class InventoryServiceTest {

	@Mock
	private ItemRepository itemRepository;

	private InventoryService inventoryService;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		inventoryService = new InventoryService(itemRepository);
	}

	@Test
	void getAllItems_ShouldReturnAllItems() {
		when(itemRepository.findAll()).thenReturn(Arrays.asList(new Item("Item1", 1), new Item("Item2", 2)));

		List<Item> items = inventoryService.getAllItems();

		assertEquals(2, items.size());
		assertEquals("Item1", items.get(0).getName());
		assertEquals(1, items.get(0).getQuantity());
	}
	@Test
	void addItem_ShouldSaveNewItem() {
		// Arrange
		String itemName = "NewItem";
		int itemQuantity = 10;
		Festival festival = new Festival("FestivalName", LocalDateTime.now(), LocalDateTime.now().plusDays(1));
		Area area = new Area("AreaName", festival, "Stage", 100);

		// Act
		inventoryService.addItem(itemName, itemQuantity, festival, area);

		// Assert
		verify(itemRepository).save(argThat(item ->
			item.getName().equals(itemName) &&
				item.getQuantity() == itemQuantity &&
				item.getFestival().equals(festival) &&
				item.getArea().equals(area)
		));
	}
	@Test
	void itemExists_ExistingItem_ShouldReturnTrue() {
		when(itemRepository.findByNameAndFestivalAndArea("ExistingItem", null, null))
			.thenReturn(Optional.of(new Item("ExistingItem", 1)));

		boolean exists = inventoryService.itemExists("ExistingItem", null, null);

		assertTrue(exists);
	}

	@Test
	void itemExists_NonExistingItem_ShouldReturnFalse() {
		when(itemRepository.findByNameAndFestivalAndArea("NonExistingItem", null, null))
			.thenReturn(Optional.empty());

		boolean exists = inventoryService.itemExists("NonExistingItem", null, null);

		assertFalse(exists);
	}
	@Test
	void deleteItem_ExistingItem_ShouldDeleteItem() {
		when(itemRepository.existsById(1L)).thenReturn(true);

		inventoryService.deleteItem(1L);

		verify(itemRepository).deleteById(1L);
	}

	@Test
	void deleteItem_NonExistingItem_ShouldThrowException() {
		when(itemRepository.existsById(1L)).thenReturn(false);

		assertThrows(IllegalArgumentException.class, () -> inventoryService.deleteItem(1L));
	}
	@Test
	void editItem_ExistingItem_Success() {
		Long itemId = 1L;
		String newName = "NewItemName";
		int newQuantity = 10;
		Festival newFestival = new Festival("NewFestival", LocalDateTime.now(), LocalDateTime.now().plusDays(2));
		Area newArea = new Area("NewArea", newFestival, "NewStage", 200);

		Item existingItem = new Item("ExistingItem", 5);
		existingItem.setId(itemId);

		when(itemRepository.findById(itemId)).thenReturn(Optional.of(existingItem));
		when(itemRepository.findByNameAndFestivalAndArea(newName, newFestival, newArea)).thenReturn(Optional.empty());

		inventoryService.editItem(itemId, newName, newQuantity, newFestival, newArea);

		verify(itemRepository).save(argThat(item ->
			item.getId().equals(itemId) &&
				item.getName().equals(newName) &&
				item.getQuantity() == newQuantity &&
				item.getFestival().equals(newFestival) &&
				item.getArea().equals(newArea)
		));
	}

	@Test
	void editItem_NonExistingItem_ShouldThrowException() {
		Long itemId = 2L;
		assertThrows(IllegalArgumentException.class, () ->
			inventoryService.editItem(itemId, "NewItemName", 10, null, null));
	}

	@Test
	void editItem_ConflictingDetails_ShouldThrowException() {
		Long itemId = 1L;
		String existingName = "ExistingItem";
		Festival existingFestival = null; // Or some festival instance
		Area existingArea = null; // Or some area instance

		Item existingItem = new Item(existingName, 5);
		existingItem.setId(itemId);

		Item conflictingItem = new Item("OtherItem", 10);
		conflictingItem.setId(2L); // Set a different ID for the conflicting item

		when(itemRepository.findById(itemId)).thenReturn(Optional.of(existingItem));
		when(itemRepository.findByNameAndFestivalAndArea(existingName, existingFestival, existingArea))
			.thenReturn(Optional.of(conflictingItem));

		assertThrows(IllegalArgumentException.class, () ->
			inventoryService.editItem(itemId, existingName, 10, existingFestival, existingArea));
	}



}