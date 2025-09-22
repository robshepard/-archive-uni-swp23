package festivalmanager.authmanager;

import org.salespointframework.useraccount.UserAccount;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.Optional;


public interface AuthenticationRepository extends CrudRepository<Authentication, UserAccount.UserAccountIdentifier>{
	@Override
	Streamable<Authentication> findAll();

	Optional<Authentication> findByUserAccount(UserAccount userAccount);
}
 