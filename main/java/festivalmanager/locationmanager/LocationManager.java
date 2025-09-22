package festivalmanager.locationmanager;


import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.jmolecules.ddd.annotation.Service;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

/**.
 * Location business logic.
 * Handles creating Locations and handeles the {@link LocationRepository}
 * @author Magnus Bergmann
 */
@Service
@Component
public class LocationManager {

	private final LocationRepository locationRepository;

	public LocationManager(LocationRepository locationRepository){
		this.locationRepository = locationRepository;
	}

	
	/** 
	 * @return Iterable<Location>
	 */
	public Iterable<Location> getAll(){
		return locationRepository.findAll();
	}

	public void saveLocation(@NotNull Location location){
		locationRepository.save(location);
	}

	public void deleteLocation(@NotNull Long id){
		getLocation(id).ifPresent(locationRepository::delete);
	}

	public Optional<Location> getLocation(@NotEmpty Long id){
		return locationRepository.findById(id);
	}

	public void updateLocation(@NotEmpty Long id, @Valid @NotNull LocationForm form){
		Optional<Location> res = getLocation(id);
		if(res.isPresent()){
			Location loc = res.get();
			loc.setName(form.getName());
			loc.setAddress(form.getAddress());
			loc.setContact(form.getContact());
			saveLocation(loc);
		}
	}

	public List<Location> searchByName(@NotEmpty @NotNull String name){
		return locationRepository.searchAllByName(name);
	}

}
