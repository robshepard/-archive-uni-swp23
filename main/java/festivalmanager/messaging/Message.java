package festivalmanager.messaging;

import festivalmanager.authmanager.Authentication;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import org.jmolecules.ddd.types.Identifier;
import org.salespointframework.core.AbstractAggregateRoot;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Entity
public class Message extends AbstractAggregateRoot<Message.MessageId> implements Comparable<Message> {

	private @NotNull String subject, text;
	private UserAccount.UserAccountIdentifier senderUserId;
	private @NotNull LocalDateTime messageDateTime;

	@ElementCollection(fetch = FetchType.EAGER)
	private Set<Role> recipientRoles;

	@ElementCollection(fetch = FetchType.EAGER)
	private Set<String> recipientNames;

	private Boolean readStatus = false;

	private final @EmbeddedId MessageId messageId = new MessageId();

	private Role systemRole;

	private Long festivalId;

	@ElementCollection(fetch = FetchType.EAGER)
	private Set<String> readers;

	@SuppressWarnings("Unused")
	public Message(){}

	/**
	 * Creates a {@link Message} object which is sent by an {@link Authentication} entity
	 *
	 * @param text The content of the message
	 * @param subject The title of the message
	 * @param recipientRoles All roles of {@link Authentication} entities which will receive the message
	 * @param recipientNames All usernames of {@link Authentication} entities which will receive the message
	 * @param senderUserId The {@link UserAccount.UserAccountIdentifier} of the {@link Authentication} entity which sent the message
	 * @param festivalId A {@link Long} which defines the assigned festival
	 */
	public Message(String text, String subject, List<Role> recipientRoles, List<String> recipientNames,
				   UserAccount.UserAccountIdentifier senderUserId, Long festivalId) {
		this.senderUserId = senderUserId;
		this.messageDateTime = LocalDateTime.now();
		this.text = text;
		this.subject = subject;
		this.recipientRoles = new HashSet<>(recipientRoles);
		this.recipientNames = new HashSet<>(recipientNames);
		this.festivalId = festivalId;
		this.readers = new HashSet<>();
	}

	/**
	 * Creates a {@link Message} which is sent as a system message
	 *
	 * @param text The content of the message
	 * @param subject The title of the message
	 * @param recipientRoles All roles of {@link Authentication} entities which will receive the message
	 * @param festivalId A {@link Long} which defines the assigned festival
	 */
	public Message(String text, String subject, List<Role> recipientRoles, Long festivalId){
		this.text = text;
		this.subject = subject;
		this.recipientRoles = new HashSet<>(recipientRoles);
		this.festivalId = festivalId;
		this.messageDateTime = LocalDateTime.now();
		this.systemRole = Role.of("SYSTEM");
		this.readers = new HashSet<>();
	}

	@Embeddable
	public static class MessageId implements Identifier, Serializable {

		private final UUID identifier;

		public MessageId(){
			this.identifier = UUID.randomUUID();
		}

		public UUID getIdentifier() {
			return identifier;
		}
	}

	
	/** 
	 * @return UserAccountIdentifier
	 */
	public UserAccount.UserAccountIdentifier getSenderUserId() {
		return senderUserId;
	}
	public String getText() {
		return text;
	}

	public String getSubject() {
		return subject;
	}

	public String getMessageDateTime() {
		return messageDateTime.format(DateTimeFormatter.ofPattern("HH:mm, dd.MM.yy"));
	}

	public LocalDateTime getActualMessageDateTime(){
		return messageDateTime;
	}

	public String getMessageDate() {
		return messageDateTime.format(DateTimeFormatter.ofPattern("dd.MM.yy"));
	}

	public String getMessageTime() {
		return messageDateTime.format(DateTimeFormatter.ofPattern("HH:mm"));
	}

	public Set<String> getRecipientNames() {
		return recipientNames;
	}

	public void setRecipientNames(List<String> recipientNames) {
		this.recipientNames = new HashSet<>(recipientNames);
	}

	public Set<Role> getRecipientRoles() {
		return recipientRoles;
	}

	public void setRecipientRoles(List<Role> recipientRoles) {
		this.recipientRoles = new HashSet<>(recipientRoles);
	}

	@Override
	public MessageId getId() {
		return messageId;
	}

	public Boolean getReadStatus() {
		return readStatus;
	}

	public void setReadStatus(Boolean readStatus){
		this.readStatus = readStatus;
	}

	/**
	 * Compares two messages based on their creation timestamp
	 *
	 * @param message the object to be compared.
	 * @return
	 */
	@Override
	public int compareTo(Message message) {
		return getActualMessageDateTime().compareTo(message.getActualMessageDateTime());
	}

	public void setFestivalId(Long festivalId) {
		this.festivalId = festivalId;
	}

	public Long getFestivalId() {
		return festivalId;
	}


	public Role getSystemRole() {
		if(systemRole != null) {
			return systemRole;
		}
		return null;
	}

	public Set<String> getReaders(){
		return this.readers;
	}
}
