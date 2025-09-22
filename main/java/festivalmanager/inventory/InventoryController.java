package festivalmanager.inventory;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.areas.AreaManager;
import jakarta.servlet.http.HttpSession;
@Controller
@PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING')")
public class InventoryController {

	private final InventoryService inventoryService;
	private final FestivalManager festivalManager;
	private final AreaManager areaManager;

	@Autowired
	public InventoryController(InventoryService inventoryService,
							   FestivalManager festivalManager,
							   AreaManager areaManager) {
		this.inventoryService = inventoryService;
		this.festivalManager = festivalManager;
		this.areaManager = areaManager;
	}
	
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/inventory")
	public String showInventoryPage(Model model) {
		model.addAttribute("inventoryItems", inventoryService.getAllItems());
		model.addAttribute("festivals", festivalManager.readAllFestivals());
		model.addAttribute("areas", areaManager.readAllAreas());
		return "inventory";
	}

	@PostMapping("/addNewItem")
	public String addNewItem(@RequestParam String name, @RequestParam int quantity,
							 @RequestParam(required = false) Long festivalId,
							 @RequestParam(required = false) Long areaId,
							 RedirectAttributes redirectAttributes) {

		// Check if quantity is negative
		if (quantity < 0) {
			redirectAttributes.addFlashAttribute("errorMessage", "Quantity cannot be negative.");
			return "redirect:/inventory";
		}

		Festival festival = festivalId != null ? festivalManager.readFestival(festivalId) : null;
		Area area = areaId != null ? areaManager.readArea(areaId) : null;

		if (inventoryService.itemExists(name, festival, area)) {
			redirectAttributes.addFlashAttribute("errorMessage",
				"An item with the same name, festival, and area already exists.");
			return "redirect:/inventory";
		}

		inventoryService.addItem(name, quantity, festival, area);
		redirectAttributes.addFlashAttribute("successMessage", "Item added successfully");
		return "redirect:/inventory";
	}




	@PostMapping("/deleteItem/{id}")
    public String deleteItem(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        inventoryService.deleteItem(id);
        redirectAttributes.addFlashAttribute("successMessage", "Item deleted successfully");
        return "redirect:/inventory";
    }

	@PostMapping("inventory/setActiveFestival")
	public String updateSelectedFestival(@RequestParam(value = "newSelectedFestivalId", required = false)
											 Long newSelectedFestivalId, Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
		return "redirect:/inventory";
	}

	@PostMapping("/editItem/{id}")
    public String editItem(@PathVariable Long id, 
                       @RequestParam String name, 
                       @RequestParam int quantity,
                       @RequestParam(required = false) Long festivalId,
                       @RequestParam(required = false) Long areaId,
                       RedirectAttributes redirectAttributes) {
    if (quantity < 0) {
        redirectAttributes.addFlashAttribute("errorMessage", "Quantity cannot be negative.");
        return "redirect:/inventory";
    }

    try {
        Festival festival = (festivalId != null) ? festivalManager.readFestival(festivalId) : null;
        Area area = (areaId != null) ? areaManager.readArea(areaId) : null;

        inventoryService.editItem(id, name, quantity, festival, area);

        redirectAttributes.addFlashAttribute("successMessage", "Item updated successfully");
    } catch (IllegalArgumentException e) {
        redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
    }
    return "redirect:/inventory";
}

	
}
