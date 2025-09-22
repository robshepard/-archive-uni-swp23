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
package festivalmanager.authmanager;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.util.Streamable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;


@Controller
@PreAuthorize("hasAnyRole('ROLE_MANAGER','ROLE_PLANNING', 'ROLE_SYSTEM')")
public class AuthManagerController {	
	

	private final AuthManagement authManagement;

	AuthManagerController(AuthManagement authManagement){
		this.authManagement = authManagement;
	}

	
	/**
	 * Passes the necessary Register object containing username and password for account creation
	 *
	 * @param register
	 * @param error
	 * @param role
	 * @param rate
	 * @param firstname
	 * @param lastname
	 * @param redirectAttributes
	 * @return String
	 */
	@PostMapping("/register")
	public String registration(@Valid Register register,
							   BindingResult error,
							   String role,
							   Float rate,
							   String firstname,
							   String lastname,
							   RedirectAttributes redirectAttributes) {
        if (!error.hasErrors()) {
            if (authManagement.nameCheck(register.getUsername())) {
				if(rate >= 12.40f){
					authManagement.createAccount(register, role, rate, firstname, lastname)
						.getUserAccount().getUsername();
					redirectAttributes.addFlashAttribute("success",
						"Account with the username " +
						String.format("'%s'", register.getUsername()) + " was created successfully!");
				} else {
					redirectAttributes.addFlashAttribute("error", "Rate cannot be less than 12,40 Euro" );
				}
            } else {
				redirectAttributes.addFlashAttribute("error", " A user with the username " +
					String.format("'%s'", register.getUsername()) + " already exists!");
            }
            return "redirect:/authmanager";
        }
        return "redirect:/authmanager";
    }

	//Initialises the accountOverview.html website
	@GetMapping("/authmanager")
	public String authmanager(Model model) {
		// Fetch all accounts
		Streamable<Authentication> allAccounts = authManagement.findAll();

		// Calculate total wages for each account and collect into a map
		Map<UserAccount.UserAccountIdentifier, Float> totalWagesMap = allAccounts.stream()
			.collect(Collectors.toMap(
				Authentication::getId, // Key: UserAccountIdentifier
				account -> authManagement.calculateTotalWage(account.getUserAccount().getUsername()) // Value: total wage
			));

		// Add attributes to the model
		model.addAttribute("allAccounts", allAccounts);
		model.addAttribute("totalWagesMap", totalWagesMap);

		return "authManager/accountOverview";
	}

	@PreAuthorize("hasRole('ROLE_MANAGER')")
	@GetMapping("/editAccount/{editedId}")
	public String editAccountView(Model model,
								  @PathVariable(value = "editedId") UserAccount.UserAccountIdentifier editor) {
		model.addAttribute("allAccounts", authManagement.findAll());
		model.addAttribute("editedId", editor);
		model.addAttribute("editedUser", authManagement.readAccount(editor));
		model.addAttribute("authManagement", authManagement);
		return "authManager/editAccount";
	}

	/**
	 * Passes the necessary UserAccountIdentifier needed for account deletion
	 *
	 * @param id
	 * @return
	 */
	@PostMapping("authmanager/deleteAccount/{id}")
	public String deleteAccount(@PathVariable UserAccount.UserAccountIdentifier id) {
    	authManagement.deleteAccount(id);
    	return "redirect:/authmanager";
	}

	/**
	 * Passes the necessary username and new rate, first-, and lastname values for an account found under the UserAccountIdentifier
	 *
	 * @param model
	 * @param id
	 * @param username
	 * @param rate
	 * @param firstname
	 * @param lastname
	 * @param redirectAttributes
	 * @return
	 */
	@PreAuthorize("hasRole('ROLE_MANAGER')")
	@PostMapping("/editAccount/{id}")
     public String editAccount(Model model,
							   @PathVariable("id")  UserAccount.UserAccountIdentifier id,
							   @RequestParam (required = false, value = "username") String username,
							   @RequestParam (required = false, value = "rate") Float rate,
							   @RequestParam (required = false, value = "firstname") String firstname,
							   @RequestParam(required = false, value = "lastname") String lastname,
							   RedirectAttributes redirectAttributes) {

		username = username.replaceAll("\\s+", ""); //to prevent whitespace account names

		if(Objects.isNull(rate)){
			authManagement.editAccount(id, username, -1f, firstname, lastname);
			model.addAttribute("allAccounts", authManagement.findAll());
		} else if (rate < 0.0f){
			redirectAttributes.addFlashAttribute("error", "Rate cannot be negative!");
		} else{
			authManagement.editAccount(id, username,
				rate, firstname, lastname);
			model.addAttribute("allAccounts", authManagement.findAll());
		}
        return "redirect:/authmanager";
    }

	/**
	 * Passes the  chosen festivalId, as well as the username for Assignment of the id to the user
	 *
	 * @param festivalId
	 * @param username
	 * @return
	 */
	@PreAuthorize("hasAnyRole('ROLE_PLANNING', 'ROLE_MANAGER')")
	@PostMapping("authmanager/assignFestival")
	public String assignFestival(@RequestParam("activeFestivalId") Long festivalId, String username) {
		if(festivalId == 0) {
			authManagement.addRole(authManagement.roleAssignment("create_festivals"), username);
		}else if (authManagement.findAuthenticationByUserName(username).getFestivalId() == null ||
			authManagement.findAuthenticationByUserName(username).getFestivalId() == 0){

			authManagement.removeRole(authManagement.roleAssignment("create_festivals"),username);
		}
		authManagement.assignFestival(festivalId, username);
		return "redirect:/authmanager";
	}

	@PostMapping("/authmanager/setActiveFestival")
	public String updateSelectedFestival(@RequestParam(value = "newSelectedFestivalId", required = false)
											 Long newSelectedFestivalId,
										 Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
		return "redirect:/authmanager";
	}
}
 