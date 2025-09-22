package festivalmanager.stagemanager;

import festivalmanager.stagemanager.artists.Artist;
import festivalmanager.stagemanager.artists.ArtistManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class ArtistManagerTests {

	@Autowired
    ArtistManager artistManager;

	@BeforeEach
	void setup() {
		artistManager.deleteAllArtists();
	}

	@AfterEach
	void cleanup() {
		artistManager.deleteAllArtists();
	}

	@Test
	void testCreateArtist() {
		Long id = artistManager.createArtist(
			new Artist("Skipper the penguin", 2005.0)
		);
		assertThat(artistManager.findByID(id).isPresent()).isTrue();
	}

	@Test
	void testDeleteArtist() {
		Long id = artistManager.createArtist(
			new Artist("Skipper the penguin", 2005.0)
		);
		artistManager.deleteArtist(id);
		assertThat(artistManager.findByID(id).isPresent()).isFalse();
	}

	@Test
	void modifyArtistNameTest() {
		Long id = artistManager.createArtist(
			new Artist("Skipper the penguin", 2005.0)
		);
		artistManager.setArtistName(id, "Kowalski the penguin");
		assertThat(artistManager.findByID(id).get().getName()).isEqualTo("Kowalski the penguin");
	}

	@Test
	void salaryArtistTest() {
		Long id = artistManager.createArtist(
			new Artist("Skipper the penguin", 2005.0)
		);
		artistManager.setArtistSalary(id, 1234.0);
		assertThat(artistManager.getArtistSalary(id)).isEqualTo(1234.0);
	}

	@Test
	void readAllArtist() {
		artistManager.createArtist(new Artist("Skipper the penguin", 2005.0));
		artistManager.createArtist(new Artist("Private the penguin", 2005.0));
		artistManager.createArtist(new Artist("Zookeper", 2005.0));

		assertThat(artistManager.readAllArtist().toList().size()).isEqualTo(3);
	}
}
