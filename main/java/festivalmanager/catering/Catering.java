package festivalmanager.catering;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.salespointframework.useraccount.Role;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.messaging.MessagingManagement;

@Service
public class Catering {
	private final Map<ConsumableKey, Integer> cart = new HashMap<>();
	private final ConsumableRepository consumableRepository;
	private final ApplicationEventPublisher eventPublisher;
	private final MessagingManagement messagingManagement;
	private final AuthManagement authManagement;

	public Catering(ConsumableRepository consumableRepository, ApplicationEventPublisher eventPublisher,
					MessagingManagement messagingManagement, AuthManagement authManagement) {
		this.consumableRepository = consumableRepository;
		this.eventPublisher = eventPublisher;
		this.messagingManagement = messagingManagement;
		this.authManagement = authManagement;
	}

	
	/** 
	 * @param productName
	 * @param festivalId
	 * @param amount
	 * @return String
	 */
	public String addToCart(String productName, Long festivalId, int amount) {
		if (amount < 0) {
			throw new IllegalArgumentException("Amount cannot be negative");
		}

		ConsumableKey key = new ConsumableKey(productName, festivalId);
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);

		if (consumableOptional.isEmpty()) {
			return "Product not found";
		}

		Consumable currentConsumable = consumableOptional.get();
		int currentStock = currentConsumable.getStock();

		if (currentStock < amount) {
			return currentStock == 0 ? "Stock cleared" : "Not enough stock";
		}

		cart.put(key, cart.getOrDefault(key, 0) + amount);
		updateProductStock(key, currentStock - amount);
		return "";
	}

	public String restockProduct(String productName, Long festivalId, int additionalStock) {
		// Check for invalid restock amount
		if (additionalStock <= 0) {
			throw new IllegalArgumentException("Invalid restock amount");
		}

		// Check if additionalStock exceeds the maximum integer value
		if (additionalStock > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("Restock amount too large");
		}

		ConsumableKey key = new ConsumableKey(productName, festivalId);
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);
		if (consumableOptional.isEmpty()) {
			return "Product not found";
		}

		Consumable consumable = consumableOptional.get();

		// Check for integer overflow when adding stock
		long newStock = (long) consumable.getStock() + additionalStock;
		if (newStock > Integer.MAX_VALUE) {
			throw new IllegalArgumentException("Total stock after restocking exceeds maximum limit");
		}

		consumable.setStock((int) newStock);
		consumableRepository.save(consumable);

		return "Restocked product by " + additionalStock;
	}



	public void removeFromCart(String productName, Long festivalId, int amount) {
		ConsumableKey key = new ConsumableKey(productName, festivalId);
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);

		if (consumableOptional.isPresent()) {
			Consumable currentConsumable = consumableOptional.get();
			int currentInCart = cart.getOrDefault(key, 0);
			if (currentInCart >= amount) {
				cart.put(key, currentInCart - amount);
				updateProductStock(key, currentConsumable.getStock() + amount);
				if (cart.get(key) == 0) {
					cart.remove(key);
				}
			} else {
				throw new IllegalArgumentException("Removing more items than in cart");
			}
		} else {
			// If the product does not exist in the repository, simply remove it from the cart
			if (cart.containsKey(key)) {
				cart.remove(key);
			}
		}
	}

	public String confirmOrder(Long festivalId) {
		if (cart.isEmpty()) {
			return "Cart is empty.";
		}

		StringBuilder errorMessage = new StringBuilder();

		for (Map.Entry<ConsumableKey, Integer> entry : new HashMap<>(cart).entrySet()) {
			ConsumableKey key = entry.getKey();
			Optional<Consumable> consumableOptional = consumableRepository.findById(key);

			if (consumableOptional.isEmpty()) {
				// If product does not exist, append to error message and remove from cart
				errorMessage.append("Product ").append(key.getName()).append(" does not exist anymore. ");
				cart.remove(key);
				continue;
			}

			Integer quantity = entry.getValue();
			eventPublisher.publishEvent(new ItemSoldEvent(key, quantity, festivalId));

			Consumable consumable = consumableOptional.get();
			if(consumable.getStock() < consumable.getMinStock()) {
				messagingManagement.createSystemMessage(
					String.format("Restock of %s is required!", consumable.getName()),
					"Stock is below minimum level",
					List.of(Role.of("MANAGER"), Role.of("FESTIVALDIRECTOR")),
					consumable.getFestivalId());
			}
		}
		clearCart();
		return "Payment successful";
	}

	public void clearCart() {
		cart.clear();
	}

	public float calculateTotalPrice() {
		float totalPrice = 0;
		for (Map.Entry<ConsumableKey, Integer> entry : cart.entrySet()) {
			totalPrice += entry.getValue() * getProductPrice(entry.getKey());
		}
		return totalPrice;
	}

	/**
	 * Method to update the stock after adding to cart or removing from cart
	 */
	public void updateProductStock(ConsumableKey key, int stock) {
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);
		if (consumableOptional.isPresent()) {
			Consumable currentConsumable = consumableOptional.get();
			currentConsumable.setStock(stock);
			consumableRepository.save(currentConsumable);
		}
	}

	/**
	 * Method to add new consumable items to the lists
	 */
	public String addNewConsumable(String name, float price, int stock, String type, float buyingPrice, int minStock,
								   Long festivalId) {
		// Check if the product already exists for the given festival
		if (price < 0 || stock < 0 || buyingPrice < 0 || minStock < 0) {
			throw new IllegalArgumentException("Price, stock, buying price, and minimum stock cannot be negative");
		}
		ConsumableKey key = new ConsumableKey(name, festivalId);
		if (consumableRepository.findById(key).isPresent()) {
			return "Product '" + name + "' already exists in this festival!";
		}

		// Create and save the new consumable
		Consumable newConsumable = new Consumable();
		newConsumable.setName(name);
		newConsumable.setPrice(price);
		newConsumable.setStock(stock);
		newConsumable.setType(type);
		newConsumable.setMinStock(minStock);
		newConsumable.setBuyingPrice(buyingPrice);
		newConsumable.setFestivalId(festivalId);
		consumableRepository.save(newConsumable);

		return "New product added successfully";
	}


	private float getProductPrice(ConsumableKey key) {
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);
		return consumableOptional.map(Consumable::getPrice).orElse(0f);
	}

	public List<Consumable> getFoodProducts(Long festivalId) {
		return consumableRepository.findByTypeAndFestivalId("Food", festivalId);
	}

	public List<Consumable> getDrinkProducts(Long festivalId) {
		return consumableRepository.findByTypeAndFestivalId("Drink", festivalId);
	}

	public List<Consumable> getAllConsumablesForFestival(Long festivalId) {
		return festivalId != null ? consumableRepository.findConsumablesByFestivalId(festivalId) : new ArrayList<>();
	}

	public Map<ConsumableKey, Integer> getCartContents() {
		return new HashMap<>(cart);
	}

	public Map<ConsumableKey, Integer> getProductStock(Long festivalId) {
		Map<ConsumableKey, Integer> productStock = new HashMap<>();
		for (Consumable consumable : getAllConsumablesForFestival(festivalId)) {
			productStock.put(new ConsumableKey(consumable.getName(), festivalId), consumable.getStock());
		}
		return productStock;
	}

	public void deleteConsumable(ConsumableKey key) {
		if (key == null) {
			throw new NullPointerException("ConsumableKey cannot be null");
		}
		consumableRepository.deleteById(key);
	}

	public String editProduct(String originalName, Long festivalId, String editedProductName, 
                          float editedProductPrice, int editedMinStock) {
    ConsumableKey originalKey = new ConsumableKey(originalName, festivalId);
    Optional<Consumable> originalConsumableOptional = consumableRepository.findById(originalKey);

    if (originalConsumableOptional.isEmpty()) {
        return "Original product not found";
    }

    Consumable originalConsumable = originalConsumableOptional.get();

    if (!originalName.equals(editedProductName)) {

        Consumable newConsumable = new Consumable();
        newConsumable.setName(editedProductName);
        newConsumable.setPrice(editedProductPrice);
        newConsumable.setMinStock(editedMinStock);
        newConsumable.setStock(originalConsumable.getStock());

        consumableRepository.save(newConsumable);


        consumableRepository.delete(originalConsumable);
    } else {

        originalConsumable.setPrice(editedProductPrice);
        originalConsumable.setMinStock(editedMinStock); 
        consumableRepository.save(originalConsumable);
    }

    return "Product edited successfully";
}


	
	public int getProductStockForProduct(String productName, Long festivalId) {
		ConsumableKey key = new ConsumableKey(productName, festivalId);
		Optional<Consumable> consumableOptional = consumableRepository.findById(key);
	
		return consumableOptional.map(Consumable::getStock).orElse(0);
	}
	



}
