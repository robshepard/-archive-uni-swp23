package festivalmanager.feslocation;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import festivalmanager.festivals.Festival;
import festivalmanager.locationmanager.Location;
import festivalmanager.locationmanager.LocationManager;


@Controller
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class FeslocationController {
    private final FeslocationManager feslocationManager;
    private final LocationManager locationManager;

    FeslocationController(FeslocationManager feslocationManager, LocationManager locationManager){
        this.feslocationManager = feslocationManager;
        this.locationManager = locationManager;
    }

    
    /** 
     * @param festival
     * @param model
     * @return String
     */
    @GetMapping("/festival/{festival}/location")
        public String locationList(@PathVariable Festival festival, Model model) {
            model.addAttribute("locationselect", locationManager.getAll());
            model.addAttribute("all", feslocationManager.findAll());
            model.addAttribute("feslocation", new Feslocation());
            model.addAttribute("location", new Location());
            return "feslocation";
        }

    @PostMapping("/festival/{festival}/addFeslocation")
        public String assignLocation(@PathVariable Festival festival, FeslocationContents form, Model model){

            if (feslocationManager.locationAssigned(festival)==false) {
                try {
					feslocationManager.createFeslocation(festival, form.toFeslocation(festival, locationManager));
				} catch(Exception e) {
                    model.addAttribute("error", e.getMessage());
                    model.addAttribute("locationselect", locationManager.getAll());
                    model.addAttribute("all", feslocationManager.findAll());
                    model.addAttribute("feslocation", new Feslocation());
                    model.addAttribute("location", new Location());
                    return "feslocation";
                }
            } else {
				try {
					feslocationManager.setLocation(festival, form.toFeslocation(festival, locationManager));
				} catch(Exception e) {
					model.addAttribute("error", e.getMessage());
					model.addAttribute("locationselect", locationManager.getAll());
					model.addAttribute("all", feslocationManager.findAll());
					model.addAttribute("feslocation", new Feslocation());
					model.addAttribute("location", new Location());
					return "feslocation";
				}
			}
            return "redirect:/festival/{festival}/location";
        }

    interface FeslocationContents {

		Long getLocation();
		
		default Location toFeslocation(Festival festival, LocationManager locationManager) {
            Location location = locationManager.getLocation(getLocation()).get();
            return location;
		}
	}
}