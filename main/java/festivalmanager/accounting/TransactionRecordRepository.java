package festivalmanager.accounting;

import org.springframework.data.repository.CrudRepository;

import java.util.List;


public interface TransactionRecordRepository extends CrudRepository<TransactionRecord, Long> {

	@Override
	Iterable<TransactionRecord> findAll();
	void deleteById(Long id);
	List<TransactionRecord> findTransactionRecordByFestivalId(Long festivalId);

}
