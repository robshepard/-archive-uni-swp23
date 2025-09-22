package festivalmanager.stagemanager.areas;

import festivalmanager.festivals.Festival;

import java.util.Optional;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

interface AreaRepository extends CrudRepository<Area, Long> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Area> findAll();
	Optional<Area> findByName(String name);
	Streamable<Area> findByFestival(Festival festival);
}
