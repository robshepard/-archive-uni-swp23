package festivalmanager.festivals;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.Optional;
import java.time.LocalDateTime;
import festivalmanager.locationmanager.Location;


interface FestivalRepository extends CrudRepository<Festival, Long> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Festival> findAll();

	Optional<Festival> findByName(String name);

	Streamable<Festival> findByLocation(Location location);

	Streamable<Festival> findByLocationAndStartBetween(Location location, LocalDateTime start, LocalDateTime end);

	Streamable<Festival> findByLocationAndEndBetween(Location location, LocalDateTime start, LocalDateTime end);
}