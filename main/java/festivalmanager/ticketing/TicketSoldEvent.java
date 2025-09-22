package festivalmanager.ticketing;

public class TicketSoldEvent {
	private final String customerName;
	private final String ticketType;
	private final Double ticketPrice;
	private final Long festivalId;

	public TicketSoldEvent(String customerName, String ticketType, Double ticketPrice, Long festivalId) {
		this.customerName = customerName;
		this.ticketType = ticketType;
		this.ticketPrice = ticketPrice;
		this.festivalId = festivalId;
	}

	
	/** 
	 * @return String
	 */
	// Getters
	public String getCustomerName() {
		return customerName;
	}

	public String getTicketType() {
		return ticketType;
	}

	public Double getTicketPrice() {
		return ticketPrice;
	}

	public Long getFestivalId() {
		return festivalId;
	}
}
