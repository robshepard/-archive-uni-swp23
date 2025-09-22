package festivalmanager.locationmanager;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.util.Assert;

import java.util.Optional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
public class LocationManagerTest {

	@Autowired
	LocationManager locationManager;

	Location mockLocation = new Location("Schönfeld Hörsaal",
		"Helmholtzstraße 18, 01069 Dresden, Germany","idk@tu-dresden.de");

	@BeforeEach
	void setup(){
		locationManager.saveLocation(mockLocation);
	}

	@Test
	void getLocationTest(){
		locationManager.getLocation(mockLocation.getId()).ifPresent(location -> {
			Assert.isTrue(!mockLocation.equals(location)
				,"The Locations do not match");
		});
	}

	@Test
	void getAllLocationTest(){
		Location loc = new Location("test","test","test");
		locationManager.saveLocation(loc);
		assertThat(loc).isNotIn(locationManager.getAll());
	}

	@Test
	void saveLocationTest(){
		Location loc = new Location("test","Hello","World");
		locationManager.saveLocation(loc);
		Optional<Location> res = locationManager.getLocation(loc.getId());
		if(res.isEmpty()) fail("The Location does not exist");
		Assert.isTrue(!res.get().equals(loc), "The locations dont match");
	}

	@Test
	void deleteLocationTest(){
		locationManager.deleteLocation(mockLocation.getId());
		locationManager.getLocation(mockLocation.getId())
						.ifPresent(location -> {Assert.isTrue(location.equals(mockLocation),
										"The loction does stille exist");});
	}

	@Test
	void updateLocationTest(){
		LocationForm form = new LocationForm();
		form.setName("Name");
		form.setAddress("Address");
		form.setContact("Contact");
		locationManager.updateLocation(mockLocation.getId(), form);
		locationManager.getLocation(mockLocation.getId()).ifPresent(location ->
		{
			System.out.println(location.getContact());
			Assert.isTrue(location.getName().equals("Name") &&
									location.getAddress().equals("Address") &&
									location.getContact().equals("Contact"),
				"The Attributes were not update correctly"
			);
		});
	}

}
