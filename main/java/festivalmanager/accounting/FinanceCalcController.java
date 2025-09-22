package festivalmanager.accounting;

import festivalmanager.authmanager.AuthManagement;
import festivalmanager.authmanager.Authentication;
import festivalmanager.ticketing.Ticket;
import festivalmanager.ticketing.TicketingManagement;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.util.Streamable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

@Controller
@PreAuthorize("hasAnyRole('ROLE_MANAGER','ROLE_PLANNING')")
public class FinanceCalcController {

    private final FinanceCalc financeCalc;
    private final AuthManagement authManagement;
	private final TicketingManagement ticketingManagement;
	private final TransactionRecordRepository transactionRecordRepository;

	private EmployeeWorkRecordRepository employeeWorkRecordRepository;


	@Autowired
    public FinanceCalcController(FinanceCalc financeCalc, AuthManagement authManagement,
								 TransactionRecordRepository transactionRecordRepository,
								 TicketingManagement ticketingManagement, EmployeeWorkRecordRepository employeeWorkRecordRepository) {
        this.financeCalc = financeCalc;
        this.authManagement = authManagement;
		this.transactionRecordRepository = transactionRecordRepository;
		this.ticketingManagement = ticketingManagement;
		this.employeeWorkRecordRepository = employeeWorkRecordRepository;
	}

	
	/** 
	 * @param model
	 * @param session
	 * @return String
	 */
	@GetMapping("/accounting")
	public String showAccountingOverviewPage(Model model, HttpSession session) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

		// Fetch catering and other transactions
		List<TransactionRecord> transactions = StreamSupport.stream(
				transactionRecordRepository.findAll().spliterator(), false
			)
			.filter(tr -> tr.getFestivalId() != null
				&& (
					activeFestivalId == null
						|| activeFestivalId == 0
						|| tr.getFestivalId().equals(activeFestivalId)
				)
			)
			.collect(Collectors.toList());

		// Fetch ticketing transactions
		Streamable<Ticket> allTickets = ticketingManagement.findAll();
		List<Ticket> tickets = allTickets.stream()
			.filter(ticket -> ticket.getFestivalId() != null
				&& (
					activeFestivalId == null
					|| activeFestivalId == 0
					|| ticket.getFestivalId().equals(activeFestivalId)
				)
			)
			.collect(Collectors.toList());

		// Combine and group transactions by date
		Map<LocalDate, List<Object>> combinedTransactionsByDate = new HashMap<>();
		transactions.forEach(tr -> combinedTransactionsByDate
			.computeIfAbsent(tr.getTransactionTime().toLocalDate(), k -> new ArrayList<>()).add(tr));
		tickets.forEach(ticket -> combinedTransactionsByDate
			.computeIfAbsent(ticket.getSaleDate().toLocalDate(), k -> new ArrayList<>()).add(ticket));

		// Calculate spendings and returns for each day
		Map<String, Map<String, Double>> dailyTotals =
			calculateDailyTotals(combinedTransactionsByDate, activeFestivalId);

		model.addAttribute("dailyTotals", dailyTotals);
		return "accounting/accountingOverview";
	}

	/**
	 *
	 * @param combinedTransactionsByDate
	 * @param activeFestivalId
	 * @return
	 * a method that returns the sales in catering and ticketing and wages to display information in the overview
	 */
	private Map<String, Map<String, Double>> calculateDailyTotals(
							Map<LocalDate, List<Object>> combinedTransactionsByDate, Long activeFestivalId) {
		Map<String, Map<String, Double>> dailyTotals = new HashMap<>();

		combinedTransactionsByDate.forEach((date, transactions) -> {
			double cateringSpendings = 0.0;
			double ticketingSpendings = 0.0;
			double cateringReturns = 0.0;
			double ticketingReturns = 0.0;

			for (Object obj : transactions) {
				if (obj instanceof TransactionRecord) {
					TransactionRecord tr = (TransactionRecord) obj;
					if ("Catering".equals(tr.getTransactionType())) {
						cateringSpendings += tr.getBuyingPrice() * tr.getQuantitySold();
						cateringReturns += tr.getSellingPrice() * tr.getQuantitySold()
							- tr.getBuyingPrice() * tr.getQuantitySold();
					} else if ("Ticketing".equals(tr.getTransactionType())) {
						ticketingSpendings += tr.getBuyingPrice() * tr.getQuantitySold();
					}
				} else if (obj instanceof Ticket) {
					Ticket ticket = (Ticket) obj;
					ticketingReturns += ticket.getTicketPrice(); // Assuming all tickets are for ticketing returns
				}
			}

			dailyTotals.put(date.toString(), Map.of(
				"cateringSpendings", cateringSpendings,
				"ticketingSpendings", ticketingSpendings,
				"cateringReturns", cateringReturns,
				"ticketingReturns", ticketingReturns
			));
		});

		double totalEmployeeWages = calculateTotalEmployeeWages(activeFestivalId);
		dailyTotals.put("totalEmployeeWages", Map.of("employeeWages", totalEmployeeWages));

		return dailyTotals;
	}

	/**
	 * ca
	 */
	private double calculateTotalEmployeeWages(Long activeFestivalId) {
		return StreamSupport.stream(employeeWorkRecordRepository.findAll().spliterator(), false)
			.filter(record -> activeFestivalId == null || activeFestivalId == 0
				|| activeFestivalId.equals(record.getFestivalId()))
			.mapToDouble(EmployeeWorkRecord::getWage)
			.sum();
	}

	@GetMapping("/accounting/catering")
	public String showAccountingCateringPage(Model model, HttpSession session) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

		List<TransactionRecord> transactions;
		if (activeFestivalId != null && activeFestivalId != 0) { // 0 for 'All Festivals'
			transactions = transactionRecordRepository
				.findTransactionRecordByFestivalId(activeFestivalId)
				.stream()
				.filter(t -> "Catering".equals(t.getTransactionType()))
				.collect(Collectors.toList());
		} else {
			transactions = StreamSupport.stream(transactionRecordRepository.findAll().spliterator(), false)
				.filter(t -> "Catering".equals(t.getTransactionType()))
				.collect(Collectors.toList());
		}

		double totalProfit = transactions.stream()
			.mapToDouble(TransactionRecord::getTotalProfit)
			.sum();

		model.addAttribute("transactions", transactions);
		model.addAttribute("totalProfit", totalProfit);

		return "accounting/accountingCatering";
	}


	@GetMapping("/accounting/ticketing")
	public String showAccountingTicketingPage(Model model, HttpSession session) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

		List<TransactionRecord> transactions;
		if (activeFestivalId != null && activeFestivalId != 0) { // 0 for 'All Festivals'
			transactions = transactionRecordRepository
				.findTransactionRecordByFestivalId(activeFestivalId)
				.stream()
				.filter(t -> "Ticketing".equals(t.getTransactionType()))
				.collect(Collectors.toList());
		} else {
			transactions = StreamSupport.stream(transactionRecordRepository.findAll().spliterator(), false)
				.filter(t -> "Ticketing".equals(t.getTransactionType()))
				.collect(Collectors.toList());
		}

		double totalProfit = transactions.stream()
			.mapToDouble(TransactionRecord::getSellingPrice)
			.sum();

		model.addAttribute("ticketingTransactions", transactions);
		model.addAttribute("totalProfit", totalProfit);

		return "accounting/accountingTicketing";
	}



	@GetMapping("/accounting/employees")
	public String showAccountingEmployeesPage(Model model, HttpSession session) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");
		Iterable<EmployeeWorkRecord> workRecords;

		if (activeFestivalId != null && activeFestivalId != 0) { // A specific festival is selected
			workRecords = StreamSupport.stream(employeeWorkRecordRepository.findAll().spliterator(), false)
				.filter(record -> activeFestivalId.equals(record.getFestivalId()))
				.collect(Collectors.toList());
		} else { // 'All Festivals' or no festival is selected
			workRecords = employeeWorkRecordRepository.findAll();
		}

		model.addAttribute("workRecords", workRecords);

		// Calculate and add total employee cost for the displayed records
		double totalEmployeeCost = StreamSupport.stream(workRecords.spliterator(), false)
			.mapToDouble(EmployeeWorkRecord::getWage)
			.sum();

		model.addAttribute("totalEmployeeCost", totalEmployeeCost);

		return "accounting/accountingEmployees";
	}


	/**
	 *
	 *
	 * @param username
	 * @param startTime
	 * @param endTime
	 * @param model
	 * @param session
	 * @returns employee wages calculted by the minute
	 */

	@PostMapping("/calculateWage")
	public String calculateWage(@RequestParam String username,
								@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
								@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
								Model model, HttpSession session) {

		if (endTime.isBefore(startTime)) {
			model.addAttribute("wageMessage", "Error: End time must be after start time.");
			return "accounting/accountingEmployees";
		}

		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");
		if (activeFestivalId == null) {
			model.addAttribute("wageMessage", "Error: No active festival selected.");
			return "accounting/accountingEmployees";
		}

		double wage = financeCalc.calculateWage(username, startTime, endTime);
		double formattedWage = Math.round(wage * 100.0) / 100.0;
		EmployeeWorkRecord record = new EmployeeWorkRecord();
		record.setUsername(username);
		record.setStartTime(startTime);
		record.setEndTime(endTime);
		record.setWage(formattedWage);
		record.setFestivalId(activeFestivalId); // Set the festival ID

		employeeWorkRecordRepository.save(record);
		authManagement.updateUserTimes(username, startTime, endTime);

		return "redirect:/accounting/employees";
	}


	@PostMapping("/calculateCost")
	public String calculateCost(@RequestParam String itemName, @RequestParam int quantity,
								HttpSession session, Model model) {
		Long activeFestivalId = (Long) session.getAttribute("activeFestivalId");

		if (activeFestivalId == null) {
			model.addAttribute("error", "No active festival selected.");
			return "redirect:/accounting/catering";
		}

		try {
			Map<String, Object> itemDetails = financeCalc.calculateItemDetails(itemName, quantity, activeFestivalId);
			model.addAttribute("itemDetails", itemDetails);
		} catch (RuntimeException e) {
			model.addAttribute("error", e.getMessage());
		}
		return "redirect:/accounting/catering";
	}

	@PostMapping("/deleteTransaction/{id}")
	public String deleteTransaction(@PathVariable Long id) {
		transactionRecordRepository.deleteById(id);
		return "redirect:/accounting/catering";
	}

	@PostMapping("accounting/setActiveFestival")
	public String updateSelectedFestivalOverview(
		@RequestParam(value = "newSelectedFestivalId", required = false) Long newSelectedFestivalId, Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
			return "redirect:/accounting";
	}

	@PostMapping("accounting/{subsite}/setActiveFestival")
	public String updateSelectedFestivalSubsite(
												@RequestParam(value = "newSelectedFestivalId",
													required = false) Long newSelectedFestivalId,
												@PathVariable String subsite, Model model) {
		if(newSelectedFestivalId != null) {
			// Set the user-specific variable
			((HttpSession) model.getAttribute("currentSession"))
				.setAttribute("activeFestivalId", newSelectedFestivalId);
		}
		return "redirect:/accounting/" + subsite;
	}
}
