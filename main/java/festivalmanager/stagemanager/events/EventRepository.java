package festivalmanager.stagemanager.events;

import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.artists.Artist;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.time.LocalDateTime;
import java.util.Optional;


interface EventRepository extends CrudRepository<Event, Long> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Event> findAll();

	Optional<Event> findByName(String name);

	Streamable<Event> findByArea(Area area);

	Streamable<Event> findByArtist(Artist artist);

	Streamable<Event> findByArtistAndStartTimeBetween(Artist artist, LocalDateTime startTime, LocalDateTime endTime);
	Streamable<Event> findByArtistAndEndTimeBetween(Artist artist, LocalDateTime startTime, LocalDateTime endTime);
}
