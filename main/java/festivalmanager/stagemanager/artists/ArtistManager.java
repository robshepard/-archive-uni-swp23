package festivalmanager.stagemanager.artists;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import festivalmanager.stagemanager.events.EventManager;

import java.util.Optional;


/**
 * This is the business logic for {@link Artist}s. and their repo.
 */
@Service
@Transactional
public class ArtistManager {
    private final ArtistRepository artistRepository;
	private final EventManager eventManager;

    public ArtistManager(ArtistRepository artistRepository, EventManager eventManager){
        this.artistRepository=artistRepository;
		this.eventManager=eventManager;
    }

    
	/** 
	 * @param name
	 * @param salary
	 * @return Long
	 */
	public Long createArtist(String name, Double salary) {
        Artist product = artistRepository.save(new Artist(name, salary));
		return product.getId();
    }

    public Long createArtist(Artist artist) {
        Artist product = artistRepository.save(artist);
		return product.getId();
    }

    public Optional<Artist> findByID(Long id){
        return artistRepository.findById(id);
    }

    public Streamable<Artist> readAllArtist() {
		return artistRepository.findAll();
	}

	public void deleteArtist(Artist artist) throws IllegalArgumentException{
		if(!eventManager.findByArtist(artist).isEmpty()){
			throw new IllegalArgumentException("Artist is booked");
		}
		artistRepository.deleteById(artist.getId());
	}

	public void deleteArtist(Long id) {
		artistRepository.deleteById(id);
	}

	public void deleteAllArtists() {
		artistRepository.deleteAll();
	}

	public void setArtistSalary(Long id, Double salary) {
		findByID(id).get().setSalary(salary);
	}

	public Double getArtistSalary(Long id) {
		return findByID(id).get().getSalary();
	}

	public void setArtistName(Long id, String name) {
		findByID(id).get().setName(name);
	}

	public String getArtistName(Long id) {
		return findByID(id).get().getName();
	}
 }
