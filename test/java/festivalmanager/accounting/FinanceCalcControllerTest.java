package festivalmanager.accounting;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.ticketing.Ticket;
import festivalmanager.ticketing.TicketingManagement;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.util.Streamable;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.Model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
class FinanceCalcControllerTest {

	@Mock
	private FinanceCalc financeCalc;
	@Mock
	private AuthManagement authManagement;
	@Mock
	private TransactionRecordRepository transactionRecordRepository;
	@Mock
	private TicketingManagement ticketingManagement;
	@Mock
	private EmployeeWorkRecordRepository employeeWorkRecordRepository;

	@Mock
	private Model model;

	@InjectMocks
	private FinanceCalcController controller;

	private MockMvc mockMvc;

	@BeforeEach
	void setUp() {
		mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
		ReflectionTestUtils.setField(controller, "ticketingManagement", ticketingManagement);

		// Mock the return value for ticketingManagement.findAll()
		Streamable<Ticket> mockTickets = Streamable.of(new ArrayList<>()); // Adjust as needed
		when(ticketingManagement.findAll()).thenReturn(mockTickets);

		Streamable<Authentication> mockAuthentications = Streamable.of(new ArrayList<>());
		when(authManagement.findAll()).thenReturn(mockAuthentications);
	}


	@Test
	void testShowAccountingOverviewPage() throws Exception {
		mockMvc.perform(get("/accounting"))
			.andExpect(status().isOk())
			.andExpect(view().name("accounting/accountingOverview"));
	}

	@Test
	void testShowAccountingCateringPage() throws Exception {
		Long festivalId = 1L; // Example festival ID
		List<TransactionRecord> transactionRecords = new ArrayList<>(); // Mocked list of TransactionRecords

		when(transactionRecordRepository.findTransactionRecordByFestivalId(festivalId)).thenReturn(transactionRecords);

		mockMvc.perform(get("/accounting/catering")
				.sessionAttr("activeFestivalId", festivalId))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("transactions", "totalProfit"))
			.andExpect(view().name("accounting/accountingCatering"));

		verify(transactionRecordRepository).findTransactionRecordByFestivalId(festivalId);
	}

	@Test
	void testShowAccountingTicketingPage() throws Exception {
		Long activeFestivalId = 1L;

		// Mock the response from the repository
		when(transactionRecordRepository.findTransactionRecordByFestivalId(activeFestivalId))
			.thenReturn(Collections.emptyList());

		mockMvc.perform(get("/accounting/ticketing")
				.sessionAttr("activeFestivalId", activeFestivalId)) // Set the session attribute
			.andExpect(status().isOk())
			.andExpect(view().name("accounting/accountingTicketing"));

		verify(transactionRecordRepository, times(1)).findTransactionRecordByFestivalId(activeFestivalId);
	}


	@Test
	void testShowAccountingEmployeesPage() throws Exception {
		mockMvc.perform(get("/accounting/employees"))
			.andExpect(status().isOk())
			.andExpect(view().name("accounting/accountingEmployees"));
	}

	@Test
	void testCalculateWage() throws Exception {
		LocalDateTime startTime = LocalDateTime.of(2024, 1, 10, 8, 0);
		LocalDateTime endTime = LocalDateTime.of(2024, 1, 10, 18, 0);
		Long activeFestivalId = 1L; // Example active festival ID

		MockHttpSession mockSession = new MockHttpSession();
		mockSession.setAttribute("activeFestivalId", activeFestivalId);

		mockMvc.perform(post("/calculateWage")
				.param("username", "user")
				.param("startTime", startTime.toString())
				.param("endTime", endTime.toString())
				.session(mockSession))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl("/accounting/employees"));

		verify(financeCalc).calculateWage(eq("user"), eq(startTime), eq(endTime));
	}







	@Test
	void testCalculateCost() throws Exception {
		Long festivalId = 1L; // Assuming an active festival ID is needed
		mockMvc.perform(post("/calculateCost")
				.param("itemName", "item")
				.param("quantity", "5")
				.sessionAttr("activeFestivalId", festivalId)) // Set the festival ID in session
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/accounting/catering"));

		verify(financeCalc).calculateItemDetails(anyString(), anyInt(), eq(festivalId));
	}


	@Test
	void testDeleteTransaction() throws Exception {
		mockMvc.perform(post("/deleteTransaction/1"))
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/accounting/catering"));

		verify(transactionRecordRepository).deleteById(anyLong());
	}
	@Test
	void testCalculateTotalEmployeeWages() throws Exception {
		// Mocking the findAll method to return a list of Authentication objects
		List<Authentication> auths = List.of(new Authentication());
		when(authManagement.findAll()).thenReturn(Streamable.of(auths));

		// Perform the action and verify the result
		mockMvc.perform(get("/accounting"))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dailyTotals"));
	}
	@Test
	void testCalculateWageInvalidInput() throws Exception {
		mockMvc.perform(post("/calculateWage")
				.param("username", "user")
				.param("startTime", "2024-01-10T08:00:00") // example start time
				.param("endTime", "2024-01-10T18:00:00"))  // example end time
			.andExpect(status().isOk()) // Expecting a successful response
			.andExpect(view().name("accounting/accountingEmployees")); // Verifying the view name
	}


	@Test
	void testCalculateCostErrorPath() throws Exception {
		mockMvc.perform(post("/calculateCost")
					.param("itemName", "item")
					.param("quantity", "5")

			)
			.andExpect(status().is3xxRedirection())
			.andExpect(redirectedUrl("/accounting/catering"));
	}
	@Test
	void testShowAccountingCateringPageWithDifferentFestivalId() throws Exception {
		// Test with activeFestivalId as 0
		mockMvc.perform(get("/accounting/catering")
				.sessionAttr("activeFestivalId", 0L))
			.andExpect(status().isOk())
			.andExpect(view().name("accounting/accountingCatering"));

		// Test with activeFestivalId as null
		mockMvc.perform(get("/accounting/catering"))
			.andExpect(status().isOk())
			.andExpect(view().name("accounting/accountingCatering"));
	}
	@Test
	void testShowAccountingOverviewPageWithTransactions() throws Exception {
		// Mock activeFestivalId
		Long activeFestivalId = 1L;

		// Create sample TransactionRecords for Catering and Ticketing
		TransactionRecord cateringTransaction = new TransactionRecord();
		cateringTransaction.setTransactionType("Catering");
		cateringTransaction.setBuyingPrice(10.0);
		cateringTransaction.setSellingPrice(15.0);
		cateringTransaction.setQuantitySold(2);
		cateringTransaction.setTransactionTime(LocalDate.now().atStartOfDay());

		TransactionRecord ticketingTransaction = new TransactionRecord();
		ticketingTransaction.setTransactionType("Ticketing");
		ticketingTransaction.setBuyingPrice(20.0);
		ticketingTransaction.setQuantitySold(3);
		ticketingTransaction.setTransactionTime(LocalDate.now().atStartOfDay());

		List<TransactionRecord> transactions = Arrays.asList(cateringTransaction, ticketingTransaction);
		when(transactionRecordRepository.findAll()).thenReturn(transactions);

		// Create sample Tickets
		Ticket ticket = new Ticket();
		ticket.setTicketPrice(50.0);
		ticket.setSaleDate(LocalDateTime.now()); // Corrected to use LocalDateTime

		Streamable<Ticket> mockTickets = Streamable.of(Arrays.asList(ticket));
		when(ticketingManagement.findAll()).thenReturn(mockTickets);

		// Perform the test
		mockMvc.perform(get("/accounting").sessionAttr("activeFestivalId", activeFestivalId))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dailyTotals"))
			.andExpect(view().name("accounting/accountingOverview"));

		// Optionally, verify interactions with mocks if necessary
		verify(transactionRecordRepository).findAll();
		verify(ticketingManagement).findAll();
	}
	@Test
	void testShowAccountingOverviewPageWithMixedTransactions() throws Exception {
		// Mock activeFestivalId
		Long activeFestivalId = 1L;

		// Create sample TransactionRecords for Catering and Ticketing
		TransactionRecord cateringTransaction = new TransactionRecord();
		cateringTransaction.setTransactionType("Catering");
		cateringTransaction.setBuyingPrice(10.0);
		cateringTransaction.setSellingPrice(15.0);
		cateringTransaction.setQuantitySold(2);
		cateringTransaction.setTransactionTime(LocalDateTime.now());

		TransactionRecord ticketingTransaction = new TransactionRecord();
		ticketingTransaction.setTransactionType("Ticketing");
		ticketingTransaction.setBuyingPrice(20.0);
		ticketingTransaction.setQuantitySold(3);
		ticketingTransaction.setTransactionTime(LocalDateTime.now());

		List<TransactionRecord> transactions = Arrays.asList(cateringTransaction, ticketingTransaction);
		when(transactionRecordRepository.findAll()).thenReturn(transactions);

		// Create sample Tickets
		Ticket ticket = new Ticket();
		ticket.setTicketPrice(50.0);
		ticket.setSaleDate(LocalDateTime.now());

		Streamable<Ticket> mockTickets = Streamable.of(Arrays.asList(ticket));
		when(ticketingManagement.findAll()).thenReturn(mockTickets);

		// Perform the test
		mockMvc.perform(get("/accounting").sessionAttr("activeFestivalId", activeFestivalId))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dailyTotals"))
			.andExpect(view().name("accounting/accountingOverview"));

		// Optionally, verify interactions with mocks if necessary
		verify(transactionRecordRepository).findAll();
		verify(ticketingManagement).findAll();
	}
	@Test
	void testShowAccountingOverviewPageWithComprehensiveData() throws Exception {
		Long activeFestivalId = 1L; // Example festival ID

		// Create a variety of TransactionRecord objects
		List<TransactionRecord> transactionRecords = Arrays.asList(
			createTransactionRecord("Catering", 10.0, 15.0, 2, LocalDate.now().minusDays(1)),
			createTransactionRecord("Ticketing", 20.0, 0.0, 1, LocalDate.now()),
			createTransactionRecord("Catering", 12.0, 16.0, 3, LocalDate.now())
			// Add more as needed
		);

		// Create a variety of Ticket objects
		List<Ticket> tickets = Arrays.asList(
			createTicket(30.0, LocalDate.now().minusDays(1).atStartOfDay()),
			createTicket(40.0, LocalDate.now().atStartOfDay())
			// Add more as needed
		);

		// Mock repository responses
		when(transactionRecordRepository.findAll()).thenReturn(transactionRecords);
		when(ticketingManagement.findAll()).thenReturn(Streamable.of(tickets));

		// Perform the test
		mockMvc.perform(get("/accounting").sessionAttr("activeFestivalId", activeFestivalId))
			.andExpect(status().isOk())
			.andExpect(model().attributeExists("dailyTotals"))
			.andExpect(view().name("accounting/accountingOverview"));

		// Optionally, verify interactions with mocks if necessary
		verify(transactionRecordRepository).findAll();
		verify(ticketingManagement).findAll();
	}

	private TransactionRecord createTransactionRecord(String type, double buyingPrice, double sellingPrice, int quantity, LocalDate date) {
		TransactionRecord tr = new TransactionRecord();
		tr.setTransactionType(type);
		tr.setBuyingPrice(buyingPrice);
		tr.setSellingPrice(sellingPrice);
		tr.setQuantitySold(quantity);
		tr.setTransactionTime(date.atStartOfDay());
		return tr;
	}

	private Ticket createTicket(double price, LocalDateTime saleDate) {
		Ticket ticket = new Ticket();
		ticket.setTicketPrice(price);
		ticket.setSaleDate(saleDate);
		return ticket;
	}



}
