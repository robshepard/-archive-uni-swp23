package festivalmanager.catering;

import org.springframework.data.repository.CrudRepository;
import java.util.List;
import java.util.Optional;

public interface ConsumableRepository extends CrudRepository<Consumable, ConsumableKey> {
	Optional<Consumable> findById(ConsumableKey id);
	List<Consumable> findByTypeAndFestivalId(String type, Long festivalId);
	void deleteById(ConsumableKey id);
	List<Consumable> findConsumablesByFestivalId(Long festivalId);
}
