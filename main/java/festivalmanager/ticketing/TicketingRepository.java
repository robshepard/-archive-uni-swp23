package festivalmanager.ticketing;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import festivalmanager.ticketing.Ticket.TicketId;

// A repo for managing ticket instances
public interface TicketingRepository extends CrudRepository<Ticket, TicketId> {

	@Override
	Streamable<Ticket> findAll();

}
