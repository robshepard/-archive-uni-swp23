package festivalmanager.festivals;

import java.time.LocalDateTime;

import festivalmanager.stagemanager.areas.AreaManager;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.constraints.NotNull;

@Controller
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class FestivalController {
    private final FestivalManager festivalManager;

	private final AreaManager areaManager;

	FestivalController(@NotNull FestivalManager festivalManager, @NotNull AreaManager areaManager) {
		this.festivalManager = festivalManager;
		this.areaManager = areaManager;
	}

    
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/festivals")
	public String festivalList(Model model) {
		//createArea("testarea");
		model.addAttribute("festivals", festivalManager.readAllFestivals());
		model.addAttribute("emptyfestival", new Festival());
		return "festivals/festivalsOverview";
	}

	@GetMapping("/festivals/{festival}")
	public String festivalManager(@PathVariable Festival festival, Model model) {
		return "festivals/editIndividualFestival";
	}

	@PostMapping("/festivals/deleteFestival/{festival}")
	public String deleteFestival(@PathVariable @NotNull Festival festival, Model model){
		areaManager.findByFestival(festival).forEach(area -> areaManager.deleteArea(area.getId()));
		festivalManager.deleteFestival(festival);
		return "redirect:/festivals";
	}

    @PostMapping("/festivals/addFestival")
	@PreAuthorize("hasRole('ROLE_CREATE_FESTIVALS')")
	public String createFestival(Model model, FestivalContents form) {

		try{
		festivalManager.createFestival(
			form.toFestival()
		);
		return "redirect:/festivals";
	} catch(Exception e) {
		model.addAttribute("error", e.getMessage());
		model.addAttribute("festivals", festivalManager.readAllFestivals());
		model.addAttribute("emptyfestival", new Festival());
		return "festivals/festivalsOverview";
		}
	}

	public interface FestivalContents {

		String getName();
		LocalDateTime getStart();
		LocalDateTime getEnd();

		default Festival toFestival() {
			return new Festival(getName(), getStart(), getEnd());
		}
	}
}
