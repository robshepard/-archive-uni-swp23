package festivalmanager.inventory;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.areas.Area;


@Service
public class InventoryService {

	private final ItemRepository itemRepository;

	@Autowired
	public InventoryService(ItemRepository itemRepository) {
		this.itemRepository = itemRepository;
	}

	
	/** 
	 * @return List<Item>
	 */
	public List<Item> getAllItems() {
		List<Item> items = new ArrayList<>();
		itemRepository.findAll().forEach(items::add);
		return items;
	}

	public void addItem(String name, int quantity, Festival festival, Area area) {
		Item newItem = new Item(name, quantity);
		newItem.setFestival(festival);
		newItem.setArea(area);
		itemRepository.save(newItem);
	}

	public boolean itemExists(String name, Festival festival, Area area) {
		return itemRepository.findByNameAndFestivalAndArea(name, festival, area).isPresent();
	}

	public void deleteItem(Long id) {
		if (itemRepository.existsById(id)) {
			itemRepository.deleteById(id);
		} else {
			throw new IllegalArgumentException("Item with id " + id + " does not exist");
		}
	}

	public void editItem(Long id, String name, int quantity, Festival festival, Area area) {
		Optional<Item> existingItem = itemRepository.findById(id);
		if (!existingItem.isPresent()) {
			throw new IllegalArgumentException("Item with id " + id + " does not exist");
		}
	
		// Check if there is another item with the same name, festival, and area (excluding the current item)
		Optional<Item> itemWithSameDetails = itemRepository
				.findByNameAndFestivalAndArea(name, festival, area)
				.filter(item -> !item.getId().equals(id)); // Exclude the current item
	
		if (itemWithSameDetails.isPresent()) {
			throw new IllegalArgumentException("An item with the same name, festival, and area already exists.");
		}
	
		// Update the item
		Item item = existingItem.get();
		item.setName(name);
		item.setQuantity(quantity);
		item.setFestival(festival);
		item.setArea(area);
		itemRepository.save(item);
	}
	
	
}
