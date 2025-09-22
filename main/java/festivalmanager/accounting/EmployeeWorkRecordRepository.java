package festivalmanager.accounting;

import org.springframework.data.repository.CrudRepository;

public interface EmployeeWorkRecordRepository extends CrudRepository<EmployeeWorkRecord, Long> {
	Iterable<EmployeeWorkRecord> findByUsername(String username);

}
