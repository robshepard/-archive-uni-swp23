package festivalmanager.messaging;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import jakarta.servlet.http.HttpSession;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Controller
@PreAuthorize("isAuthenticated()")
public class MessagingController {

	MessagingManagement messagingManagement;
	AuthManagement authManagement;
	UserAccountManagement userAccountManagement;

	public MessagingController(MessagingManagement messagingManagement, AuthManagement authManagement,
							   UserAccountManagement userAccountManagement){
		this.messagingManagement = messagingManagement;
		this.authManagement = authManagement;
		this.userAccountManagement = userAccountManagement;
	}

	
	/** 
	 * @param model
	 * @return String
	 */
	@GetMapping("/messaging")
	public String messageBoard(Model model){
		model.addAttribute("allMessages", messagingManagement.findAll());
		model.addAttribute("authManagement", authManagement);
		model.addAttribute("userAccountManagement", userAccountManagement);
		model.addAttribute("currentUserAuth", getCurrentUserAuth());
		return "messaging";
	}

	Authentication getCurrentUserAuth() {
		return authManagement.readAccount(userAccountManagement.findByUsername(
			SecurityContextHolder.getContext().getAuthentication().getName()
		).get().getId());
	}

	/**
	 * Passes the necessary parameters for message creation
	 *
	 * @param senderUsername
	 * @param message
	 * @param subject
	 * @param recipientRoles
	 * @param recipientNames
	 * @param festivalId
	 * @return
	 */
	@PostMapping("/createMessage")
	public String createMessage(@RequestParam("senderUsername")String senderUsername,
								@RequestParam("message") String message,
								@RequestParam("subject") String subject,
								@RequestParam("recRoles") String[] recipientRoles,
								@RequestParam(required = false, value = "recNames") String recipientNames,
								@RequestParam("activeFestivalId") Long festivalId) {
		List<String> recipientNamesList = new ArrayList<>();
		List<Role> recipientRolesList = new ArrayList<>();

		//We force get here, since we know the user exists - he just created a message!
		UserAccount.UserAccountIdentifier senderUserId =
			userAccountManagement.findByUsername(senderUsername).get().getId();

		if(recipientNames != null) {
			recipientNamesList = Arrays.stream(recipientNames
				.replaceAll("\\s", "")
				.split(","))
				.toList();
		}

		if(recipientRoles != null) {
			for (String input : recipientRoles) {
				recipientRolesList.add(Role.of(input));
			}
		}

        messagingManagement.createMessage(message, subject, recipientRolesList,
			recipientNamesList, senderUserId, festivalId);

		return "redirect:/messaging";
	}

	/**
	 * Passes the identifier, necessary for marking as message as read
	 *
	 * @param identifier
	 * @return
	 */
	@GetMapping(path = "/deleteMessage")
	public String deleteMessage(@RequestParam String identifier){
		messagingManagement.deleteMessage(identifier, getCurrentUserAuth());
		return "redirect:/messaging";
	}

	@PostMapping("messaging/setActiveFestival")
	public String updateSelectedFestival(@RequestParam(value = "newSelectedFestivalId", required = false)
											 Long newSelectedFestivalId, Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
		return "redirect:/messaging";
	}

}
