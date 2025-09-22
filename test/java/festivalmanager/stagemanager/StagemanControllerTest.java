package festivalmanager.stagemanager;

import festivalmanager.festivals.FestivalController;
import festivalmanager.festivals.FestivalManager;
import festivalmanager.stagemanager.areas.Area;
import festivalmanager.stagemanager.areas.AreaManager;
import festivalmanager.stagemanager.artists.ArtistManager;
import festivalmanager.stagemanager.events.EventManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.mockito.Mockito.mock;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc(addFilters = false)
class StagemanControllerTest {

	private MockMvc mockMvc;
	private Model model;

	@InjectMocks
	StagemanController stagemanController;

	@InjectMocks
	FestivalController festivalController;

	@Mock
	FestivalManager festivalManager;
	@Mock
	AreaManager areaManager;
	@Mock
	EventManager eventManager;

	@Mock
	ArtistManager artistManager;

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders.standaloneSetup(stagemanController).build();
	}

	@Test
	void showAreasEventList() throws Exception {
		mockMvc.perform(get("/stagemanager/events"))
			.andExpect(status().isOk())
			.andExpect(view().name("stagemanager"));
	}

	@Test
	void updateEventName() throws Exception {
		mockMvc.perform(put("/stagemanager/updateEventName", 1, "Testname"))
			.andExpect(status().isOk());
	}

	@Test
	void createEventInAreaInFestival() {
		model = new ExtendedModelMap();

		FestivalController.FestivalContents mockFestivalContents = mock(FestivalController.FestivalContents.class);
		festivalController.createFestival(model, mockFestivalContents);
		StagemanController.AreaContents mockAreaContents = mock(StagemanController.AreaContents.class);
		StagemanController.EventContents mockEventContents = mock(StagemanController.EventContents.class);

		stagemanController.createAreaInFestival(
			festivalManager.readFestival(festivalManager.festivalIdbyName("Mock Festival")),
			"Mock Area",
			null, null,
			mockAreaContents
			);

		String returnedView = stagemanController.createEvent(
			areaManager.readArea(1L),
			model,
			mockEventContents
		);

		assertThat(returnedView).isEqualTo("redirect:/stagemanager/area/{area}");
	}

	@Test
	void showFestivalsAreaList() {
		model = new ExtendedModelMap();

		FestivalController.FestivalContents mockFestivalContents = mock(FestivalController.FestivalContents.class);
		festivalController.createFestival(model, mockFestivalContents);

		String returnedView = stagemanController.showFestivalsAreaList(
			festivalManager.readFestival(1L),
			model
		);

		assertThat(returnedView).isEqualTo("stagemanager");
	}

	@Test
	void showEditAreaPage() {
		model = new ExtendedModelMap();

		FestivalController.FestivalContents mockFestivalContents = mock(FestivalController.FestivalContents.class);
		festivalController.createFestival(model, mockFestivalContents);

		String returnedView = stagemanController.showEditAreaPage(
			new Area(),
			model
		);

		assertThat(returnedView).isEqualTo("area");
	}
}
