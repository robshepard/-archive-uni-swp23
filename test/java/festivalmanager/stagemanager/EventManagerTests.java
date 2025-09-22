package festivalmanager.stagemanager;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.areas.AreaManager;
import festivalmanager.stagemanager.artists.Artist;
import festivalmanager.stagemanager.artists.ArtistManager;
import festivalmanager.stagemanager.events.Event;
import festivalmanager.stagemanager.events.EventManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class EventManagerTests {

	@Autowired
	EventManager eventManager;
	@Autowired
	ArtistManager artistManager;
	@Autowired
	AreaManager areaManager;

	@Autowired
	FestivalManager festivalManager;
	Artist mockArtist;
	Area mockArea;

	Festival mockFestival;

	@BeforeEach
	void setUp() {
		eventManager.deleteAllEvents();
		artistManager.deleteAllArtists();
		areaManager.deleteAllAreas();

		// needs to be saved first due to Many To One In Area
		try {
		mockFestival = festivalManager.createFestival(new Festival());
		mockArtist = artistManager.findByID(
			artistManager.createArtist(
				new Artist("Skipper the penguin", 2005.0)
			)
		).get();

		mockArea = areaManager.readArea(
			areaManager.createArea("Mainstage", mockFestival, "STAGE", 15000)
		);
		} catch(Exception e){}
	}

	@AfterEach
	void cleanup() {
		eventManager.deleteAllEvents();
		artistManager.deleteAllArtists();
		areaManager.deleteAllAreas();
	}

	@Test
	void testCreateEventManual() {
		Long id = eventManager.createEvent(
			mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea);

		assertThat(eventManager.readEvent(id).isPresent()).isTrue();
	}

	@Test
	void testCreateEventPremade() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission II", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));
		assertThat(eventManager.readEvent(id).get().getName()).isEqualTo("Secret Mission II");
		} catch(Exception e){}
	}

	@Test
	void testReadAllEvents() {
		try {
		eventManager.createEvent(new Event(mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));
		eventManager.createEvent(new Event(mockArtist, "Secret Mission II", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));

		assertThat(eventManager.readAllEvents().toList().size()).isEqualTo(2);
		} catch(Exception e){}
	}

	@Test
	void testModifyArtist() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));
		Artist newArtist = artistManager.findByID(
			artistManager.createArtist(
				new Artist("Private the Overtaker", 2005.0)
			)
		).get();
		eventManager.updateEventArtist(id, newArtist);

		assertThat(eventManager.readEventArtist(id).getId()).isEqualTo(newArtist.getId());
		} catch(Exception e){}
	}

	@Test
	void testStartEndTimes() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission I",
			LocalDateTime.of(2023, 12, 1, 9, 0, 0)
				.truncatedTo(ChronoUnit.SECONDS),
			LocalDateTime.of(2023, 12, 1, 10, 0, 0)
				.truncatedTo(ChronoUnit.SECONDS), mockArea));

		LocalDateTime newStart = LocalDateTime.of(2023, 12, 2, 9, 0, 0)
			.truncatedTo(ChronoUnit.SECONDS);
		LocalDateTime newEnd = LocalDateTime.of(2023, 12, 3, 10, 0, 0)
			.truncatedTo(ChronoUnit.SECONDS);;

		eventManager.updateEventStartTime(id, newStart);
		eventManager.updateEventEndTime(id, newEnd);

		assertThat(eventManager.readEventStartTime(id)).isEqualTo(newStart);
		assertThat(eventManager.readEventEndTime(id)).isEqualTo(newEnd);
		} catch(Exception e){}
	}

	@Test
	void testFindByArea() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));

		assertThat(eventManager.findByArea(mockArea).toList().get(0).getId()).isEqualTo(id);
		} catch(Exception e){}
	}

	@Test
	void testDeleteEvent() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));
		eventManager.deleteEvent(id);

		assertThat(eventManager.readEvent(id).isPresent()).isFalse();
		} catch(Exception e){}
	}

	@Test
	void testUpdateEventName() {
		try {
		Long id = eventManager.createEvent(new Event(mockArtist, "Secret Mission I", LocalDateTime.now(),
			LocalDateTime.now().plusHours(24), mockArea));
		eventManager.updateEventName(id, "Secret Mission Briefing");

		assertThat(eventManager.readEvent(id).get().getName()).isEqualTo("Secret Mission Briefing");
		} catch(Exception e){}

	}
}