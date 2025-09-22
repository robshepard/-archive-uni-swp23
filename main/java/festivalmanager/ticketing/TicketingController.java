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
package festivalmanager.ticketing;

import festivalmanager.festivals.FestivalManager;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_FESTIVALDIRECTOR', " +
	"'ROLE_TICKETSALES', 'ROLE_SECURITY', 'ROLE_MANAGER')")
public class TicketingController {

	private final TicketingManagement ticketingManagement;
    private TicketingEmail ticketingEmail;

    @Autowired
    public TicketingController(TicketingManagement ticketManager, TicketingEmail ticketingEmail) {
        this.ticketingManagement = ticketManager;
        this.ticketingEmail = ticketingEmail;
    }
    
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/ticketing")
    public String ticketing(Model model) {
        model.addAttribute("tickets", ticketingManagement.findAll());
        return "ticketing";
    }

	/**
	 * Creates the actual ticket
	 */
	@PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_FESTIVALDIRECTOR', 'ROLE_TICKETSALES')")
    @PostMapping("/createTicket")
	public String createTicket(RedirectAttributes redirectAttributes, 
								@RequestParam ("mail") String customerMail, 
								@RequestParam ("allNames") String customerName,
								@RequestParam("activeFestivalId") Long activeFestivalId,
								@RequestParam(required = false) final String ticketType) {
		List<String> customerNamesList = new ArrayList<String>();
		Integer numberOfTickets = 0;
		customerNamesList = Arrays.stream(customerName
			.replaceAll("\\s", "")
			.split(","))
		.toList();
		for (String name : customerNamesList) {
			if (name.length() > 1) {
				Ticket newTicket = new Ticket();
				newTicket.setCustomerName(name);
				newTicket.setFestivalId(activeFestivalId);
				ticketingManagement.createTicket(newTicket, ticketType);
				numberOfTickets++;
				try {
					ticketingEmail.sendEmail(customerMail,"Ticket created", newTicket);
				} catch (Exception e) {
					e.printStackTrace();
					redirectAttributes.addFlashAttribute("emailError",
					 "The client received no mail, regarding their ticket purchase, "
					 +"because there was an error with the email server: " 
					 + e.getMessage());
				}
				if (ticketType.equals("DAY")) {
					redirectAttributes.addFlashAttribute("creationSuccess",
					 String.format("The client must pay %s Euro",
					  numberOfTickets*20));
				} else if (ticketType.equals("WEEKEND")) {
					redirectAttributes.addFlashAttribute("creationSuccess",
					 String.format("The client must pay %s Euro", numberOfTickets*40));
				}
			} else {
				redirectAttributes.addFlashAttribute("nameError",
				 String.format("The name is too short. It must be more than 1 symbol."));
			}
		}

			return "redirect:/ticketing";

	}

	/**
	 * checks if a ticket exists and changes its status accordingly to its existence and if it's been scanned
	 */
	@PreAuthorize("hasAnyRole('ROLE_MANAGER', 'ROLE_FESTIVALDIRECTOR', 'ROLE_SECURITY')")
	@PostMapping("/checkTicket")
	public String checkTicket(String ticketNumber, RedirectAttributes redirectAttributes,
							  @RequestParam("activeFestivalId") Long activeFestivalId) {
        String ticketStatus = ticketingManagement.getTicketStatus(ticketNumber);
		Ticket ticket = ticketingManagement.readTicket(ticketNumber);
		if (ticketStatus == null) {
			redirectAttributes.addFlashAttribute("error", "Ticket does not exist!");
			return "redirect:/ticketing"; 
		}
		
		if (activeFestivalId != ticket.getFestivalId()) {
			redirectAttributes.addFlashAttribute("error",
			 "Ticket for this festival does not exist!");
			return "redirect:/ticketing";
		}
		
		if (ticket.getTicketType().equals("DAY")) {
			if (!ticketStatus.equals("ACTIVE")) {
				ticketingManagement.updateTicketStatus(ticketNumber, "INACTIVE");
				redirectAttributes.addFlashAttribute("errorday", "Ticket is now inactive!");
			} else {
				redirectAttributes.addFlashAttribute("successday", "Ticket exists!");
				ticketingManagement.updateTicketStatus(ticketNumber, "SCANNED");
			}
		} else if (ticket.getTicketType().equals("WEEKEND")) {
			redirectAttributes.addFlashAttribute("successwek", "Ticket exists!");
			ticketingManagement.updateTicketStatus(ticketNumber, "SCANNED");
		} else {
			redirectAttributes.addFlashAttribute("error", "Ticket does not exist!");
		}
        
        
		return "redirect:/ticketing";
	}

	//This method is required only for testing, it shouldn't be used anywhere else
	void setTicketingEmail(JavaMailSenderImpl javaMailSender, FestivalManager festivalManager){
		this.ticketingEmail = new TicketingEmail(javaMailSender, festivalManager);
	}

	@PostMapping("ticketing/setActiveFestival")
	public String updateSelectedFestival(@RequestParam(value = "newSelectedFestivalId", required = false)
											 Long newSelectedFestivalId, Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
    	return "redirect:/ticketing";
	}
}
