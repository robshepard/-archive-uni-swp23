package festivalmanager.accounting;
import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.catering.ConsumableKey;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import festivalmanager.catering.Consumable;
import festivalmanager.catering.ConsumableRepository;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Component
public class FinanceCalc {

	private final AuthManagement authManagement;
	private final ConsumableRepository consumableRepository;
	@Autowired
	private TransactionRecordRepository transactionRecordRepository;

	@Autowired
	public FinanceCalc(ConsumableRepository consumableRepository,
					   AuthManagement authManagement, TransactionRecordRepository transactionRecordRepository) {
		this.consumableRepository = consumableRepository;
		this.authManagement = authManagement;
		this.transactionRecordRepository =transactionRecordRepository;
	}

	
	/** 
	 * @param userName
	 * @return double
	 */
	public double getHourlyWage(String userName) {
		Authentication userAuth = authManagement.findAuthenticationByUserName(userName);
		if (userAuth != null) {
			return userAuth.getRate();
		} else {
			return 0; // User not found or no rate set
		}
	}
	/**
	 * Map responsible for saving item details
	 */
	public Map<String, Object> calculateItemDetails(String itemName, int quantity, Long festivalId) {
		// Find the item by its name and festival ID
		ConsumableKey key = new ConsumableKey(itemName, festivalId);
		Optional<Consumable> itemOptional = consumableRepository.findById(key);

		if (!itemOptional.isPresent()) {
			// Return an error message if the item is not found
			Map<String, Object> errorDetails = new HashMap<>();
			errorDetails.put("error", "Item not found: " + itemName);
			return errorDetails;
		}
		Consumable item = itemOptional.get();


		consumableRepository.save(item);

		// Calculate the profit
		float sellingPrice = item.getPrice();
		float buyingPrice = item.getBuyingPrice();
		float profitPerItem = sellingPrice - buyingPrice;

		// Prepare and return the details
		Map<String, Object> itemDetails = new HashMap<>();
		itemDetails.put("quantitySold", quantity);
		itemDetails.put("buyingPrice", buyingPrice);
		itemDetails.put("sellingPrice", sellingPrice);
		itemDetails.put("totalProfit", profitPerItem * quantity);

		// Create and save a transaction record
		TransactionRecord record = new TransactionRecord();
		record.setItemName(itemName);
		record.setQuantitySold(quantity);
		record.setSellingPrice(sellingPrice);
		record.setBuyingPrice(buyingPrice);
		record.setTotalProfit(profitPerItem * quantity);
		record.setTransactionTime(LocalDateTime.now());
		//record.setRemainingStock(newAccountingStock);
		transactionRecordRepository.save(record);



		return itemDetails;
	}

	public double calculateWage(String username, LocalDateTime startTime, LocalDateTime endTime){
		double hourlyRate = getHourlyWage(username);
		long minutesWorked = Duration.between(startTime, endTime).toMinutes();
		double hoursWorked = minutesWorked / 60.0;
		return hourlyRate * hoursWorked;
	}
}




