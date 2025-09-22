package festivalmanager.inventory;

import org.springframework.data.repository.CrudRepository;

import java.util.Optional;
import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.areas.Area;

public interface ItemRepository extends CrudRepository<Item, Long> {

	Optional<Item> findByNameAndFestivalAndArea(String name, Festival festival, Area area);
}
