package festivalmanager.accounting;

import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import festivalmanager.catering.ItemSoldEvent;
import festivalmanager.ticketing.TicketSoldEvent;

import java.time.LocalDateTime;
import java.util.Map;

@Component
public class AccountingEventHandler {

	private final FinanceCalc financeCalc;
	private final TransactionRecordRepository transactionRecordRepository;

	public AccountingEventHandler(FinanceCalc financeCalc, TransactionRecordRepository transactionRecordRepository) {
		this.financeCalc = financeCalc;
		this.transactionRecordRepository = transactionRecordRepository;
	}

	
	/** 
	 * @param event
	 * retrieves data from catering for sales
	 */
	@EventListener
	public void onItemSold(ItemSoldEvent event) {
		TransactionRecord record = new TransactionRecord();

		record.setItemName(event.getProductName());
		int quantitySold = event.getQuantitySold();
		record.setQuantitySold(quantitySold);
		record.setTransactionType("Catering");
		record.setFestivalId(event.getFestivalId());

		Map<String, Object> itemDetails = financeCalc.calculateItemDetails(
			event.getProductName(), quantitySold, event.getFestivalId()
		);

		if (itemDetails.containsKey("sellingPrice")) {
			record.setSellingPrice(((Number) itemDetails.get("sellingPrice")).doubleValue());
		}
		if (itemDetails.containsKey("buyingPrice")) {
			record.setBuyingPrice(((Number) itemDetails.get("buyingPrice")).doubleValue());
		}
		if (itemDetails.containsKey("totalProfit")) {
			record.setTotalProfit(((Number) itemDetails.get("totalProfit")).doubleValue());
		}
		record.setTransactionTime(LocalDateTime.now());

		transactionRecordRepository.save(record);
	}

	/**
	 *
	 * @param event
	 * retrieves data from ticketing on ticket sales
	 */
	@EventListener
	public void onTicketSold(TicketSoldEvent event) {
		// Create and save a transaction record for the sold ticket
		TransactionRecord record = new TransactionRecord();
		record.setItemName(event.getTicketType());
		record.setQuantitySold(1); // Since each event is for one ticket
		record.setSellingPrice(event.getTicketPrice());
		record.setTransactionTime(LocalDateTime.now());
		record.setCustomerName(event.getCustomerName());
		record.setFestivalId(event.getFestivalId());
		record.setTransactionType("Ticketing");
		// Additional fields can be set as per requirement

		transactionRecordRepository.save(record);
	}
}
