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
package festivalmanager.stagemanager;

import festivalmanager.messaging.MessagingManagement;
import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.areas.AreaManager;
import festivalmanager.stagemanager.artists.Artist;
import festivalmanager.stagemanager.artists.ArtistManager;
import festivalmanager.stagemanager.events.Event;
import festivalmanager.stagemanager.events.EventManager;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.salespointframework.useraccount.Role;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import festivalmanager.festivals.Festival;

import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.Errors;

import java.time.LocalDateTime;
import java.util.List;

@Controller
//This Auth is applied to all functions / mappings in the class!
// Adding another on a specific signature will OVERWRITE this!
@PreAuthorize("hasAnyRole('ROLE_FESTIVALDIRECTOR', 'ROLE_PLANNING', 'ROLE_MANAGER')")
public class StagemanController {
	private final EventManager eventManager;
	private final AreaManager areaManager;
	private final ArtistManager artistManager;
	private final MessagingManagement messagingManagement;

	StagemanController(@NotNull AreaManager areaManager, @NotNull EventManager eventManager,
					   ArtistManager artistManager, @NotNull MessagingManagement messagingManagement) {
		this.areaManager = areaManager;
		this.eventManager = eventManager;
		this.artistManager = artistManager;
		this.messagingManagement = messagingManagement;
	}
	
	/** 
	 * @param festival
	 * @param model
	 * @return String
	 */
	@GetMapping("/festival/{festival}/stagemanager")
	public String showFestivalsAreaList(@PathVariable Festival festival, Model model) {
		model.addAttribute("areas", areaManager.findByFestival(festival));
		model.addAttribute("name", new Area());
		return "stagemanager";
	}

	@GetMapping("/stagemanager/area/{area}")
		public String showEditAreaPage(@PathVariable Area area , Model model) {
		model.addAttribute("area", area);
		model.addAttribute("festival", area.getFestival());
		model.addAttribute("events", eventManager.findByArea(area));
		model.addAttribute("event", new Event());
		model.addAttribute("artist", artistManager.readAllArtist());
		return "area";
	}

	@GetMapping("/stagemanager/deleteArea/{id}")
	public String deleteArea(@NotNull @PathVariable Long id) {
		Area area = areaManager.readArea(id);
		areaManager.deleteArea(id);
		return "redirect:/festival/"+ area.getFestival().getId() +"/stagemanager";
	}

	@GetMapping("/stagemanager/updateAreaName")
	public void updateAreaName(@NotNull Long id, @NotBlank String name) {
		areaManager.updateAreaName(id, name);
	}

	@PostMapping("/stagemanager/addArea/{festival}")
	public String createAreaInFestival(@PathVariable Festival festival, @ModelAttribute("name") String name,
						  Errors errors, BindingResult bindingResult, AreaContents form) {
		areaManager.createArea(form.toArea(festival));
		return "redirect:/festival/{festival}/stagemanager";
	}

	@GetMapping("/stagemanager/events")
	public String showAreasEventList(Model model) {
		model.addAttribute("areas", eventManager.readAllEvents());
		model.addAttribute("name", new Area());	//What does this do?
		return "stagemanager";
	}

	@PostMapping("/stagemanager/area/{area}/deleteEvent/{event}")
	public String deleteEvent(@NotNull @PathVariable Event event, @NotNull @PathVariable Area area) {
		eventManager.deleteEvent(event.getId());
		return "redirect:/stagemanager/area/{area}";
	}

	@PutMapping("/stagemanager/updateEventName")
	public void updateEventName(@NotNull Long id, @NotBlank String name) {
		eventManager.updateEventName(id, name);
	}

	@PostMapping("/stagemanager/area/{area}/createEvent")
	public String createEvent(@PathVariable Area area, Model model, EventContents form) {
		try{
		eventManager.createEvent(
			form.toEvent(area, artistManager)
		);
		return "redirect:/stagemanager/area/{area}";
		
		} catch(Exception e) {
		model.addAttribute("error", e.getMessage());
		model.addAttribute("area", area);
		model.addAttribute("festival", area.getFestival());
		model.addAttribute("events", eventManager.findByArea(area));
		model.addAttribute("event", new Event());
		model.addAttribute("artist", artistManager.readAllArtist());
		return "area";
		}
	}

	@GetMapping("/festival/{festival}/stagemanager/toggleStatus/{id}")
	public String toggleAreaStatus(@NotNull @PathVariable Long id, @NotNull @PathVariable Long festival){
		Area area = areaManager.readArea(id);
		if(area == null) {
			return "redirect:/stagemanager";
		}
		areaManager.toogleArea(id);
		String message = "The Area " + area.getName() + " is now " +
			( area.isLocked() ? "Locked" : "unlocked");
		messagingManagement.createSystemMessage(message,"Area Status Changed",
				List.of(Role.of("SECURITY")), area.getFestival().getId());
		return "redirect:/festival/" + festival + "/stagemanager";
	}

	public interface EventContents {
		String getName();
		Long getArtist();
		LocalDateTime getStartTime();
		LocalDateTime getEndTime();

		default Event toEvent(Area area, ArtistManager artistManager) {

			Artist artist = artistManager.findByID(getArtist()).get();
			return new Event(artist, getName(), getStartTime(), getEndTime(), area);
		}
	}

	public interface AreaContents {
		String getType();
		String getName();
		Integer getCapacity();

		default Area toArea(Festival festival){
			return new Area(getName(), festival, getType(), getCapacity());
		}
	}
}
