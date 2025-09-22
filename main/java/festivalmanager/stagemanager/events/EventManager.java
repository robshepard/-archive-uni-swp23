package festivalmanager.stagemanager.events;

import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.artists.Artist;

import org.springframework.data.util.Streamable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

/**
 * This is the business logic for {@link Event}s. and their repo.
 */
@Service
@Transactional
public class EventManager {
	private final EventRepository eventRepository;

	EventManager(EventRepository eventRepository) {
		this.eventRepository = eventRepository;
	}

	
	/** 
	 * @param artist
	 * @param name
	 * @param startTime
	 * @param endTime
	 * @param area
	 * @return Long
	 */
	public Long createEvent(Artist artist, String name,
				 LocalDateTime startTime, LocalDateTime endTime, Area area) {
		Event product = eventRepository.save(new Event(artist, name, startTime, endTime, area));
		return product.getId();
	}

	public Long createEvent (Event event) throws IllegalArgumentException{
		//check if start before end and if other event at same time in same area
		//check if artist is used at the same time allready
		if(event.getEndTime().isBefore(event.getStartTime()) 
		|| event.getStartTime().isBefore(event.getArea().getFestival().getStart()) 
		|| event.getEndTime().isAfter(event.getArea().getFestival().getEnd())){
			throw new IllegalArgumentException("End-Time before Start-Time");
		}
		if(eventRepository.findByArtistAndStartTimeBetween(
				event.getArtist(), event.getStartTime(), event.getEndTime()).isEmpty()
			&& eventRepository.findByArtistAndEndTimeBetween(
				event.getArtist(), event.getStartTime(), event.getEndTime()).isEmpty()
		) {
			Event product = eventRepository.save(event);
			return product.getId();
		} else {
			throw new IllegalArgumentException("Artist already in use");
		}
	}

	public Streamable<Event> readAllEvents() {
		return eventRepository.findAll();
	}

	public Streamable<Event> findByArea(Area area) {
		return eventRepository.findByArea(area);
	}

	public Streamable<Event> findByArtist(Artist artist) {
		return eventRepository.findByArtist(artist);
	}

	public void deleteEvent(Long id) {
		eventRepository.deleteById(id);
	}

	public Optional<Event> readEvent(Long id) {
		return eventRepository.findById(id);
	}

	public void updateEventName(Long id, String name) {
		Optional<Event> event = eventRepository.findById(id);
		if(event.isPresent()) {
			event.get().setName(name);
		}
	}

	public void deleteAllEvents() {
		eventRepository.deleteAll();
	}

	public void updateEventArtist(Long eventId, Artist artist) {
		readEvent(eventId).get().setArtist(artist);
	}

	public Artist readEventArtist(Long eventId) {
		return readEvent(eventId).get().getArtist();
	}

	public LocalDateTime readEventStartTime(Long eventId) {
		return readEvent(eventId).get().getStartTime();
	}

	public void updateEventStartTime(Long eventId, LocalDateTime dateTime) {
		readEvent(eventId).get().setStartTime(dateTime);
	}

	public LocalDateTime readEventEndTime(Long eventId) {
		return readEvent(eventId).get().getEndTime();
	}

	public void updateEventEndTime(Long eventId, LocalDateTime dateTime) {
		readEvent(eventId).get().setEndTime(dateTime);
	}
}
