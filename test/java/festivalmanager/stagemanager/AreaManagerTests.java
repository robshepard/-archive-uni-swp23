package festivalmanager.stagemanager;

import festivalmanager.festivals.Festival;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.areas.AreaManager;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
class AreaManagerTests {

	@Autowired
	AreaManager areaManager;

	@Autowired
	FestivalManager festivalManager;
	Long mockStageId, mockCateringId;
	Festival mockFestival;

	@BeforeEach
	void setup() {
		//The festival needs to Be saved first
		try{
		mockFestival = festivalManager.createFestival(new Festival());
		} catch(Exception e){}
		areaManager.deleteAllAreas();
		mockStageId = areaManager.createArea("Mainstage", mockFestival, "STAGE", 15000);
		mockCateringId = areaManager.createArea("Catering area I", mockFestival, "CATERING", 200);
	}

	@AfterEach
	void cleanup() {
		areaManager.deleteAllAreas();
	}

	@Test
	void createAreaFromScratchTest() {
		Long id = areaManager.createArea("Teststage", mockFestival, "STAGE", -1);
		assertThat(areaManager.readArea(id).getCapacity()).isEqualTo(0);
	}

	@Test
	void createAreaFromPremadeTest() {
		Area area = new Area("Smallstage", mockFestival, "STAGE", 100);
		Long id = areaManager.createArea(area);
		assertThat(areaManager.readArea(id).getName()).isEqualTo("Smallstage");
	}

	@Test
	void updateAreaNameTest() {
		areaManager.updateAreaName(mockStageId, "Resistance Stage");
		assertThat(areaManager.readArea(mockStageId).getName()).isEqualTo("Resistance Stage");
	}

	@Test
	void deleteAreaTest() {
		areaManager.deleteArea(mockStageId);
		assertThat(areaManager.areaIsPresent(mockStageId)).isFalse();
	}

	@Test
	void areaTypeTest() {
		areaManager.setAreaType(mockStageId, "Chill area");
		assertThat(areaManager.getAreaType(mockStageId)).isEqualTo("Chill area");
	}

	@Test
	void lockUnlockAreaTest() {
		areaManager.lockArea(mockStageId);
		assertThat(areaManager.isLocked(mockStageId)).isTrue();

		areaManager.unlockArea(mockStageId);
		assertThat(areaManager.isLocked(mockStageId)).isFalse();
	}

	@Test
	void readAllAreasTest() {
		Long areaCount = (long) areaManager.readAllAreas().toList().size();
		assertThat(areaCount == 2).isTrue();
	}

	@Test
	void modifyCapacityTest() {
		areaManager.setAreaCapacity(mockStageId, 9000);
		areaManager.setAreaCapacity(mockStageId, -1);
		assertThat(areaManager.getAreaCapacity(mockStageId)).isEqualTo(9000);
	}

	@Test
	void findAreaByFestival() {
		assertThat(areaManager.findByFestival(mockFestival).get().toList().get(0).getId())
			.isEqualTo(mockStageId);
	}
}
