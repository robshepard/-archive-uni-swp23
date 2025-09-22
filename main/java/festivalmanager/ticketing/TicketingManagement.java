package festivalmanager.ticketing;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;
import org.springframework.context.ApplicationEventPublisher;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Service
@Transactional

public class TicketingManagement {

    private final TicketingRepository allTickets;

	private final ApplicationEventPublisher eventPublisher;

	public TicketingManagement(TicketingRepository allTickets, ApplicationEventPublisher eventPublisher) {
		Assert.notNull(allTickets, "allTickets must not be null!");
		this.allTickets = allTickets;
		this.eventPublisher = eventPublisher;
	}

	
	/** 
	 * @param ticket
	 * @param ticketType
	 * @return Ticket
	 */
	public Ticket createTicket(Ticket ticket, String ticketType) {
		Assert.notNull(ticket, "Ticket must not be null!");

		ticket.setStatus("ACTIVE");
		ticket.setTicketType(ticketType);
		ticket.setSaleDate(LocalDateTime.now());

		switch (ticketType) {
			case "DAY":
				ticket.setTicketPrice(20.0);
				break;
			case "WEEKEND":
				ticket.setTicketPrice(40.0);
				break;
			default:
				throw new IllegalArgumentException("Invalid ticket type");
		}

		Ticket savedTicket = allTickets.save(ticket);

		// Publish the TicketSoldEvent after the ticket is saved
		eventPublisher.publishEvent(new TicketSoldEvent(savedTicket.getCustomerName(), ticketType,
			savedTicket.getTicketPrice(), savedTicket.getFestivalId()));

		return savedTicket;
	}

	//Sets the status of a ticket
	public void updateTicketStatus(String ticketNumber, String status) {
		for (Ticket ticket : allTickets.findAll()) {
			if (ticket.getTicketID().numberCheck(ticketNumber)) {
				ticket.setStatus(status);
				allTickets.save(ticket);
				break;
			}
		}
	}

	//Gets the status of an individual ticket
	public String getTicketStatus(String ticketNumber) {
		for (Ticket ticket : allTickets.findAll()) {
			if (ticket.getTicketID().numberCheck(ticketNumber)) {
				return ticket.getStatus();
			}
		}
		return null;
	}
	//Gets the ticket object of an individual ticket
	public Ticket readTicket(String ticketNumber) {
		for (Ticket ticket : allTickets.findAll()) {
			if (ticket.getTicketID().numberCheck(ticketNumber)) {
				return ticket;
			}
		}
		return null;
	}

	public Streamable<Ticket> findAll(){return allTickets.findAll();}

	public List<Ticket> findAllByFestivalId(Long festivalId) {
		return StreamSupport.stream(allTickets.findAll().spliterator(), false)
			.filter(ticket -> ticket.getFestivalId().equals(festivalId))
			.collect(Collectors.toList());
	}
}
