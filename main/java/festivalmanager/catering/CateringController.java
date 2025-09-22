/*
 * Copyright 2014-2023 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package festivalmanager.catering;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

@Controller
@PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_FESTIVALDIRECTOR', 'ROLE_CATERING')")
public class CateringController {

    private final Catering catering;
	private final ConsumableRepository consumableRepository;

	@Autowired
	public CateringController(Catering catering, ConsumableRepository consumableRepository) {
		this.catering = catering;
		this.consumableRepository = consumableRepository;
	}
	
	/** 
	 * @param model
	 * @param session
	 * @return String
	 */
	@GetMapping("/catering")
	public String showCateringPage(Model model, HttpSession session) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

		List<Consumable> products = catering.getAllConsumablesForFestival(activeFestivalId);
		List<Consumable> foodProducts = catering.getFoodProducts(activeFestivalId);
		List<Consumable> drinkProducts = catering.getDrinkProducts(activeFestivalId);
		Map<ConsumableKey, Integer> productStock = catering.getProductStock(activeFestivalId);

		// Mapping cart contents for display
		Map<String, Integer> cartDisplay = new HashMap<>();
		for (Map.Entry<ConsumableKey, Integer> entry : catering.getCartContents().entrySet()) {
			cartDisplay.put(entry.getKey().getName(), entry.getValue());
		}

		// Adding attributes to the model
		model.addAttribute("products", products);
		model.addAttribute("cartContents", cartDisplay);
		model.addAttribute("totalPrice", catering.calculateTotalPrice());
		model.addAttribute("productStock", productStock);
		model.addAttribute("foodProducts", foodProducts);
		model.addAttribute("drinkProducts", drinkProducts);

		return "catering";
	}

	@PostMapping("/addToCart")
	public String addToCart(@RequestParam String productName, @RequestParam Long festivalId,
							@RequestParam int amount, RedirectAttributes redirectAttributes) {
		try {
			int stock = catering.getProductStockForProduct(productName, festivalId);

			if (stock <= 0) {
				throw new IllegalArgumentException("Product out of stock");
			}

			String message = catering.addToCart(productName, festivalId, amount);

			// If a specific message is returned from the addToCart method, handle it
			if ("Stock cleared".equals(message)) {
				redirectAttributes.addFlashAttribute("stockClearedMessage", message);
			}
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
		}
		return "redirect:/catering";
	}




	@PostMapping("/removeFromCart")
	public String removeFromCart(
		@RequestParam String productName,
		@RequestParam Long festivalId,
		@RequestParam int amount,
		RedirectAttributes redirectAttributes) {
		try {
			catering.removeFromCart(productName, festivalId, amount);
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
		}
		return "redirect:/catering";
	}

	@PostMapping("/confirmOrder")
	public String confirmOrder(HttpSession session, RedirectAttributes redirectAttributes) {
		Long festivalId = (Long) session.getAttribute("activeFestivalId");

		if (festivalId == null) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"No active festival selected.");
			return "redirect:/catering";
		}

		String message = catering.confirmOrder(festivalId);
		if ("Cart is empty.".equals(message)) {
			redirectAttributes.addFlashAttribute("errorMessage", message);
		} else {
			redirectAttributes.addFlashAttribute("confirmationMessage", message);
		}
		return "redirect:/catering";
	}

	@PreAuthorize("hasRole('ROLE_MANAGER')")
	@PostMapping("/editProduct")
	public String editProduct(
		@RequestParam String originalName,
		@RequestParam Long festivalId,
		@RequestParam(required = false) String editedProductName,
		@RequestParam(required = false) Float editedProductPrice,
		@RequestParam(required = false) Integer editedMinStock,
		@RequestParam(required = false) Float editedBuyingPrice,
		RedirectAttributes redirectAttributes) {

		String redirectUrl = "redirect:/catering";
		Optional<Consumable> originalConsumableOptional = findOriginalConsumable(originalName,
			festivalId, redirectAttributes);

		if (originalConsumableOptional.isEmpty()) {
			return redirectUrl;
		}

		Consumable originalConsumable = originalConsumableOptional.get();
		if (!validateEditedFields(editedProductPrice, editedMinStock, editedBuyingPrice,
			redirectAttributes)) {
			return redirectUrl;
		}

		updateConsumable(originalConsumable, editedProductName, editedProductPrice, editedMinStock,
			editedBuyingPrice, festivalId, redirectAttributes);
		return redirectUrl;
	}

	private Optional<Consumable> findOriginalConsumable(String originalName, Long festivalId,
														RedirectAttributes redirectAttributes) {
		ConsumableKey originalKey = new ConsumableKey(originalName, festivalId);
		Optional<Consumable> originalConsumableOptional = consumableRepository.findById(originalKey);
		if (originalConsumableOptional.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Original product not found");
		}
		return originalConsumableOptional;
	}

	private boolean validateEditedFields(Float editedProductPrice, Integer editedMinStock,
										 Float editedBuyingPrice, RedirectAttributes redirectAttributes) {
		StringBuilder errorMessage = new StringBuilder();

		if (editedProductPrice != null && editedProductPrice <= 0) {
			errorMessage.append("Product price must be greater than zero. ");
		}
		if (editedMinStock != null && editedMinStock <= 0) {
			errorMessage.append("Minimum stock must be greater than zero. ");
		}
		if (editedBuyingPrice != null && editedBuyingPrice <= 0) {
			errorMessage.append("Buying price must be greater than zero. ");
		}
		if (!errorMessage.isEmpty()) {
			redirectAttributes.addFlashAttribute("errorMessage", errorMessage.toString());
			return false;
		}

		return true;
	}

	private void updateConsumable(Consumable originalConsumable, String editedProductName,
								  Float editedProductPrice, Integer editedMinStock,
								  Float editedBuyingPrice, Long festivalId, RedirectAttributes redirectAttributes) {
		boolean updated = false;

		if (editedProductPrice != null) {
			originalConsumable.setPrice(editedProductPrice);
			updated = true;
		}
		if (editedMinStock != null) {
			originalConsumable.setMinStock(editedMinStock);
			updated = true;
		}
		if (editedBuyingPrice != null) {
			originalConsumable.setBuyingPrice(editedBuyingPrice);
			updated = true;
		}

		if (updated) {
			consumableRepository.save(originalConsumable);
			redirectAttributes.addFlashAttribute("editProductMessage",
				"Product updated successfully");
		}

		if (editedProductName != null && !editedProductName.trim().isEmpty() &&
			!editedProductName.equals(originalConsumable.getName())) {
			updateProductName(originalConsumable, editedProductName, festivalId, redirectAttributes);
		}
	}

	private void updateProductName(Consumable originalConsumable, String newName, Long festivalId,
								   RedirectAttributes redirectAttributes) {
		ConsumableKey newKey = new ConsumableKey(newName, festivalId);
		if (consumableRepository.findById(newKey).isPresent()) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"A product with the new name already exists");
			return;
		}

		Consumable newConsumable = new Consumable(newName, originalConsumable.getPrice(),
			originalConsumable.getStock(), originalConsumable.getType(),
			originalConsumable.getBuyingPrice(), originalConsumable.getMinStock(), festivalId);
		consumableRepository.save(newConsumable);
		consumableRepository.delete(originalConsumable);
		redirectAttributes.addFlashAttribute("editProductMessage",
			"Product name changed and updated successfully");
	}





	@PreAuthorize("hasAnyRole('ROLE_MANAGER','ROLE_PLANNING','ROLE_FESTIVALDIRECTOR')")
	@PostMapping("/addNewConsumable")
	public String addNewConsumable(@RequestParam String name, @RequestParam float price,
								   @RequestParam int stock, @RequestParam String type,
								   @RequestParam float buyingPrice, @RequestParam int minStock,
								   HttpSession session, RedirectAttributes redirectAttributes) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");
		if (activeFestivalId == null) {
			redirectAttributes.addFlashAttribute("message", "No active festival selected.");
			return "redirect:/catering";
		}

		// Validate that the items do not go to negative numbers
		if (price < 0 || stock < 0 || buyingPrice < 0 || minStock < 0) {
			redirectAttributes.addFlashAttribute("message",
				"Price, stock, buying price, and minimum stock cannot be negative");
			return "redirect:/catering";
		}

		try {
			String response = catering.addNewConsumable(name, price, stock, type, buyingPrice,
				minStock, activeFestivalId);
			redirectAttributes.addFlashAttribute("message", response);
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("message", e.getMessage());
		}
		return "redirect:/catering";
	}


	@PreAuthorize("hasAnyRole('ROLE_MANAGER','ROLE_PLANNING','ROLE_FESTIVALDIRECTOR')")
	@PostMapping("/deleteConsumable/{name}/{festivalId}")
	public String deleteConsumable(@PathVariable String name, @PathVariable Long festivalId,
								   RedirectAttributes redirectAttributes) {
		ConsumableKey key = new ConsumableKey(name, festivalId);
		consumableRepository.deleteById(key);
		redirectAttributes.addFlashAttribute("successMessage", "Item deleted successfully");
		return "redirect:/catering";
	}

	@PostMapping("/restockProduct")
	public String restockProduct(@RequestParam String productName, @RequestParam Long festivalId,
								 @RequestParam(required = false) Integer additionalStock,
								 RedirectAttributes redirectAttributes) {
		if (additionalStock == null || additionalStock <= 0) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"Invalid restock amount for " + productName);
			return "redirect:/catering";
		}


		try {
			String response = catering.restockProduct(productName, festivalId, additionalStock);
			redirectAttributes.addFlashAttribute("restockMessage", response);
		} catch (IllegalArgumentException e) {
			redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
		}

		return "redirect:/catering";
	}

	@PostMapping("catering/setActiveFestival")
	public String updateSelectedFestival(@RequestParam(value = "newSelectedFestivalId", required = false)
										 Long newSelectedFestivalId, HttpSession session) {
		if(newSelectedFestivalId != null) {
			Long currentFestivalId = (Long) session.getAttribute("activeFestivalId");
			if (currentFestivalId != null && !newSelectedFestivalId.equals(currentFestivalId)) {
				returnItemsToStock(currentFestivalId); // Return cart items to stock
			}
		}

		session.setAttribute("activeFestivalId", newSelectedFestivalId);
		return "redirect:/catering";
	}

	@PostMapping("/clearCart")
    public String clearCart(HttpSession session) {
    Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

    Map<ConsumableKey, Integer> cartContents = catering.getCartContents();

    for (Map.Entry<ConsumableKey, Integer> entry : cartContents.entrySet()) {
        ConsumableKey key = entry.getKey();
        int amountInCart = entry.getValue();

        // Return items to stock
        Optional<Consumable> consumableOptional = consumableRepository.findById(key);
        if (consumableOptional.isPresent()) {
            Consumable consumable = consumableOptional.get();
            int newStock = consumable.getStock() + amountInCart;
            catering.updateProductStock(key, newStock);
        }
    }

    // Clear the cart after returning items to stock
    catering.clearCart();

    return "redirect:/catering";
}



	private void returnItemsToStock(Long festivalId) {
		Map<ConsumableKey, Integer> cartContents = catering.getCartContents();
		for (Map.Entry<ConsumableKey, Integer> entry : cartContents.entrySet()) {
			ConsumableKey key = entry.getKey();
			int amount = entry.getValue();

			if (key.getFestivalId().equals(festivalId)) {
				Optional<Consumable> consumableOptional = consumableRepository.findById(key);
				if (consumableOptional.isPresent()) {
					Consumable consumable = consumableOptional.get();
					int newStock = consumable.getStock() + amount;
					catering.updateProductStock(key, newStock); // Adjust stock with cart amount
				}
			}
		}
		catering.clearCart(); // Clear the cart after returning items to stock
	}

}
