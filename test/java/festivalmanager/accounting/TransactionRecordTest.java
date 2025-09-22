package festivalmanager.accounting;

import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class TransactionRecordTest {

	@Test
	void testTransactionRecordGettersAndSetters() {
		TransactionRecord record = new TransactionRecord();
		LocalDateTime testTime = LocalDateTime.now();

		record.setId(1L);
		record.setItemName("Item1");
		record.setQuantitySold(5);
		record.setTotalProfit(100.0);
		record.setTransactionTime(testTime);
		record.setSellingPrice(20.0);
		record.setBuyingPrice(15.0);
		record.setTransactionType("Catering");
		record.setCustomerName("Customer1");

		assertEquals(1L, record.getId());
		assertEquals("Item1", record.getItemName());
		assertEquals(5, record.getQuantitySold());
		assertEquals(100.0, record.getTotalProfit());
		assertEquals(testTime, record.getTransactionTime());
		assertEquals(20.0, record.getSellingPrice());
		assertEquals(15.0, record.getBuyingPrice());
		assertEquals("Catering", record.getTransactionType());
		assertEquals("Customer1", record.getCustomerName());
	}
}
