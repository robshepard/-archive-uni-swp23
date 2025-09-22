package festivalmanager.stagemanager.artists;

import org.springframework.data.repository.CrudRepository;
import org.springframework.data.util.Streamable;

import java.util.Optional;

interface ArtistRepository extends CrudRepository<Artist, Long> {

	/**
	 * Re-declared {@link CrudRepository#findAll()} to return a {@link Streamable} instead of {@link Iterable}.
	 */
	@Override
	Streamable<Artist> findAll();
	Optional<Artist> findById(Long id);
}
