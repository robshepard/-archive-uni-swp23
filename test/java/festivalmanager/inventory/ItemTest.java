package festivalmanager.inventory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDateTime;
import festivalmanager.festivals.Festival;
import festivalmanager.stagemanager.areas.Area;

public class ItemTest {

	private Item item;
	private Festival festival;
	private Area area;

	@BeforeEach
	void setUp() {
		festival = new Festival("TestFestival", LocalDateTime.now(), LocalDateTime.now().plusDays(1));
		area = new Area("TestArea", festival, "Type", 100);
		item = new Item("TestItem", 10);
		item.setFestival(festival);
		item.setArea(area);
	}
	@Test
	void testGetAndSetName() {
		String newName = "NewItemName";
		item.setName(newName);
		assertEquals(newName, item.getName());
	}

	@Test
	void testGetAndSetQuantity() {
		int newQuantity = 20;
		item.setQuantity(newQuantity);
		assertEquals(newQuantity, item.getQuantity());
	}

	@Test
	void testGetAndSetFestival() {
		Festival newFestival = new Festival("NewFestival", LocalDateTime.now(), LocalDateTime.now().plusDays(2));
		item.setFestival(newFestival);
		assertEquals(newFestival, item.getFestival());
	}

	@Test
	void testGetAndSetArea() {
		Area newArea = new Area("NewArea", festival, "NewType", 200);
		item.setArea(newArea);
		assertEquals(newArea, item.getArea());
	}
	@Test
	void testGetAndSetId() {
		Long newId = 100L;
		item.setId(newId);
		assertEquals(newId, item.getId());
	}

}
