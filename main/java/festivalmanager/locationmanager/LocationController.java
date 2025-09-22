package festivalmanager.locationmanager;


import festivalmanager.feslocation.Feslocation;
import festivalmanager.feslocation.FeslocationManager;
import festivalmanager.festivals.Festival;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Controller
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class LocationController {

	private final LocationManager locationManager;
	public final FeslocationManager feslocationManager;

	public LocationController(LocationManager locationManager, FeslocationManager feslocationManager){
		this.locationManager = locationManager;
		this.feslocationManager = feslocationManager;
	}

	
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/locationmanager")
	public String locationmanager(Model model){
		model.addAttribute("locationForm", new LocationForm());
		model.addAttribute("locations",locationManager.getAll());
		return "locationmanager";
	}

	@PostMapping("/locationmanager")
	public String locationmanager(@Valid @NotNull LocationForm form){
		locationManager.saveLocation(form.toLocation());
		return "redirect:/locationmanager";
	}

	@PostMapping("/locationmanager/delete/{id}")
	public String deleteLocation(@PathVariable @NotNull Long id, Model model) {
		locationManager.deleteLocation(id);
		model.addAttribute("locations", locationManager.getAll());
		return "redirect:/locationmanager";
	}

	@GetMapping("/locationmanager/edit/{id}")
	public String editLocation(@PathVariable @NotNull Long id, Model model) {
		Optional<Location> res = locationManager.getLocation(id);
		if(res.isPresent()) {
			Location loc = res.get();
			LocationForm form = new LocationForm();
			form.setName(loc.getName());
			form.setAddress(loc.getAddress());
			form.setContact(loc.getContact());
			model.addAttribute("locationForm", form);
			return "location";
		}
		return "redirect:/locationmanager";
	}

	@PostMapping("/locationmanager/edit/{id}")
	public String editLocation(@PathVariable @NotNull Long id,LocationForm form) {
		locationManager.updateLocation(id, form);
		return "redirect:/locationmanager";
	}

	@GetMapping("/locationmanager/details/{id}")
	public String detailView(@PathVariable @NotNull Long id,Model model){
		Optional<Location> res = locationManager.getLocation(id);
		if(res.isEmpty()) {
			return "redirect:/locationmanager";
		}

		Location loc = res.get();
		Streamable<Festival> festivals = feslocationManager.findByLocation(loc).map(Feslocation::getFestival);
		model.addAttribute("location", loc);
		model.addAttribute("festivals", festivals);
		return "locationDetails";
	}

}
