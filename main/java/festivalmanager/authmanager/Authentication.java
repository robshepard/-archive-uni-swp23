package festivalmanager.authmanager;

import festivalmanager.messaging.Message;
import jakarta.persistence.*;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;

import java.text.NumberFormat;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

@Entity
public class Authentication extends AbstractAggregateRoot<UserAccount.UserAccountIdentifier>{

	@OneToOne
	private UserAccount userAccount;
	@Id
	private UserAccount.UserAccountIdentifier authIdentifier;
	private Float rate;
	private Float salary;
    private Integer hours;
	private LocalDateTime startTime;
	private LocalDateTime endTime;

	@ManyToMany(fetch = FetchType.EAGER)
	private List<Message> allMessages = new ArrayList<>();
	private Long festivalId;

	public Authentication() {
		this.rate = 0.0f; // Default rate
		this.hours = 0;   // Default hours
		this.salary = 0.0f; // Default salary
	}

	//Creates an Authentication entity with a unique assigned UserAccount entity
	// Also sets the Identifier of the Authentication Entity to the one of the UserAccount
	public Authentication(UserAccount userAccount,float rate, Integer hours){
		this.authIdentifier = userAccount.getId();
		this.userAccount = userAccount;
		this.rate = rate;
		this.hours = hours;
		this.salary = rate * hours;
	}

	
	/** 
	 * @return UserAccount
	 */
	public UserAccount getUserAccount() {
		return userAccount;
	}

	@Override
	public UserAccount.UserAccountIdentifier getId() {
		return authIdentifier;
	}
	public void updateSalary() {
		this.salary = this.rate * this.hours;
	}

	public Float getRate() {
		return  rate;
	}

	public String getRateFormatted() {
		return  NumberFormat.getCurrencyInstance(Locale.GERMANY).format(rate);
	}

	public void setRate(float rate) {
		if (rate >= 12.40f) {
			this.rate = rate;
		}else {
			this.rate = 12.40f;
		}
	}
	public Integer getHours() {
		return hours;
	}

	public void setHours(Integer hours) {
		this.hours = hours;
		updateSalary(); // Update salary whenever hours change
	}

	/**
	 * Adds the given work hours to the total amount of hours
	 *
	 * @param additionalHours
	 */
	public void addHours(Integer additionalHours) {
		if (additionalHours != null) {
			this.hours += additionalHours; // Add to existing hours
			updateSalary(); // Recalculate salary
		}
	}

	public float getSalary() {
		return salary;
	}
	public void setSalary(Float salary) {
		this.salary = salary;
	}


	/**
	 * Setter, combining the functionality of messageViaUsername and messageViaRole
	 *
	 * @param allMessages List of messages, from which messages should be extracted from
	 */
	public void setAllMessages(List<Message> allMessages) {
		for (Message message : allMessages) {
			if (message.getSystemRole() == null) {
				if (!message.getSenderUserId().equals(getUserAccount().getId())) {
					messagesViaUsername(message);
					messageViaRole(message);
				}
			} else {
				messageViaRole(message);
			}
		}
		this.allMessages.sort(Collections.reverseOrder());
	}

	/**
	 * Puts messages from the main repo into the local message list of a user, based on Role
	 *
	 * @param message
	 */
	private void messageViaRole(Message message) {
		if (!message.getReaders().contains(getUsername())) {
			message.setReadStatus(false);
			for (Role role : message.getRecipientRoles()) {
				if (!this.allMessages.contains(message) && (getUserAccount().getRoles().get().toList().contains(role))
					&& (message.getFestivalId().equals(getFestivalId()) || getFestivalId() == 0L)) {
					this.allMessages.add(message);
				}
			}
		} else {
			message.setReadStatus(true);
		}
	}

	/**
	 * Puts messages from the main repo into the local message list of a user, based on username
	 *
	 * @param message
	 */
	private void messagesViaUsername(Message message) {
		if (message.getReaders().contains(getUsername())) {
			message.setReadStatus(false);
			for (String username : message.getRecipientNames()) {
				if (!this.allMessages.contains(message) && (getUserAccount().getUsername().equals(username))
					&& (message.getFestivalId().equals(getFestivalId()) || getFestivalId() == 0L)) {
					this.allMessages.add(message);
				}
			}
		} else {
			message.setReadStatus(true);
		}
	}

	public Long getFestivalId() {
		return festivalId;
	}

	public void setFestivalId(Long festivalId){
		this.festivalId = festivalId;
	}

	public List<Message> getAllMessages() {
		return allMessages;
	}

	public String getUsername() {
		return userAccount != null ? userAccount.getUsername() : null;
	}

	public LocalDateTime getStartTime() {
		return startTime;
	}

	public void setStartTime(LocalDateTime startTime) {
		this.startTime = startTime;
	}

	public LocalDateTime getEndTime() {
		return endTime;
	}
	public void setEndTime(LocalDateTime endTime) {
		this.endTime = endTime;
	}

	/**
	 * Calculates the wage
	 *
	 * @return float wage
	 */
	public float calculateWage() {
		if (startTime != null && endTime != null && rate != null) {
			long minutesWorked = Duration.between(startTime, endTime).toMinutes();
			return rate * (minutesWorked / 60.0f); // Convert minutes to hours
		}
		return 0.0f;
	}
}
