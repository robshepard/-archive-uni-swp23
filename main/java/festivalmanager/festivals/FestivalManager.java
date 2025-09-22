package festivalmanager.festivals;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;

import festivalmanager.locationmanager.Location;


@Service
public class FestivalManager {
    private final FestivalRepository festivalRepository;

	public FestivalManager(@NotNull FestivalRepository festivalRepository) {
		this.festivalRepository = festivalRepository;
	}

	
	/** 
	 * @param id
	 * @return Boolean
	 */
	public Boolean festivalIsPresent(@NotNull Long id) {
		return festivalRepository.findById(id).isPresent();	//We fake unwrap if we found an area here
	}

	public Festival createFestival(@NotBlank String name, LocalDateTime start, LocalDateTime end) {
		return festivalRepository.save(new Festival(name, start, end));
	}

    public Festival createFestival(@NotNull Festival festival) throws IllegalArgumentException {
		//date-validation here
		LocalDateTime now = LocalDateTime.now();
		if(festival.getEnd().isBefore(festival.getStart())
		|| festival.getStart().isBefore(now)) {
			throw new IllegalArgumentException("end-time before start-time");
		}
		return festivalRepository.save(festival);
	}

	public void setLocation(Location location, Festival festival) {
		festival.setLocation(location);
		festivalRepository.save(festival);
	}

	public Festival readFestival(Long id) {
		return festivalRepository.findById(id).get();
	}
	public Long festivalIdbyName(String name) {
		return festivalRepository.findByName(name).get().getId();
	}

    public Streamable<Festival> readAllFestivals() {
		return festivalRepository.findAll();
	}

	public Streamable<Festival> locationStartValidation(Festival festival, Location location){
		return festivalRepository.findByLocationAndStartBetween(location, festival.getStart(), festival.getEnd());
	}

	public Streamable<Festival> locationEndValidation(Festival festival, Location location){
		return festivalRepository.findByLocationAndEndBetween(location, festival.getStart(), festival.getEnd());
	}

	public void deleteFestival(@NotNull Festival festival){
		festivalRepository.delete(festival);
	}

	public void deleteAllFestivals() {
		festivalRepository.deleteAll();
	}
}
