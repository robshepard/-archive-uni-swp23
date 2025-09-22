package festivalmanager.messaging;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface MessagingRepository extends CrudRepository<Message, Message.MessageId>{

	@Override
	List<Message> findAll();
}
