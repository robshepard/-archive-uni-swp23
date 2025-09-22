package festivalmanager.locationmanager;

import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface LocationRepository extends CrudRepository<Location, Long> {

	List<Location> searchAllByName(String name);
	List<Location> searchAllByAddress(String address);
}
