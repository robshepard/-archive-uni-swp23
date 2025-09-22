package festivalmanager.stagemanager.areas;


import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.events.EventManager;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * This is the business logic for {@link Area}s. and their repo.
 * @author Eliah Lohr
 */
@Service
@Transactional
public class AreaManager {
	private final AreaRepository areaRepository;

	private final EventManager eventManager;

	public AreaManager(@NotNull AreaRepository areaRepository, @NotNull EventManager eventManager) {
		this.areaRepository = areaRepository;
		this.eventManager = eventManager;
	}

	
	/** 
	 * @param id
	 * @return Boolean
	 */
	public Boolean areaIsPresent(@NotNull Long id) {
		return areaRepository.findById(id).isPresent();	//We fake unwrap if we found an area here
	}

	public Long createArea(@NotBlank String name, Festival festival, String type, Integer capacity) {
		Area product = areaRepository.save(new Area(name, festival, type, capacity));
		return product.getId();
	}

	public Long createArea(Area area){
		Area product = areaRepository.save(area);
		return product.getId();
	}

	public void updateAreaName(@NotNull Long id, String name) {
		Area dummy = readArea(id);
		dummy.updateName(name);
		areaRepository.save(dummy);
	}

	public Area readArea(@NotNull Long id) {
		return areaRepository.findById(id).get();
	}

	public Streamable<Area> readAllAreas() {
		return areaRepository.findAll();
	}

	public Streamable<Area> findByFestival(Festival festival) {
		return areaRepository.findByFestival(festival);
	}

	public void deleteArea(@NotNull Long id) {
		areaRepository.findById(id).ifPresent(area -> {
			eventManager.findByArea(area).forEach(
				event -> {eventManager.deleteEvent(event.getId());});
		});
		areaRepository.deleteById(id);
	}

	public void deleteAllAreas() {
		areaRepository.deleteAll();
	}

	public void lockArea(@NotNull Long id) {
		readArea(id).lock();
	}

	public void unlockArea(@NotNull Long id) {
		readArea(id).unlock();
	}

	public void toogleArea(@NotNull Long id){
		if (readArea(id).isLocked()) {
			unlockArea(id);
			return;
		}
		lockArea(id);
	}

	public Boolean isLocked(@NotNull Long id) {
		return readArea(id).isLocked();
	}

	public Integer getAreaCapacity(Long id) {
		return readArea(id).getCapacity();
	}

	public void setAreaCapacity(Long id, Integer maxCapacity) {
		readArea(id).setCapacity(maxCapacity);
	}

	public String getAreaType(Long id) {
		return readArea(id).getType();
	}

	public void setAreaType(Long id, String type) {
		readArea(id).setType(type);
	}
}
