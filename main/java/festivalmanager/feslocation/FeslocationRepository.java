package festivalmanager.feslocation;

import festivalmanager.festivals.Festival;

import java.util.Optional;

import festivalmanager.locationmanager.Location;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;
import java.util.List;
import festivalmanager.locationmanager.Location;


interface FeslocationRepository extends CrudRepository<Feslocation, Long> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Feslocation> findAll();
    Optional<Feslocation> findByFestival(Festival festival);
	Streamable<Feslocation> findAllByLocation(Location location);

}