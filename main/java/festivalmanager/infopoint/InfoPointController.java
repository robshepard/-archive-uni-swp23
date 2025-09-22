package festivalmanager.infopoint;

import festivalmanager.feslocation.FeslocationManager;
import festivalmanager.festivalimage.FestivalImageManager;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.areas.AreaManager;
import festivalmanager.stagemanager.artists.ArtistManager;
import festivalmanager.stagemanager.events.EventManager;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
public class InfoPointController {
	FestivalManager festivalManager;
	EventManager eventManager;
	ArtistManager artistManager;
	AreaManager areaManager;
	FeslocationManager locationManager;
	FestivalImageManager festivalImageManager;

	public InfoPointController(FestivalManager festivalManager, EventManager eventManager,
							   ArtistManager artistManager, AreaManager areaManager,
							   FeslocationManager locationManager, FestivalImageManager festivalImageManager) {
		this.festivalManager = festivalManager;
		this.eventManager = eventManager;
		this.artistManager = artistManager;
		this.areaManager = areaManager;
		this.locationManager = locationManager;
		this.festivalImageManager = festivalImageManager;
	}

	
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/info")
	public String showFestivalSelector(Model model) {
		model.addAttribute("allFestivals", festivalManager.readAllFestivals());

		return "infoPoint/infoFestivalSelector";
	}

	@GetMapping("/info/{festivalId}")
	public String showsSpecificFestival(@PathVariable Long festivalId, Model model) {
		model.addAttribute("festival", festivalManager.readFestival(festivalId));
		model.addAttribute("festivalLocation", locationManager.findByFestival(
			festivalManager.readFestival(festivalId)));
		model.addAttribute("allAreas",
			areaManager.findByFestival(festivalManager.readFestival(festivalId)));
		model.addAttribute("eventManager", eventManager);
		model.addAttribute("festivalImage", festivalImageManager.findByFestival(festivalManager.readFestival(festivalId)));

		return "infoPoint/infoSpecificFestival";
	}

}
