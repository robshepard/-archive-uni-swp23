package festivalmanager.authmanager;

import festivalmanager.accounting.EmployeeWorkRecord;
import festivalmanager.accounting.EmployeeWorkRecordRepository;
import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import jakarta.transaction.Transactional;


import org.salespointframework.useraccount.Password;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.LocalDateTime;


/**
 * Handles all the Account creation and deletion for the Festivalmanager Application.
 * Also offers Methods for role assignment and username comparison
 */
@Component
@Transactional
public class AuthManagement {

	private final Role[] roles = {
		Role.of("FESTIVALDIRECTOR"),
		Role.of("CATERING"),
		Role.of("SECURITY"),
		Role.of("PLANNING"),
		Role.of("TICKETSALES"),
		Role.of("STAFF"),
		Role.of("MANAGER"),
		Role.of("CREATE_FESTIVALS") //Salespoint Unterstützt nicht Authorities ist dumm ahhh
	};
	private final UserAccountManagement userAccountManagement;
	private final AuthenticationRepository authenticationRepository;

	private final FestivalManager festivalManager;

	private final EmployeeWorkRecordRepository employeeWorkRecordRepository;

	AuthManagement(UserAccountManagement userAccountManagement, AuthenticationRepository authenticationRepository,
				   FestivalManager festivalManager, EmployeeWorkRecordRepository employeeWorkRecordRepository){
		Assert.notNull(userAccountManagement, "userAccountManagement must not be null!");
		Assert.notNull(authenticationRepository, "authenticationManagement must not be null!");
		Assert.notNull(festivalManager, "festivalManager must not be null!");
		this.userAccountManagement = userAccountManagement;
		this.authenticationRepository = authenticationRepository;
		this.festivalManager = festivalManager;
		this.employeeWorkRecordRepository = employeeWorkRecordRepository;
	}

	/**
	 * Assigns role in the account creation process based on what's picked in the frontend
	 */
	public Role roleAssignment(String role){
        return switch (role) {
            case "festivalDirector" -> roles[0];
            case "catering" -> roles[1];
            case "security" -> roles[2];
            case "planning" -> roles[3];
            case "ticketSales" -> roles[4];
            case "staff" -> roles[5];
			case "manager" -> roles[6];
			case "create_festivals" -> roles[7];
			default -> throw new IllegalStateException("Unexpected value: " + role);
		};
    }

	
	/**
	 * Adds a given role to the user found under the given username
	 *
	 * @param role
	 * @param username
	 */
	public void addRole(Role role, String username){
		Authentication auth = findAuthenticationByUserName(username);
		if(auth != null && auth.getUserAccount() != null){
			UserAccount user = auth.getUserAccount();
			user.add(role);
			userAccountManagement.save(user);
		}
	}

	/**
	 * Removes a given role from the user found under the given username
	 *
	 * @param role
	 * @param username
	 */
	public void removeRole(Role role, String username){
		Authentication auth = findAuthenticationByUserName(username);
		if(auth != null && auth.getUserAccount() != null){
			UserAccount user = auth.getUserAccount();
			user.remove(role);
			userAccountManagement.save(user);
		}
	}

	/**
	 * Checks if UserAccount usernames are the same, ignoring case considerations.
	 * <p>
	 * Returns true, when they are not the same and false if they are
	 */
	public boolean nameCheck(String username){
		for (UserAccount user: userAccountManagement.findAll()) {
            if (username.equalsIgnoreCase(user.getUsername())){
				return false;
			}
        }
		return true;
    }

	/**
	 * Actual creation of the useraccount, which is saved as an Authentication entity in the authenticationRepository
	 */
	public Authentication createAccount(Register registration, String role, Float rate,
										String firstname, String lastname) {

		UserAccount tempUser = userAccountManagement.create(registration.getUsername(),
			Password.UnencryptedPassword.of(
				registration.getPassword()), roleAssignment(role)
		);
		tempUser = tempUser.setFirstname(firstname);
		tempUser = tempUser.setLastname(lastname);

		Authentication temp = new Authentication(tempUser, rate,0);

		if(!temp.getUserAccount().getRoles().toList().contains(Role.of("MANAGER"))
			&& !temp.getUserAccount().getRoles().toList().contains(Role.of("PLANNING"))){
			userAccountManagement.disable(temp.getId());
		} else {
			tempUser.add(roleAssignment("create_festivals"));
			temp.setFestivalId(0L);
		}
		userAccountManagement.save(tempUser);

		return authenticationRepository.save(temp);

	}

	/**
	 * Deletes the Authentication entity and the corresponding UserAccount Entity from their respective repos
	 */
	public void deleteAccount(UserAccount.UserAccountIdentifier id) {
		userAccountManagement.delete(userAccountManagement.get(id).get());
		authenticationRepository.deleteById(id);
	}

	/**
	 * Returns the Authentication entity with the corresponding UserAccountIdentifier
	 *
	 * @param id
	 * @return
	 */
	public Authentication readAccount (UserAccount.UserAccountIdentifier id){
		return authenticationRepository.findById(id).get();
	}

	public Authentication findAuthenticationByUserName(String username) {
		return userAccountManagement.findByUsername(username)
			.flatMap(authenticationRepository::findByUserAccount)
			.orElse(null);
	}


	/**
	 * Edits the Authentication entity with the corresponding UserAccountIdentifier
	 *
	 * @param id
	 * @param username
	 * @param rate
	 * @param firstname
	 * @param lastname
	 */
	public void editAccount(UserAccount.UserAccountIdentifier id, String username, Float rate,
							String firstname, String lastname) {
		Authentication auth = authenticationRepository.findById(id).get();
		if(!username.isEmpty()) {
			auth.getUserAccount().setUsername(username);
		}
		if(Float.compare(rate, -1f) != 0) {
			auth.setRate(rate);
		}
		if(!firstname.isEmpty()) {
			auth.getUserAccount().setFirstname(firstname);
		}
		if(!lastname.isEmpty()) {
			auth.getUserAccount().setLastname(lastname);
		}
		authenticationRepository.save(auth);
	}

	/**
	 * Assigns the given festivalId to the Authentication found under the username
	 *
	 * @param festivalId
	 * @param username
	 */
	public void assignFestival(Long festivalId, String username) {
		Authentication temp = findAuthenticationByUserName(username);
		if(festivalId != -1L) {
				userAccountManagement.save(temp.getUserAccount().setEnabled(true));
				temp.setFestivalId(festivalId);
				authenticationRepository.save(temp);
		}
	}

	/**
	 * Gets the  festival assign to a user
	 *
	 * @param username
	 * @return
	 */

	public Streamable<Festival> getAssignedFestivals(String username) {
		for (Festival festival : festivalManager.readAllFestivals()) {
			if (festival.getId().equals(findAuthenticationByUserName(username).getFestivalId())
				&& (findAuthenticationByUserName(username).getFestivalId() != 0)){
					return Streamable.of(festival);
			}
		}
		return festivalManager.readAllFestivals();
	}

	/**
	 * Updates the work timespan for a user found under the given username
	 *
	 * @param username
	 * @param startTime
	 * @param endTime
	 */
	public void updateUserTimes(String username, LocalDateTime startTime, LocalDateTime endTime) {
		Authentication auth = findAuthenticationByUserName(username);
		if (auth != null) {
			auth.setStartTime(startTime);
			auth.setEndTime(endTime);
			authenticationRepository.save(auth);
		}
	}


	/**
	 * Calculates the wage of the user found under the given username
	 *
	 * @param username
	 * @return float totalWage
	 */
	public float calculateTotalWage(String username) {
		Iterable<EmployeeWorkRecord> records = employeeWorkRecordRepository.findByUsername(username);
		float totalWage = 0.0f;
		for (EmployeeWorkRecord record : records) {
			totalWage += record.getWage();
		}
		return totalWage;
	}
	Role[] getRoles(){
		return roles;
	}

	public Streamable<Authentication> findAll(){
		return authenticationRepository.findAll();
	}
}
