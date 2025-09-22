package festivalmanager;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.messaging.Message;
import festivalmanager.messaging.MessagingManagement;
import jakarta.servlet.http.HttpSession;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.NoSuchElementException;

//This class makes the FM globally available. Needed for actually managing different festivals.
//Gottloser single point of failure.
@ControllerAdvice
public class FestivalmanagerGlobalAdvice {

	FestivalManager festivalManager;

	AuthManagement authManagement;
	MessagingManagement messagingManagement;

	UserAccountManagement userAccountManagement;
	HttpSession session;

	@Autowired
	public FestivalmanagerGlobalAdvice(FestivalManager festivalManager, AuthManagement authManagement,
									   MessagingManagement messagingManagement,
									   UserAccountManagement userAccountManagement, HttpSession session) {
		this.festivalManager = festivalManager;
		this.authManagement = authManagement;
		this.messagingManagement = messagingManagement;
		this.userAccountManagement = userAccountManagement;
		this.session = session;
	}

	
	/** 
	 * @return FestivalManager
	 */
	@ModelAttribute("globalFestivalManager")
	public FestivalManager getManagerAsModelAttribute() {
		return festivalManager;
	}

	@ModelAttribute("globalAuthManagement")
	public AuthManagement getAuthManagerAsModelAttribute(){return authManagement;}

	@ModelAttribute("activeFestivalId")
	public Long getActiveFestivalIdAsAttribute() {
		if(session.getAttribute("activeFestivalId") == null) {
			return -1L;
		}
		return (long)session.getAttribute("activeFestivalId");
	}

	@ModelAttribute("unreadInFestival")
	public Boolean getUnreadInFestivalBoolean() {
		if(getActiveFestivalIdAsAttribute() == null) {
			return false;
		}

		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null
			&& authentication.isAuthenticated()
			&& authManagement.findAuthenticationByUserName(authentication.getName()) != null) {
			for (Message message :
				authManagement.readAccount(
					userAccountManagement.findByUsername(
						SecurityContextHolder.getContext().getAuthentication().getName()).get().getId()
				).getAllMessages()
			) {
				if(message.getFestivalId().equals(getActiveFestivalIdAsAttribute())
					&& message.getReadStatus().equals(false)) {
					return true;
				}
			}
		}
		return false;
	}

	@ModelAttribute("assignedFestivals")
	public Streamable<Festival> getAssignedFestivals() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication != null
			&& authentication.isAuthenticated()
			&& authManagement.findAuthenticationByUserName(authentication.getName()) != null) {
			return authManagement.getAssignedFestivals(authentication.getName());
		} else {
			return Streamable.empty();
		}
	}

	@ModelAttribute("userMessages")
	public void userMessages(){
		try {
			authManagement.readAccount(userAccountManagement.findByUsername(
				SecurityContextHolder.getContext().getAuthentication().getName()).get().getId())
				.setAllMessages(messagingManagement.findAll());
		} catch (NoSuchElementException ignored) {
			//Needed so the application doesn't crash, when current user is not logged in
		}
	}

	@ModelAttribute("unreadMessages")
	public Integer unreadMessages() {
		try {
			return messagingManagement.countUnread(authManagement.readAccount(userAccountManagement.findByUsername(
				SecurityContextHolder.getContext().getAuthentication().getName()
			).get().getId()));
		} catch (NoSuchElementException exception){
			return 0;
		}
	}

	@ModelAttribute("currentSession")
	public HttpSession getSession() {
		return session;
	}
}
