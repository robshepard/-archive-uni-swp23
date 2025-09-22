package festivalmanager.accounting;

import festivalmanager.catering.ConsumableKey;
import festivalmanager.catering.ItemSoldEvent;
import festivalmanager.ticketing.TicketSoldEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;

class AccountingEventHandlerTest {

	@Mock
	private FinanceCalc financeCalc;

	@Mock
	private TransactionRecordRepository transactionRecordRepository;

	private AccountingEventHandler eventHandler;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		eventHandler = new AccountingEventHandler(financeCalc, transactionRecordRepository);
	}

	@Test
	void testOnItemSold() {
		ConsumableKey consumableKey = new ConsumableKey("Item1", 1L);
		ItemSoldEvent soldEvent = new ItemSoldEvent(consumableKey, 5, 1L);
		Map<String, Object> itemDetails = new HashMap<>();
		itemDetails.put("sellingPrice", 20.0);
		itemDetails.put("buyingPrice", 15.0);
		itemDetails.put("totalProfit", 25.0);

		when(financeCalc.calculateItemDetails("Item1", 5, 1L)).thenReturn(itemDetails);

		eventHandler.onItemSold(soldEvent);

		verify(transactionRecordRepository).save(any(TransactionRecord.class));
	}

	@Test
	void testOnTicketSold() {
		TicketSoldEvent soldEvent = new TicketSoldEvent("customer", "Day", 50.0, 1L);

		eventHandler.onTicketSold(soldEvent);

		verify(transactionRecordRepository).save(any(TransactionRecord.class));
	}
}
