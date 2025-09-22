package festivalmanager.infopoint;

import festivalmanager.festivals.FestivalManager;
import festivalmanager.infopoint.InfoPointController;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.ui.ExtendedModelMap;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
public class InfoPointControllerTests {
	@Autowired
	InfoPointController infoPointController;
	@Autowired
	FestivalManager festivalManager;
	ExtendedModelMap model;

	@BeforeEach
	void setup() {
		model = new ExtendedModelMap();
	}

	@AfterEach
	void cleanup() {
		festivalManager.deleteAllFestivals();
	}

	@Test
	void showFestivalSelectorTest() {
		assertThat(infoPointController.showFestivalSelector(model)).isEqualTo("infoPoint/infoFestivalSelector");
	}

	@Test
	void showsSpecificFestivalTest() {
		Long id = festivalManager.createFestival(
			"Electric Love 2024", LocalDateTime.now().truncatedTo(ChronoUnit.DAYS),
			LocalDateTime.now().plusDays(3).truncatedTo(ChronoUnit.DAYS)).getId();

		assertThat(infoPointController.showsSpecificFestival(id, model))
			.isEqualTo("infoPoint/infoSpecificFestival");
	}
}
