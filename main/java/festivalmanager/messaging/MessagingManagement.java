package festivalmanager.messaging;

import festivalmanager.authmanager.Authentication;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;


@Service
@Transactional
public class MessagingManagement {

	private final MessagingRepository messagingRepository;

	public MessagingManagement(MessagingRepository messagingRepository){
		this.messagingRepository = messagingRepository;
	}

	
	/**
	 * Creates a user sent message based on the given parameters
	 *
	 * @param message
	 * @param subject
	 * @param recipientRoles
	 * @param recipientNames
	 * @param senderUserId
	 * @param festivalId
	 * @return the created Message
	 */
	public Message createMessage(String message, String subject,
								 List<Role> recipientRoles, List<String> recipientNames,
								 UserAccount.UserAccountIdentifier senderUserId,
								 Long festivalId) {
		return messagingRepository.save(
			new Message(message, subject, recipientRoles, recipientNames, senderUserId, festivalId)
		);
	}

	/**
	 * Creates a message sent by the system based on the given parameters
	 *
	 * @param message
	 * @param subject
	 * @param recipientRoles
	 * @param festivalId
	 * @return the created Message
	 */
	public Message createSystemMessage(String message, String subject,
									   List<Role> recipientRoles,
									   Long festivalId){
		return messagingRepository.save(new Message(message, subject, recipientRoles, festivalId));
	}

	/**
	 * Marks a message found under the given identifier as read, making it invisible for the given user
	 *
	 * @param identifier
	 * @param authentication
	 * @return
	 */
	public Boolean deleteMessage(String identifier, Authentication authentication){
		for(Message message : authentication.getAllMessages()){
			if (message.getId().getIdentifier().equals(UUID.fromString(identifier))) {
				message.getReaders().add(authentication.getUsername());
				message.setReadStatus(true);
				return true;
			}
		}
		return false;
	}

	/**
	 * Counts the current unread messages for a given user
	 *
	 * @param authentication
	 * @return
	 */
	public Integer countUnread(Authentication authentication){
		int count = 0;
		for(Message message: authentication.getAllMessages()){
			if(message.getReadStatus().equals(false) && !message.getReaders().contains(authentication.getUsername())){
				count++;
			}
		}
		return count;
	}

	public List<Message> findAll(){
		return messagingRepository.findAll();
	}

}
