package festivalmanager.feslocation;

import java.util.Optional;

import org.springframework.data.util.Streamable;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.locationmanager.Location;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FeslocationManager {
    private final FeslocationRepository feslocationRepository;
    private final FestivalManager festivalManager;

    public FeslocationManager(@NotNull FeslocationRepository feslocationRepository, FestivalManager festivalManager) {
        this.feslocationRepository = feslocationRepository;
        this.festivalManager = festivalManager;
    }

    
    /** 
     * @param festival
     * @param location
     * @return Long
     * @throws IllegalArgumentException
     */
    public Long createFeslocation(Festival festival, Location location) throws IllegalArgumentException {
        if(festivalManager.locationStartValidation(festival, location).isEmpty() 
            && festivalManager.locationEndValidation(festival, location).isEmpty()) {
				Feslocation product = feslocationRepository.save(new Feslocation(festival, location));
				festivalManager.setLocation(location, festival);
				return product.getId();
		} else {
			throw new IllegalArgumentException("Location is already booked in timespan");
		}
    }
    
    public Streamable<Feslocation> findAll(){
            return feslocationRepository.findAll();
    }

	public Streamable<Feslocation> findByLocation(Location location) {
		return feslocationRepository.findAllByLocation(location);
	}

    public Optional<Feslocation> findByFestival(Festival festival) {
            return feslocationRepository.findByFestival(festival);
    }

    public Boolean locationAssigned(Festival festival){
        return feslocationRepository.findByFestival(festival).isPresent();
    }

    public void setLocation(Festival festival, Location location) throws IllegalArgumentException {
        if(festivalManager.locationStartValidation(festival, location).isEmpty() 
            && festivalManager.locationEndValidation(festival, location).isEmpty()) {
			findByFestival(festival).get().setLocation(location);
			festivalManager.setLocation(location, festival);
		} else {
			throw new IllegalArgumentException("Location is already booked in timespan");
		}
    }
}
