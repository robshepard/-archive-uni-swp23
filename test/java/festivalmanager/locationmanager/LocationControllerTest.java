package festivalmanager.locationmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.ui.Model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

@ExtendWith(MockitoExtension.class)
@AutoConfigureMockMvc(addFilters = false)
class LocationControllerTest {
	private Model model;

	@InjectMocks
	LocationController locationController;

	@Mock
	LocationManager locationManager;

	@BeforeEach
	void setup() {
		model = new ExtendedModelMap();
	}

	@Test
	void getLocationmanager() {
		String returnedView = locationController.locationmanager(model);
		assertThat(returnedView).isEqualTo("locationmanager");
	}

	@Test
	void createLocation() {
		LocationForm mockForm = mock(LocationForm.class);

		String returnedView = locationController.locationmanager(mockForm);
		assertThat(returnedView).isEqualTo("redirect:/locationmanager");
	}

	@Test
	void deleteLocation() {
		String returnedView = locationController.deleteLocation(1L, model);
		assertThat(returnedView).isEqualTo("redirect:/locationmanager");
	}

	@Test
	void editFakeLocation() {
		String returnedView = locationController.editLocation(-1L, model);
		assertThat(returnedView).isEqualTo("redirect:/locationmanager");
	}

	@Test
	void editLocationViaForm() {
		LocationForm mockForm = mock(LocationForm.class);

		String returnedView = locationController.editLocation(-1L, mockForm);
		assertThat(returnedView).isEqualTo("redirect:/locationmanager");
	}

	@Test
	void showDetailViewError() {
		String returnedView = locationController.detailView(-1L, model);
		assertThat(returnedView).isEqualTo("redirect:/locationmanager");
	}
}